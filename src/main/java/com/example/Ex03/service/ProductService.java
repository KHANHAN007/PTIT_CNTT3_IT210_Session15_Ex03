package com.example.Ex03.service;

import com.example.Ex03.entity.Product;
import com.example.Ex03.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository repo;

    public ProductService(ProductRepository repo) {
        this.repo = repo;
    }

    public List<Product> filter(String category, Double maxPrice) {
        return repo.findByCategoryAndPriceLessThanEqualAndStockQuantityGreaterThan(
                category,
                maxPrice,
                0
        );
    }
}