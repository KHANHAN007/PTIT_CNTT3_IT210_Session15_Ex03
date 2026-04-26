package com.example.Ex03.service;

import com.example.Ex03.entity.Order;
import com.example.Ex03.repository.OrderRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {
    private final OrderRepository repo;

    public OrderService(OrderRepository repo) {
        this.repo = repo;
    }

    public Page<Order> getOrders(Long userId, String status, int page, int size, String sortBy, String direction) {
        List<String> allowedSort = List.of("createdAt", "totalAmount");
        if (!allowedSort.contains(sortBy)) {
            sortBy = "createdAt";
        }

        Sort sort = direction.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        if (status == null || status.equalsIgnoreCase("ALL")) {
            return repo.findByUserId(userId, pageable);
        }
        return repo.findByUserIdAndStatus(userId, status, pageable);
    }
}