package com.example.Ex03.controller;

import com.example.Ex03.entity.Order;
import com.example.Ex03.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/orders")
public class OrderController {
    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @GetMapping
    public String listOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            Model model
    ) {
        Long userId = 1L;
        if (page < 1) page = 1;
        Page<Order> orderPage = service.getOrders(userId, status, page - 1, size, sortBy, direction
        );

        if (page > orderPage.getTotalPages() && orderPage.getTotalPages() > 0) {
            page = orderPage.getTotalPages();
            orderPage = service.getOrders(
                    userId, status, page - 1, size, sortBy, direction
            );
        }

        model.addAttribute("orders", orderPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", orderPage.getTotalPages());
        model.addAttribute("status", status);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("direction", direction);
        return "order-list";
    }
}