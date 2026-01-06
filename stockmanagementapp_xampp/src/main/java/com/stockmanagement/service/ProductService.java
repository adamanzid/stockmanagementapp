package com.stockmanagement.service;

import com.stockmanagement.dao.ProductDAO;
import com.stockmanagement.dao.impl.ProductDAOImpl;
import com.stockmanagement.exception.DataNotFoundException;
import com.stockmanagement.exception.DuplicateDataException;
import com.stockmanagement.model.Product;

import java.util.List;

public class ProductService {

    private final ProductDAO productDAO;

    public ProductService() {
        // Similaire à DAOFactory dans l'application utilisateur
        this.productDAO = new ProductDAOImpl();
    }

    // Méthodes CRUD
    public Product createProduct(Product product) {
        if (productDAO.existsByReference(product.getReference())) {
            throw new DuplicateDataException("Product with reference " + product.getReference() + " already exists.");
        }
        // Validation simple
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name cannot be empty.");
        }
        if (product.getReference() == null || product.getReference().trim().isEmpty()) {
            throw new IllegalArgumentException("Product reference cannot be empty.");
        }

        return productDAO.save(product);
    }

    public Product updateProduct(Product product) {
        if (product.getId() == null) {
            throw new IllegalArgumentException("Product ID is required for update.");
        }
        // On vérifie si la référence a changé et si la nouvelle référence existe déjà pour un autre produit
        Product existingProduct = productDAO.findById(product.getId())
                .orElseThrow(() -> new DataNotFoundException("Product not found with ID: " + product.getId()));

        if (!existingProduct.getReference().equals(product.getReference()) && productDAO.existsByReference(product.getReference())) {
            throw new DuplicateDataException("Product with reference " + product.getReference() + " already exists for another product.");
        }

        return productDAO.update(product);
    }

    public void deleteProduct(Integer id) {
        if (!productDAO.delete(id)) {
            throw new DataNotFoundException("Product not found with ID: " + id);
        }
    }

    public Product getProductById(Integer id) {
        return productDAO.findById(id)
                .orElseThrow(() -> new DataNotFoundException("Product not found with ID: " + id));
    }

    public List<Product> getAllProducts() {
        return productDAO.findAll();
    }

    // Méthodes de recherche et de filtrage
    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllProducts();
        }
        return productDAO.searchByNameOrReference(keyword);
    }

    // Méthode métier spécifique à la gestion de stock
    public int updateStock(Integer id, Integer change) {
        if (change == 0) return 0;

        // Logique métier : on pourrait ajouter ici des validations (ex: ne pas descendre sous zéro)
        // Pour l'instant, on se contente de l'opération atomique dans le DAO
        int updatedRows = productDAO.updateStock(id, change);

        if (updatedRows == 0) {
            throw new DataNotFoundException("Product not found with ID: " + id);
        }

        return updatedRows;
    }

    public long countProducts() {
        return productDAO.count();
    }
}
