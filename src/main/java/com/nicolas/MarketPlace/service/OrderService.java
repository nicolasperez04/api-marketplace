package com.nicolas.MarketPlace.service;

import com.nicolas.MarketPlace.Model.OrderItemRequest;
import com.nicolas.MarketPlace.Model.OrderRequest;
import com.nicolas.MarketPlace.entity.*;
import com.nicolas.MarketPlace.repository.OrderRepository;
import com.nicolas.MarketPlace.repository.ProductRepository;
import com.nicolas.MarketPlace.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;


    @Transactional
    public ResponseEntity<?> createOrder(OrderRequest orderRequest) {
        Optional<User> buyer = userRepository.findById(orderRequest.getBuyerId());
        if (buyer.isEmpty()) {
            return ResponseEntity.badRequest().body("Buyer not found");
        }

        Order order = Order.builder()
                .buyer(buyer.get())
                .orderDate(LocalDateTime.now())
                .status(Status.PENDING)
                .build();


        for (OrderItemRequest itemRequest : orderRequest.getItems()) {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            if (product.getStock() < itemRequest.getQuantity()) {
                return ResponseEntity.badRequest().body("Product " + product.getName() + " does not have enough stock");
            }
        }


        List<OrderItem> orderItems = orderRequest.getItems().stream().map(itemRequest -> {
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found"));


            product.setStock(product.getStock() - itemRequest.getQuantity());
            productRepository.save(product);

            BigDecimal price = product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));



            return OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(itemRequest.getQuantity())
                    .price(price)
                    .build();
        }).toList();

        order.setOrderItems(orderItems);

        orderRepository.save(order);

        return ResponseEntity.ok(order);
    }

    public ResponseEntity<?> getOrdersByUser(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();


        return ResponseEntity.ok(
                orderRepository.findAll().stream()
                        .filter(order -> order.getBuyer().getUsername().equals(username))
                        .collect(Collectors.toList())
        );



    }

    public ResponseEntity<?> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        return ResponseEntity.ok(orders);
    }

    public ResponseEntity<?> getOrderById(Long id) {
        Optional<Order> order = orderRepository.findById(id);
        if (order.isPresent()) {
            return ResponseEntity.ok(order.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @Transactional
    public ResponseEntity<?> updateOrder(Long id, OrderRequest request) {
        Optional<Order> orderOptional = orderRepository.findById(id);
        if (orderOptional.isEmpty()) {
            return ResponseEntity.badRequest().body("Order not found");
        }

        Order order = orderOptional.get();

        if (request.getBuyerId() != null) {
            Optional<User> buyer = userRepository.findById(request.getBuyerId());
            if (buyer.isEmpty()) {
                return ResponseEntity.badRequest().body("Buyer not found");
            }
            order.setBuyer(buyer.get());
        }

        if (request.getItems() != null && !request.getItems().isEmpty()) {
            // Validar stock antes de limpiar la colección
            for (OrderItemRequest itemRequest : request.getItems()) {
                Product product = productRepository.findById(itemRequest.getProductId())
                        .orElseThrow(() -> new RuntimeException("Product not found"));
                if (product.getStock() < itemRequest.getQuantity()) {
                    return ResponseEntity.badRequest().body("Product " + product.getName() + " does not have enough stock");
                }
            }


            order.getOrderItems().clear();


            for (OrderItemRequest itemRequest : request.getItems()) {
                Product product = productRepository.findById(itemRequest.getProductId())
                        .orElseThrow(() -> new RuntimeException("Product not found"));

                product.setStock(product.getStock() - itemRequest.getQuantity());
                productRepository.save(product);

                BigDecimal price = product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity()));

                OrderItem newItem = OrderItem.builder()
                        .order(order)
                        .product(product)
                        .quantity(itemRequest.getQuantity())
                        .price(price)
                        .build();

                order.getOrderItems().add(newItem);
            }
        }

        order.setOrderDate(LocalDateTime.now());
        orderRepository.save(order);

        return ResponseEntity.ok(order);
    }




    public ResponseEntity<?> deleteOrder(Long id){
        Optional<Order> order = orderRepository.findById(id);

        if (order.isPresent()){
            Order orderToDelete = order.get();
            orderToDelete.setStatus(Status.CANCELLED);
            orderRepository.save(orderToDelete);
            return ResponseEntity.ok("Order deleted");
        } else {
            return ResponseEntity.badRequest().body("Order not found");
        }
    }


}
