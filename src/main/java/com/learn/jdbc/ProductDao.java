package com.learn.jdbc;

import java.util.List;

/*
 * EXERCISE 7 — JdbcTemplate
 * =====================================================================
 *
 * GOAL
 *   Practice the three core JdbcTemplate methods:
 *     - queryForObject(...) — single row → object
 *     - query(...)          — multiple rows → List<T>
 *     - update(...)         — INSERT/UPDATE/DELETE
 *
 * WHAT TO TYPE
 *
 *   1. Add @Repository above the class.
 *      Import: import org.springframework.stereotype.Repository;
 *
 *   2. Replace the no-arg constructor with one that injects JdbcTemplate:
 *
 *        private final JdbcTemplate jdbc;
 *        public ProductDao(JdbcTemplate jdbc) { this.jdbc = jdbc; }
 *      Import: import org.springframework.jdbc.core.JdbcTemplate;
 *
 *   3. insert(...) body:
 *        return jdbc.update(
 *            "INSERT INTO products (name, price_cents, stock) VALUES (?, ?, ?)",
 *            name, priceCents, stock);
 *
 *   4. findById(...) body:
 *        return jdbc.queryForObject(
 *            "SELECT id, name, price_cents, stock FROM products WHERE id = ?",
 *            this::mapRow,
 *            id);
 *
 *      Plus a private mapRow:
 *        private Product mapRow(ResultSet rs, int rowNum) throws SQLException {
 *            return new Product(
 *                rs.getLong("id"),
 *                rs.getString("name"),
 *                rs.getInt("price_cents"),
 *                rs.getInt("stock"));
 *        }
 *      Imports:
 *        import java.sql.ResultSet;
 *        import java.sql.SQLException;
 *
 *   5. findInStock() body:
 *        return jdbc.query(
 *            "SELECT id, name, price_cents, stock FROM products WHERE stock > 0 ORDER BY name",
 *            this::mapRow);
 *
 *   6. totalInventoryValue() body:
 *        Long total = jdbc.queryForObject(
 *            "SELECT SUM(price_cents * stock) FROM products",
 *            Long.class);
 *        return total == null ? 0 : total;
 *
 *   7. setStock(...) body:
 *        return jdbc.update("UPDATE products SET stock = ? WHERE id = ?", stock, id);
 *
 * SQL INJECTION SAFETY
 *   ALWAYS use ? placeholders, never string-concatenate. JdbcTemplate
 *   creates PreparedStatements internally, which bind parameters
 *   safely. `String.format(...)` SQL is the classic vulnerability.
 * =====================================================================
 */
public class ProductDao {

    public record Product(long id, String name, int priceCents, int stock) {}

    public int insert(String name, int priceCents, int stock) {
        // TODO
        return 0;
    }

    public Product findById(long id) {
        // TODO
        return null;
    }

    public List<Product> findInStock() {
        // TODO
        return List.of();
    }

    public long totalInventoryValue() {
        // TODO
        return 0;
    }

    public int setStock(long id, int stock) {
        // TODO
        return 0;
    }
}
