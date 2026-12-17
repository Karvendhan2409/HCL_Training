package Day23;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Verifies the 3 initial buggy SQL reports and the 3 corrected SQL reports
 * against an in-memory MySQL-mode database loaded with the known-answer dataset.
 */
public final class SqlReportsVerifier {
    private static final String JDBC_URL =
            "jdbc:h2:mem:day23_sql_verify;MODE=MySQL;DATABASE_TO_LOWER=TRUE";

    private SqlReportsVerifier() {
    }

    public static void main(String[] args) throws Exception {
        try (Connection connection = DriverManager.getConnection(JDBC_URL, "sa", "")) {
            loadSchemaAndData(connection);

            verifyInitialSqlBugs(connection);
            verifyCorrectedReport1(connection);
            verifyCorrectedReport2(connection);
            verifyCorrectedReport3(connection);

            System.out.println("All 3 corrected SQL reports matched known answers, "
                    + "and all 3 initial Copilot SQL errors were reproduced.");
        }
    }

    private static void loadSchemaAndData(Connection connection) throws SQLException {
        String[] statements = {
            """
            CREATE TABLE customers (
                customer_id VARCHAR(10) PRIMARY KEY,
                customer_name VARCHAR(100) NOT NULL,
                city VARCHAR(50) NOT NULL,
                tier VARCHAR(20) NOT NULL
            )
            """,
            """
            CREATE TABLE products (
                product_id VARCHAR(10) PRIMARY KEY,
                product_name VARCHAR(100) NOT NULL,
                category VARCHAR(50) NOT NULL,
                unit_price DECIMAL(10, 2) NOT NULL CHECK (unit_price >= 0)
            )
            """,
            """
            CREATE TABLE orders (
                order_id VARCHAR(10) PRIMARY KEY,
                customer_id VARCHAR(10) NOT NULL,
                order_date DATE NOT NULL,
                status VARCHAR(20) NOT NULL,
                discount_percent INT NOT NULL DEFAULT 0 CHECK (discount_percent BETWEEN 0 AND 100),
                FOREIGN KEY (customer_id) REFERENCES customers (customer_id)
            )
            """,
            """
            CREATE TABLE order_items (
                order_id VARCHAR(10) NOT NULL,
                product_id VARCHAR(10) NOT NULL,
                quantity INT NOT NULL CHECK (quantity > 0),
                unit_price DECIMAL(10, 2) NOT NULL CHECK (unit_price >= 0),
                PRIMARY KEY (order_id, product_id),
                FOREIGN KEY (order_id) REFERENCES orders (order_id),
                FOREIGN KEY (product_id) REFERENCES products (product_id)
            )
            """,
            """
            INSERT INTO customers (customer_id, customer_name, city, tier) VALUES
                ('C1', 'Asha Nair', 'Bengaluru', 'GOLD'),
                ('C2', 'Ravi Kumar', 'Chennai', 'SILVER'),
                ('C3', 'Meera Shah', 'Mumbai', 'GOLD'),
                ('C4', 'Nitin Rao', 'Hyderabad', 'BRONZE'),
                ('C5', 'Leena Das', 'Pune', 'SILVER')
            """,
            """
            INSERT INTO products (product_id, product_name, category, unit_price) VALUES
                ('P1', 'Laptop Stand', 'Electronics', 1500.00),
                ('P2', 'Mechanical Keyboard', 'Electronics', 4000.00),
                ('P3', 'Clean Code Book', 'Books', 800.00),
                ('P4', 'Desk Lamp', 'Home', 1200.00),
                ('P5', 'Ergonomic Chair', 'Furniture', 9500.00)
            """,
            """
            INSERT INTO orders (order_id, customer_id, order_date, status, discount_percent) VALUES
                ('O101', 'C1', '2026-10-05', 'DELIVERED', 10),
                ('O102', 'C1', '2026-10-12', 'SHIPPED', 0),
                ('O103', 'C2', '2026-10-18', 'CANCELLED', 0),
                ('O104', 'C2', '2026-11-02', 'DELIVERED', 25),
                ('O105', 'C3', '2026-11-10', 'DELIVERED', 0),
                ('O106', 'C3', '2026-11-20', 'RETURNED', 0),
                ('O107', 'C4', '2026-11-25', 'DELIVERED', 0)
            """,
            """
            INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES
                ('O101', 'P1', 2, 1500.00),
                ('O101', 'P3', 1, 800.00),
                ('O102', 'P2', 1, 4000.00),
                ('O103', 'P2', 2, 4000.00),
                ('O104', 'P4', 2, 1200.00),
                ('O105', 'P1', 1, 1500.00),
                ('O105', 'P4', 1, 1200.00),
                ('O106', 'P3', 3, 800.00),
                ('O107', 'P3', 2, 800.00)
            """
        };
        try (Statement stmt = connection.createStatement()) {
            for (String sql : statements) {
                stmt.execute(sql);
            }
        }
    }

