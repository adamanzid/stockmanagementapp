package com.stockmanagement.dao;

import com.stockmanagement.model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductDAO {

    Product save(Product product);

    Product update(Product product);

    boolean delete(Integer id);

    Optional<Product> findById(Integer id);

    List<Product> findAll();

    Optional<Product> findByReference(String reference);

    List<Product> searchByNameOrReference(String keyword);

    boolean existsByReference(String reference);

    int updateStock(Integer id, Integer change);

    long count();
}
