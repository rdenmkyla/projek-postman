package com.rmn.kasir.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rmn.kasir.dto.CreateProductRequest;
import com.rmn.kasir.dto.ProductResponse;
import com.rmn.kasir.dto.UpdateProductRequest;
import com.rmn.kasir.service.ProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // GET /api/products?search=... (search opsional, mencari di kode atau nama)
    @GetMapping
    public List<ProductResponse> list(@RequestParam(required = false) String search) {
        return productService.list(search);
    }

    // GET /api/products/{code}
    @GetMapping("/{code}")
    public ProductResponse get(@PathVariable String code) {
        return productService.get(code);
    }

    // POST /api/products
    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productService.create(request));
    }

    // PUT /api/products/{code} (semua field wajib diisi)
    @PutMapping("/{code}")
    public ProductResponse update(@PathVariable String code,
                                  @Valid @RequestBody UpdateProductRequest request) {
        return productService.update(code, request);
    }

    // DELETE /api/products/{code}
    @DeleteMapping("/{code}")
    public ResponseEntity<Void> delete(@PathVariable String code) {
        productService.delete(code);
        return ResponseEntity.noContent().build();
    }
}
