package com.rmn.kasir.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rmn.kasir.dto.CreateProductRequest;
import com.rmn.kasir.dto.ProductResponse;
import com.rmn.kasir.dto.UpdateProductRequest;
import com.rmn.kasir.exception.ApiException;
import com.rmn.kasir.model.Product;
import com.rmn.kasir.repository.ProductRepository;
import com.rmn.kasir.repository.SaleItemRepository;

// Logika produk: pencarian, tambah, ubah, hapus, dan aturan kode unik.
@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final SaleItemRepository saleItemRepository;

    public ProductService(ProductRepository productRepository, SaleItemRepository saleItemRepository) {
        this.productRepository = productRepository;
        this.saleItemRepository = saleItemRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> list(String search) {
        List<Product> products;
        // Kalau search kosong, tampilkan semua produk urut kode.
        if (search == null || search.isBlank()) {
            products = productRepository.findAllByOrderByCodeAsc();
        } else {
            String keyword = search.trim();
            products = productRepository
                    .findByCodeContainingIgnoreCaseOrNameContainingIgnoreCaseOrderByCodeAsc(keyword, keyword);
        }
        return products.stream().map(ProductResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse get(String code) {
        return ProductResponse.from(findProduct(normalizeCode(code)));
    }

    @Transactional
    public ProductResponse create(CreateProductRequest request) {
        String code = normalizeCode(request.code());
        if (productRepository.existsByCode(code)) {
            throw duplicateCode(code);
        }

        Product product = new Product(
                code,
                request.name().trim(),
                request.category().trim(),
                money(request.price()),
                request.stock());
        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public ProductResponse update(String code, UpdateProductRequest request) {
        Product product = findProduct(normalizeCode(code));
        product.update(
                request.name().trim(),
                request.category().trim(),
                money(request.price()),
                request.stock());
        return ProductResponse.from(product);
    }

    @Transactional
    public void delete(String code) {
        Product product = findProduct(normalizeCode(code));
        // Produk yang sudah pernah terjual tidak boleh dihapus supaya riwayat tetap valid.
        if (saleItemRepository.existsByProduct_Id(product.getId())) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Produk sudah dipakai transaksi dan tidak bisa dihapus: " + product.getCode());
        }
        productRepository.delete(product);
        productRepository.flush();
    }

    private Product findProduct(String code) {
        return productRepository.findByCode(code)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Produk tidak ditemukan: " + code));
    }

    private ApiException duplicateCode(String code) {
        return new ApiException(HttpStatus.CONFLICT, "Kode produk sudah dipakai: " + code);
    }

    private static String normalizeCode(String code) {
        return code.trim().toUpperCase(Locale.ROOT);
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
