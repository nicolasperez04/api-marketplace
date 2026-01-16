package com.nicolas.MarketPlace.service;

import com.nicolas.MarketPlace.Model.ProductRequest;
import com.nicolas.MarketPlace.entity.Category;
import com.nicolas.MarketPlace.entity.Product;
import com.nicolas.MarketPlace.entity.RoleUser;
import com.nicolas.MarketPlace.entity.User;
import com.nicolas.MarketPlace.repository.ProductRepository;
import com.nicolas.MarketPlace.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.client.ExpectedCount.times;

class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProductService productService;

    private Product product;

    private ProductRequest request;

    private User owner;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
         product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setPrice(BigDecimal.valueOf(100));
        product.setDescription("This is a test product");
        product.setCategory(Category.ELECTRONICS);

         request = new ProductRequest();
        request.setName("Test Product");
        request.setPrice(BigDecimal.valueOf(100));
        request.setDescription("This is a test product");
        request.setCategory(Category.ELECTRONICS);
        request.setOwnerId(1L);

        owner = new User();
        owner.setId(1L);
        owner.setUsername("testuser");
        owner.setRole(RoleUser.SELLER);
    }

    @Test
    void getProducts() {

        List<Product> products = List.of(product);

        when(productRepository.findAll()).thenReturn(products);

        ResponseEntity<?> response = productService.getProducts();

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody() instanceof List);
        List<Product> responseBody = (List<Product>) response.getBody();
        assertEquals(1, responseBody.size());
        assertEquals("Test Product", responseBody.get(0).getName());

        verify(productRepository).findAll();

    }

    @Test
    void createProduct() {

        when(userRepository.findById(owner.getId())).thenReturn(Optional.of(owner));

        ResponseEntity<?> response = productService.createProduct(request);

        assertEquals(200, response.getStatusCodeValue());
        assertTrue(response.getBody() instanceof Product);

        Product createdProduct = (Product) response.getBody();
        assertEquals("Test Product", createdProduct.getName());
        assertEquals(BigDecimal.valueOf(100), createdProduct.getPrice());
        assertEquals("This is a test product", createdProduct.getDescription());
        assertEquals(Category.ELECTRONICS, createdProduct.getCategory());
        assertEquals(owner, createdProduct.getOwner());

        verify(productRepository).save(createdProduct);
        verify(userRepository).findById(owner.getId());

    }

    @Test
    void createProduct_shouldReturnBadRequest_whenRequiredFieldsAreMissing() {
        ProductRequest request = new ProductRequest();

        ResponseEntity<?> response = productService.createProduct(request);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Name, price and ownerId are required", response.getBody());
    }

    @Test
    void createProduct_shouldReturnNotFound_whenOwnerNotExists() {
        ProductRequest request = new ProductRequest();
        request.setName("Test");
        request.setPrice(BigDecimal.valueOf(100));
        request.setOwnerId(99L);

        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseEntity<?> response = productService.createProduct(request);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Owner not found", response.getBody());
    }
    @Test
    void createProduct_shouldReturnForbidden_whenUserIsNotSeller() {
        ProductRequest request = new ProductRequest();
        request.setName("Test");
        request.setPrice(BigDecimal.valueOf(100));
        request.setOwnerId(1L);

        User user = new User();
        user.setId(1L);
        user.setRole(RoleUser.USER);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        ResponseEntity<?> response = productService.createProduct(request);

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals("User does not have permission to create products", response.getBody());
    }


}