    private static void verifyInitialSqlBugs(Connection connection) throws SQLException {
        // Initial SQL Report 1 bug: WHERE filters LEFT JOIN (drops C5) and COUNT(*) counts line items.
        String initialReport1 = """
                SELECT c.customer_id,
                       c.customer_name,
                       c.tier,
                       COUNT(*) AS recognized_orders,
                       ROUND(SUM(oi.quantity * oi.unit_price * (100 - o.discount_percent) / 100.0), 2) AS total_net_spend
                FROM customers AS c
                LEFT JOIN orders AS o ON o.customer_id = c.customer_id
                LEFT JOIN order_items AS oi ON oi.order_id = o.order_id
                WHERE o.status IN ('DELIVERED', 'SHIPPED')
                GROUP BY c.customer_id, c.customer_name, c.tier
                ORDER BY total_net_spend DESC, c.customer_name ASC
                """;
        List<List<String>> rows1 = query(connection, initialReport1);
        check(rows1.size() == 4 && rows1.get(0).get(3).equals("3"),
                "Initial SQL 1 should drop C5 and inflate Asha's order count to 3: " + rows1);

        // Initial SQL Report 2 bug: INNER JOIN drops Furniture and ignores order discount_percent.
        String initialReport2 = """
                SELECT p.category,
                       SUM(oi.quantity) AS units_sold,
                       ROUND(SUM(oi.quantity * oi.unit_price), 2) AS net_revenue
                FROM products AS p
                JOIN order_items AS oi ON oi.product_id = p.product_id
                JOIN orders AS o ON o.order_id = oi.order_id
                WHERE o.status IN ('DELIVERED', 'SHIPPED')
                GROUP BY p.category
                ORDER BY net_revenue DESC, p.category ASC
                """;
        List<List<String>> rows2 = query(connection, initialReport2);
        check(rows2.size() == 3 && rows2.get(0).get(2).equals("8500.00"),
                "Initial SQL 2 should drop Furniture and return gross 8500.00 for Electronics: " + rows2);

        // Initial SQL Report 3 bug: Nested aggregate AVG(SUM(...)) in HAVING fails SQL execution.
        String initialReport3 = """
                SELECT o.order_id,
                       c.customer_name,
                       o.order_date,
                       o.status,
                       ROUND(SUM(oi.quantity * oi.unit_price * (100 - o.discount_percent) / 100.0), 2) AS net_total
                FROM orders AS o
                JOIN customers AS c ON c.customer_id = o.customer_id
                JOIN order_items AS oi ON oi.order_id = o.order_id
                WHERE o.status IN ('DELIVERED', 'SHIPPED')
                GROUP BY o.order_id, c.customer_name, o.order_date, o.status
                HAVING SUM(oi.quantity * oi.unit_price * (100 - o.discount_percent) / 100.0)
                     > AVG(SUM(oi.quantity * oi.unit_price * (100 - o.discount_percent) / 100.0))
                """;
        boolean threwSyntaxOrAggregateError = false;
        try {
            query(connection, initialReport3);
        } catch (SQLException expected) {
            threwSyntaxOrAggregateError = true;
            System.out.println("Captured expected Initial SQL 3 error: " + expected.getMessage());
        }
        check(threwSyntaxOrAggregateError,
                "Initial SQL 3 with nested AVG(SUM(...)) must fail in SQL");
    }

