package com.stockmanagement.dao.impl;

import com.stockmanagement.dao.ProductDAO;
import com.stockmanagement.exception.DAOException;
import com.stockmanagement.exception.DataNotFoundException;
import com.stockmanagement.model.Product;
import com.stockmanagement.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProductDAOImpl implements ProductDAO {

    // SQL Queries
    private static final String INSERT_SQL =
            "INSERT INTO products (name, reference, description, quantity, price, location, is_active) VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_SQL =
            "UPDATE products SET name=?, reference=?, description=?, quantity=?, price=?, location=?, is_active=? WHERE id=?";

    private static final String DELETE_SQL = "DELETE FROM products WHERE id=?";

    private static final String SELECT_BY_ID_SQL = "SELECT * FROM products WHERE id=?";

    private static final String SELECT_ALL_SQL = "SELECT * FROM products ORDER BY id";

    private static final String SELECT_BY_REFERENCE_SQL = "SELECT * FROM products WHERE reference=?";

    private static final String SEARCH_SQL =
            "SELECT * FROM products WHERE name LIKE ? OR reference LIKE ? ORDER BY name";

    private static final String EXISTS_BY_REFERENCE_SQL = "SELECT COUNT(*) FROM products WHERE reference=?";

    private static final String UPDATE_STOCK_SQL = "UPDATE products SET quantity = quantity + ? WHERE id=?";

    private static final String COUNT_SQL = "SELECT COUNT(*) FROM products";

    @Override
    public Product save(Product product) {
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            setProductParameters(pstmt, product);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DAOException("Creating product failed, no rows affected");
            }

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    product.setId(generatedKeys.getInt(1));
                    return product;
                } else {
                    throw new DAOException("Creating product failed, no ID obtained");
                }
            }

        } catch (SQLException e) {
            throw new DAOException("Error saving product: " + e.getMessage(), e);
        }
    }

    @Override
    public Product update(Product product) {
        if (product.getId() == null) {
            throw new DAOException("Cannot update product without ID");
        }

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(UPDATE_SQL)) {

            setProductParameters(pstmt, product);
            pstmt.setInt(8, product.getId());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows == 0) {
                throw new DataNotFoundException("Product not found with ID: " + product.getId());
            }

            return product;

        } catch (SQLException e) {
            throw new DAOException("Error updating product: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean delete(Integer id) {
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(DELETE_SQL)) {

            pstmt.setInt(1, id);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DAOException("Error deleting product: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Product> findById(Integer id) {
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SELECT_BY_ID_SQL)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToProduct(rs));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new DAOException("Error finding product by ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Product> findAll() {
        List<Product> products = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(SELECT_ALL_SQL)) {

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }

        } catch (SQLException e) {
            throw new DAOException("Error finding all products: " + e.getMessage(), e);
        }

        return products;
    }

    @Override
    public Optional<Product> findByReference(String reference) {
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SELECT_BY_REFERENCE_SQL)) {

            pstmt.setString(1, reference);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToProduct(rs));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new DAOException("Error finding product by reference: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Product> searchByNameOrReference(String keyword) {
        List<Product> products = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(SEARCH_SQL)) {

            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }

        } catch (SQLException e) {
            throw new DAOException("Error searching products: " + e.getMessage(), e);
        }

        return products;
    }

    @Override
    public boolean existsByReference(String reference) {
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(EXISTS_BY_REFERENCE_SQL)) {

            pstmt.setString(1, reference);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            throw new DAOException("Error checking reference existence: " + e.getMessage(), e);
        }

        return false;
    }

    @Override
    public int updateStock(Integer id, Integer change) {
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement pstmt = conn.prepareStatement(UPDATE_STOCK_SQL)) {

            pstmt.setInt(1, change);
            pstmt.setInt(2, id);

            return pstmt.executeUpdate();

        } catch (SQLException e) {
            throw new DAOException("Error updating stock: " + e.getMessage(), e);
        }
    }

    @Override
    public long count() {
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(COUNT_SQL)) {

            if (rs.next()) {
                return rs.getLong(1);
            }

        } catch (SQLException e) {
            throw new DAOException("Error counting products: " + e.getMessage(), e);
        }

        return 0;
    }

    // Helper Methods
    private void setProductParameters(PreparedStatement pstmt, Product product) throws SQLException {
        pstmt.setString(1, product.getName());
        pstmt.setString(2, product.getReference());
        pstmt.setString(3, product.getDescription());
        pstmt.setInt(4, product.getQuantity());
        pstmt.setDouble(5, product.getPrice());
        pstmt.setString(6, product.getLocation());
        pstmt.setBoolean(7, product.getIsActive());
    }

    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getInt("id"));
        product.setName(rs.getString("name"));
        product.setReference(rs.getString("reference"));
        product.setDescription(rs.getString("description"));
        product.setQuantity(rs.getInt("quantity"));
        product.setPrice(rs.getDouble("price"));
        product.setLocation(rs.getString("location"));
        product.setIsActive(rs.getBoolean("is_active"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            product.setCreatedAt(createdAt.toLocalDateTime());
        }

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        if (updatedAt != null) {
            product.setUpdatedAt(updatedAt.toLocalDateTime());
        }

        return product;
    }
}
