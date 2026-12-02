package Day10;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class MemoryLabDemo {
    private static final String CLASS_NAME = "Day10.MemoryLabDemo";
    private static final int CONCATENATION_ITERATIONS = 12000;

    public static void main(String[] args) throws IOException, InterruptedException {
        if (args.length > 0) {
            runProbe(args[0]);
            return;
        }

        List<LabResult> results = new ArrayList<>();
        results.add(runStackProbe("-Xss256k"));
        results.add(runStackProbe("-Xss1m"));
        results.add(runHeapProbe());
        results.add(runStringTiming());
        results.add(runGcProbe());
        results.add(runIntegerCacheDemo());
        printResults(results);
    }

    private static LabResult runStackProbe(String stackSize)
            throws IOException, InterruptedException {
        String output = runChild(Arrays.asList(stackSize), "stack");
        return new LabResult("Recursive stack depth", stackSize, findValue(output, "STACK_DEPTH="));
    }

    private static LabResult runHeapProbe() throws IOException, InterruptedException {
        String output = runChild(Arrays.asList("-Xmx64m"), "heap");
        return new LabResult("Heap exhaustion", "-Xmx64m", findValue(output, "HEAP_RESULT="));
    }

    private static LabResult runStringTiming() {
        buildWithConcatenation(2000);
        buildWithStringBuilder(2000);

        long concatenationNanos = medianTime(true);
        long builderNanos = medianTime(false);
        String observation = String.format(
                "String += %d us; StringBuilder %d us (%d chars)",
                TimeUnit.NANOSECONDS.toMicros(concatenationNanos),
                TimeUnit.NANOSECONDS.toMicros(builderNanos),
                CONCATENATION_ITERATIONS);
        return new LabResult("String building", "median of 3 runs", observation);
    }

    private static LabResult runGcProbe() throws IOException, InterruptedException {
        String output = runChild(Arrays.asList("-Xms16m", "-Xmx64m", "-Xlog:gc"), "gc");
        long gcLines = 0;
        for (String line : output.split("\\R")) {
            if (line.contains("[gc")) {
                gcLines++;
            }
        }
        return new LabResult("Garbage collection log", "-Xlog:gc",
                gcLines + " GC log line(s) captured; explicit collection requested");
    }

    private static LabResult runIntegerCacheDemo() {
        Integer cachedFirst = Integer.valueOf(127);
        Integer cachedSecond = Integer.valueOf(127);
        Integer largerFirst = Integer.valueOf(128);
        Integer largerSecond = Integer.valueOf(128);

        String observation = String.format(
                "127: == %s, equals %s; 128: == %s, equals %s",
                cachedFirst == cachedSecond,
                cachedFirst.equals(cachedSecond),
                largerFirst == largerSecond,
                largerFirst.equals(largerSecond));
        return new LabResult("Integer cache / == pitfall", "127 and 128", observation);
    }

    private static long medianTime(boolean useConcatenation) {
        long[] times = new long[3];
        for (int i = 0; i < times.length; i++) {
            long start = System.nanoTime();
            int length = useConcatenation
                    ? buildWithConcatenation(CONCATENATION_ITERATIONS)
                    : buildWithStringBuilder(CONCATENATION_ITERATIONS);
            times[i] = System.nanoTime() - start;
            if (length != CONCATENATION_ITERATIONS) {
                throw new IllegalStateException("Unexpected string length: " + length);
            }
        }
        Arrays.sort(times);
        return times[1];
    }

    private static int buildWithConcatenation(int iterations) {
        String value = "";
        for (int i = 0; i < iterations; i++) {
            value += "x";
        }
        return value.length();
    }

    private static int buildWithStringBuilder(int iterations) {
        StringBuilder value = new StringBuilder(iterations);
        for (int i = 0; i < iterations; i++) {
            value.append('x');
        }
        return value.length();
    }

    private static String runChild(List<String> vmOptions, String mode)
            throws IOException, InterruptedException {
        List<String> command = new ArrayList<>();
        command.add(javaExecutable());
        command.addAll(vmOptions);
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add(CLASS_NAME);
        command.add(mode);

        Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
        byte[] output = process.getInputStream().readAllBytes();
        if (!process.waitFor(30, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            throw new IOException("Probe timed out: " + mode);
        }
        String text = new String(output, StandardCharsets.UTF_8);
        if (process.exitValue() != 0) {
            throw new IOException("Probe failed (" + mode + "): " + text);
        }
        return text;
    }

    private static String javaExecutable() {
        String executable = System.getProperty("os.name").toLowerCase().contains("win")
                ? "java.exe" : "java";
        return Path.of(System.getProperty("java.home"), "bin", executable).toString();
    }

    private static String findValue(String output, String prefix) throws IOException {
        for (String line : output.split("\\R")) {
            if (line.startsWith(prefix)) {
                return line.substring(prefix.length());
            }
        }
        throw new IOException("Probe output did not contain " + prefix + ": " + output);
    }

    private static void runProbe(String mode) {
        switch (mode) {
            case "stack":
                try {
                    recurse(1);
                } catch (StackOverflowError error) {
                    System.out.println("STACK_DEPTH=" + recursionDepth);
                }
                break;
            case "heap":
                List<byte[]> retained = new ArrayList<>();
                try {
                    while (true) {
                        retained.add(new byte[1024 * 1024]);
                    }
                } catch (OutOfMemoryError error) {
                    System.out.println("HEAP_RESULT=OutOfMemoryError after retaining "
                            + retained.size() + " MiB blocks");
                }
                break;
            case "gc":
                runGcProbeProcess();
                break;
            default:
                throw new IllegalArgumentException("Unknown probe: " + mode);
        }
    }

    private static int recursionDepth;

    private static long recurse(int depth) {
        recursionDepth = depth;
        long frameValue = depth;
        return frameValue + recurse(depth + 1);
    }

    private static void runGcProbeProcess() {
        List<byte[]> allocations = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            allocations.add(new byte[1024 * 1024]);
        }
        allocations.clear();
        System.gc();
        System.out.println("GC_PROBE_DONE");
    }

    private static void printResults(List<LabResult> results) {
        System.out.println("| Experiment | Setting | Observed result |");
        System.out.println("| --- | --- | --- |");
        for (LabResult result : results) {
            System.out.printf("| %s | %s | %s |%n",
                    result.experiment, result.setting, result.observation);
        }
        System.out.println("\nStack depth, timings, and GC log counts vary by JVM and machine.");
    }

    private static class LabResult {
        private final String experiment;
        private final String setting;
        private final String observation;

        private LabResult(String experiment, String setting, String observation) {
            this.experiment = experiment;
            this.setting = setting;
            this.observation = observation;
        }
    }
}
