package Day17;

import java.util.List;

public class ShapeInvoiceLab {
    public static void main(String[] args) {
        List<Shape> shapes = List.of(
                new Circle(2),
                new Rectangle(3, 4),
                new Triangle(3, 4, 5));

        System.out.println("Shape areas:");
        for (Shape shape : shapes) {
            System.out.printf("- %s: %.2f%n", shape, area(shape));
        }

        String customerName = cleanInput("  Maya Chen  ");
        System.out.println("\n" + invoiceEmail(customerName, "INV-1001", 125.00));

        List<String> invoiceItems = List.of("Monthly plan", "Setup fee");
        try {
            invoiceItems.add("Shipping");
        } catch (UnsupportedOperationException exception) {
            System.out.println("List.of is immutable: "
                    + exception.getClass().getSimpleName());
        }
    }

    static double area(Shape shape) {
        if (shape == null) {
            throw new IllegalArgumentException("Shape must not be null");
        }
        return switch (shape) {
            case Circle circle -> Math.PI * circle.radius() * circle.radius();
            case Rectangle rectangle -> rectangle.width() * rectangle.height();
            case Triangle triangle -> {
                double semiPerimeter =
                        (triangle.sideA() + triangle.sideB() + triangle.sideC()) / 2;
                yield Math.sqrt(semiPerimeter
                        * (semiPerimeter - triangle.sideA())
                        * (semiPerimeter - triangle.sideB())
                        * (semiPerimeter - triangle.sideC()));
            }
        };
    }

    static String cleanInput(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Input must not be null");
        }
        String cleaned = input.strip();
        if (cleaned.isBlank()) {
            throw new IllegalArgumentException("Input must not be blank");
        }
        return cleaned;
    }

    static String invoiceEmail(String customerName, String invoiceNumber, double total) {
        String cleanName = cleanInput(customerName);
        String cleanInvoiceNumber = cleanInput(invoiceNumber);
        if (!Double.isFinite(total) || total < 0) {
            throw new IllegalArgumentException("Invoice total must be finite and non-negative");
        }
        return """
                Hello %s,

                Your invoice %s is ready.
                Amount due: $%.2f

                Thank you for your business.
                """.formatted(cleanName, cleanInvoiceNumber, total);
    }
}

sealed interface Shape permits Circle, Rectangle, Triangle {
}

record Circle(double radius) implements Shape {
    Circle {
        if (!Double.isFinite(radius) || radius <= 0) {
            throw new IllegalArgumentException("Circle radius must be finite and positive");
        }
    }
}

record Rectangle(double width, double height) implements Shape {
    Rectangle {
        if (!Double.isFinite(width) || !Double.isFinite(height)
                || width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Rectangle dimensions must be finite and positive");
        }
    }
}

record Triangle(double sideA, double sideB, double sideC) implements Shape {
    Triangle {
        if (!Double.isFinite(sideA) || !Double.isFinite(sideB) || !Double.isFinite(sideC)
                || sideA <= 0 || sideB <= 0 || sideC <= 0
                || sideA + sideB <= sideC || sideA + sideC <= sideB
                || sideB + sideC <= sideA) {
            throw new IllegalArgumentException("Triangle sides must form a valid triangle");
        }
    }
}
