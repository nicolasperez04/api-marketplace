package com.nicolas.MarketPlace.service;

import com.nicolas.MarketPlace.Model.ProductRequest;
import com.nicolas.MarketPlace.entity.Active;
import com.nicolas.MarketPlace.entity.Product;
import com.nicolas.MarketPlace.entity.RoleUser;
import com.nicolas.MarketPlace.entity.User;
import com.nicolas.MarketPlace.repository.ProductRepository;
import com.nicolas.MarketPlace.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    public ResponseEntity<?> getProducts(){
        return ResponseEntity.ok(productRepository.findAll());
    }
    public ResponseEntity<?> createProduct(ProductRequest request){

        if (request.getName() == null || request.getPrice() == null || request.getOwnerId() == null){
            return ResponseEntity.badRequest().body("Name, price and ownerId are required");
        }



        Optional<User> owner = userRepository.findById(request.getOwnerId());



        if (owner.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Owner not found");
        }


        User user = owner.get();

        if (user.getRole() != RoleUser.SELLER) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("User does not have permission to create products");
        }

        BigDecimal Price = request.getPrice();

        if (Price.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body("Price must be greater than zero");
        }

        Product product = new Product();
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setCategory(request.getCategory());
        product.setPrice(request.getPrice());
        product.setOwner(owner.get());
        product.setStock(request.getStock());
        product.setActive(Active.ACTIVE);
        productRepository.save(product);

        return ResponseEntity.ok(product);

    }



    public ResponseEntity<?> getProductsByOwner(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        return ResponseEntity.ok(
                productRepository.findAll().stream()
                        .filter(order -> order.getOwner().getUsername().equals(username))
                        .collect(Collectors.toList())
        );
    }

    public ResponseEntity<?> getProductById(Long id){
        Optional<Product> product = productRepository.findById(id);
        if (product.isPresent()){
            return ResponseEntity.ok(product.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    public ResponseEntity<?> updateProduct(Long id, ProductRequest request){
        Optional<Product> product = productRepository.findById(id);

        if (product.get().getOwner().getId() != request.getOwnerId()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You do not have permission to update this product");
        }

        Optional<User> ownerOptional = userRepository.findById(request.getOwnerId());
        if (ownerOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Owner not found");
        }
        User owner = ownerOptional.get();

        BigDecimal Price = request.getPrice();

        if (Price.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body("Price must be greater than zero");
        }

        if (product.isPresent()){

            if (request.getName() == null || request.getPrice() == null || request.getOwnerId() == null){
                return ResponseEntity.badRequest().body("Name, price and ownerId are required");
            }

            Product p = product.get();
            p.setName(request.getName());
            p.setDescription(request.getDescription());
            p.setCategory(request.getCategory());
            p.setPrice(request.getPrice());
            p.setOwner(owner);
            p.setStock(request.getStock());
            productRepository.save(p);
            return ResponseEntity.ok(p);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    public ResponseEntity<?> deleteProduct(Long id){

        Optional<Product> productOptional = productRepository.findById(id);

        Product product = productOptional.get();

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        if (!product.getOwner().getName().equals(username)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("You are not authorized to delete this product");
        }

        product.setActive(Active.INACTIVE);
        productRepository.save(product);

        return ResponseEntity.ok("Product disabled");
    }

}
