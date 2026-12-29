package com.rmn.kasir.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.rmn.kasir.model.AppUser;
import com.rmn.kasir.model.Product;
import com.rmn.kasir.repository.ProductRepository;
import com.rmn.kasir.repository.UserRepository;

// Mengisi data awal saat aplikasi start: akun admin dan produk contoh.
// Aman dijalankan berulang karena data dicek dulu sebelum dibuat.
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(UserRepository userRepository, ProductRepository productRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        // Akun default untuk login: admin / 123.
        if (!userRepository.existsByUsername("admin")) {
            userRepository.save(new AppUser("admin", passwordEncoder.encode("123"), "ADMIN"));
        }

        // Produk contoh.
        seedProduct("P001", "Kopi Susu", "Minuman", "12000.00", 50);
        seedProduct("P002", "Roti Coklat", "Makanan", "8000.00", 30);
        seedProduct("P003", "Teh Botol", "Minuman", "5000.00", 40);
    }

    private void seedProduct(String code, String name, String category, String price, int stock) {
        if (!productRepository.existsByCode(code)) {
            productRepository.save(new Product(code, name, category, new BigDecimal(price), stock));
        }
    }
}
