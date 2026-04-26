package com.example.Ex03.controller;

import com.example.Ex03.entity.Product;
import com.example.Ex03.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/products")
public class ProductController {
    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }
    @GetMapping("/filter")
    @ResponseBody
    public List<Product> filter(
            @RequestParam String category,
            @RequestParam Double maxPrice
    ) {
        return service.filter(category, maxPrice);
    }

    @GetMapping("/filter-page")
    public String filterPage() {
        return "filter";
    }
}