    private static void verifyCorrectedReport1(Connection connection) throws SQLException {
        String sql = """
                SELECT c.customer_id,
                       c.customer_name,
                       c.tier,
                       COUNT(DISTINCT o.order_id) AS recognized_orders,
                       ROUND(
                           COALESCE(
                               SUM(oi.quantity * oi.unit_price * (100 - o.discount_percent) / 100.0),
                               0.00
                           ),
                           2
                       ) AS total_net_spend
                FROM customers AS c
                LEFT JOIN orders AS o
                       ON o.customer_id = c.customer_id
                      AND o.status IN ('DELIVERED', 'SHIPPED')
                LEFT JOIN order_items AS oi
                       ON oi.order_id = o.order_id
                GROUP BY c.customer_id, c.customer_name, c.tier
                ORDER BY total_net_spend DESC, c.customer_name ASC
                """;
        List<List<String>> expected = List.of(
                List.of("C1", "Asha Nair", "GOLD", "2", "7420.00"),
                List.of("C3", "Meera Shah", "GOLD", "1", "2700.00"),
                List.of("C2", "Ravi Kumar", "SILVER", "1", "1800.00"),
                List.of("C4", "Nitin Rao", "BRONZE", "1", "1600.00"),
                List.of("C5", "Leena Das", "SILVER", "0", "0.00"));
        List<List<String>> actual = query(connection, sql);
        check(actual.equals(expected), "Report 1 mismatch.\nExpected: " + expected + "\nActual:   " + actual);
    }

    private static void verifyCorrectedReport2(Connection connection) throws SQLException {
        String sql = """
                WITH recognized_lines AS (
                    SELECT oi.product_id,
                           oi.quantity,
                           oi.quantity * oi.unit_price * (100 - o.discount_percent) / 100.0 AS line_net
                    FROM orders AS o
                    JOIN order_items AS oi ON oi.order_id = o.order_id
                    WHERE o.status IN ('DELIVERED', 'SHIPPED')
                ),
                category_totals AS (
                    SELECT p.category,
                           COALESCE(SUM(rl.quantity), 0) AS units_sold,
                           ROUND(COALESCE(SUM(rl.line_net), 0.00), 2) AS net_revenue
                    FROM products AS p
                    LEFT JOIN recognized_lines AS rl ON rl.product_id = p.product_id
                    GROUP BY p.category
                )
                SELECT category,
                       units_sold,
                       net_revenue,
                       ROUND(
                           CASE
                               WHEN SUM(net_revenue) OVER () = 0 THEN 0.00
                               ELSE net_revenue * 100.0 / SUM(net_revenue) OVER ()
                           END,
                           2
                       ) AS revenue_share_pct
                FROM category_totals
                ORDER BY net_revenue DESC, category ASC
                """;
        List<List<String>> expected = List.of(
                List.of("Electronics", "4", "8200.00", "60.65"),
                List.of("Home", "3", "3000.00", "22.19"),
                List.of("Books", "3", "2320.00", "17.16"),
                List.of("Furniture", "0", "0.00", "0.00"));
        List<List<String>> actual = query(connection, sql);
        check(actual.equals(expected), "Report 2 mismatch.\nExpected: " + expected + "\nActual:   " + actual);
    }

    private static void verifyCorrectedReport3(Connection connection) throws SQLException {
        String sql = """
                WITH recognized_order_totals AS (
                    SELECT o.order_id,
                           c.customer_name,
                           o.order_date,
                           o.status,
                           ROUND(
                               SUM(oi.quantity * oi.unit_price * (100 - o.discount_percent) / 100.0),
                               2
                           ) AS net_total
                    FROM orders AS o
                    JOIN customers AS c ON c.customer_id = o.customer_id
                    JOIN order_items AS oi ON oi.order_id = o.order_id
                    WHERE o.status IN ('DELIVERED', 'SHIPPED')
                    GROUP BY o.order_id, c.customer_name, o.order_date, o.status
                )
                SELECT order_id,
                       customer_name,
                       order_date,
                       status,
                       net_total
                FROM recognized_order_totals
                WHERE net_total > (SELECT AVG(net_total) FROM recognized_order_totals)
                ORDER BY net_total DESC, order_id ASC
                """;
        List<List<String>> expected = List.of(
                List.of("O102", "Asha Nair", "2026-10-12", "SHIPPED", "4000.00"),
                List.of("O101", "Asha Nair", "2026-10-05", "DELIVERED", "3420.00"));
        List<List<String>> actual = query(connection, sql);
        check(actual.equals(expected), "Report 3 mismatch.\nExpected: " + expected + "\nActual:   " + actual);
    }

    private static List<List<String>> query(Connection connection, String sql) throws SQLException {
        List<List<String>> rows = new ArrayList<>();
        try (Statement stmt = connection.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            int cols = rs.getMetaData().getColumnCount();
            while (rs.next()) {
                List<String> row = new ArrayList<>(cols);
                for (int i = 1; i <= cols; i++) {
                    Object value = rs.getObject(i);
                    if (value instanceof BigDecimal bd) {
                        row.add(bd.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString());
                    } else {
                        row.add(String.valueOf(value));
                    }
                }
                rows.add(row);
            }
        }
        return rows;
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
