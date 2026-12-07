package Day17;

public class ShapeInvoiceLabTest {
    public static void main(String[] args) {
        verifyShapeAreas();
        verifyInputCleaning();
        verifyInvoiceTemplate();
        System.out.println("Shape and invoice checks passed.");
    }

    private static void verifyShapeAreas() {
        check(Math.abs(ShapeInvoiceLab.area(new Circle(2)) - 4 * Math.PI) < 0.000001,
                "Circle area should use pi times radius squared");
        check(ShapeInvoiceLab.area(new Rectangle(3, 4)) == 12,
                "Rectangle area should multiply its dimensions");
        check(ShapeInvoiceLab.area(new Triangle(3, 4, 5)) == 6,
                "Triangle area should use Heron's formula");
    }

    private static void verifyInputCleaning() {
        check(ShapeInvoiceLab.cleanInput("  Maya Chen  ").equals("Maya Chen"),
                "Input should be stripped");
        expectIllegalArgument(() -> ShapeInvoiceLab.cleanInput(" \t "));
        expectIllegalArgument(() -> ShapeInvoiceLab.cleanInput(null));
    }

    private static void verifyInvoiceTemplate() {
        String email = ShapeInvoiceLab.invoiceEmail("  Maya Chen ", " INV-1001 ", 125.00);
        check(email.contains("Hello Maya Chen,")
                        && email.contains("Your invoice INV-1001 is ready.")
                        && email.contains("Amount due: $125.00"),
                "Invoice text block should include cleaned values and total");
    }

    private static void expectIllegalArgument(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException exception) {
            return;
        }
        throw new AssertionError("Expected IllegalArgumentException");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
