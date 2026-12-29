package com.rmn.kasir.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.rmn.kasir.config.AppConfig;
import com.rmn.kasir.dto.CreateSaleRequest;
import com.rmn.kasir.dto.SaleItemRequest;
import com.rmn.kasir.dto.SaleResponse;
import com.rmn.kasir.dto.SaleSummaryResponse;
import com.rmn.kasir.exception.ApiException;
import com.rmn.kasir.model.Product;
import com.rmn.kasir.model.Sale;
import com.rmn.kasir.model.SaleItem;
import com.rmn.kasir.repository.ProductRepository;
import com.rmn.kasir.repository.SaleRepository;

// Logika transaksi penjualan, riwayat, dan ringkasan harian.
@Service
public class SaleService {

    private static final DateTimeFormatter RECEIPT_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final Clock clock;

    public SaleService(SaleRepository saleRepository, ProductRepository productRepository, Clock clock) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.clock = clock;
    }

    // Alur buat transaksi:
    // 1. rapikan kode produk dan tolak item duplikat,
    // 2. kunci baris produk lalu cek stok,
    // 3. hitung subtotal, total, dan kembalian di server,
    // 4. kurangi stok lalu simpan transaksi + item,
    // 5. buat nomor struk TRX-YYYYMMDD-000001.
    // Semua langkah ada dalam satu @Transactional; kalau ada error, semuanya dibatalkan.
    @Transactional
    public SaleResponse create(CreateSaleRequest request, String username) {
        Map<String, Integer> quantities = normalizeItems(request.items());

        BigDecimal total = money(BigDecimal.ZERO);
        Map<Product, Integer> taken = new LinkedHashMap<>();

        for (Map.Entry<String, Integer> entry : quantities.entrySet()) {
            String code = entry.getKey();
            int qty = entry.getValue();

            Product product = productRepository.findByCodeForUpdate(code)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                            "Produk tidak ditemukan: " + code));

            if (product.getStock() < qty) {
                throw new ApiException(HttpStatus.CONFLICT,
                        "Stok tidak cukup untuk " + code + " (tersedia " + product.getStock()
                                + ", diminta " + qty + ")");
            }

            BigDecimal subtotal = money(product.getPrice().multiply(BigDecimal.valueOf(qty)));
            total = total.add(subtotal);
            taken.put(product, qty);
        }

        total = money(total);
        BigDecimal paidAmount = money(request.paidAmount());
        if (paidAmount.compareTo(total) < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Pembayaran kurang dari total: " + total.toPlainString());
        }
        BigDecimal change = money(paidAmount.subtract(total));

        LocalDateTime now = LocalDateTime.now(clock.withZone(AppConfig.ZONE));
        Sale sale = new Sale(username, total, paidAmount, change, now);

        for (Map.Entry<Product, Integer> entry : taken.entrySet()) {
            Product product = entry.getKey();
            int qty = entry.getValue();
            BigDecimal unitPrice = money(product.getPrice());
            BigDecimal subtotal = money(unitPrice.multiply(BigDecimal.valueOf(qty)));

            sale.addItem(new SaleItem(product, product.getCode(), product.getName(), unitPrice, qty, subtotal));
            product.setStock(product.getStock() - qty);
        }

        saleRepository.saveAndFlush(sale);
        sale.setReceiptNumber(formatReceiptNumber(now.toLocalDate(), sale.getId()));
        saleRepository.saveAndFlush(sale);

        return SaleResponse.from(sale);
    }

    // Riwayat transaksi. Filter from/to harus diisi berdua; kalau tidak, tampil semua.
    @Transactional(readOnly = true)
    public List<SaleResponse> list(LocalDate from, LocalDate to) {
        List<Sale> sales;
        if (from == null && to == null) {
            sales = saleRepository.findAllByOrderByCreatedAtDescIdDesc();
        } else {
            if (from == null || to == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Parameter from dan to harus diisi berdua");
            }
            if (from.isAfter(to)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Parameter from tidak boleh setelah to");
            }
            sales = saleRepository.findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDescIdDesc(
                    from.atStartOfDay(), to.plusDays(1).atStartOfDay());
        }
        return sales.stream().map(SaleResponse::from).toList();
    }

    // Detail satu struk berdasarkan nomor struk.
    @Transactional(readOnly = true)
    public SaleResponse get(String receiptNumber) {
        String normalized = receiptNumber.trim().toUpperCase(Locale.ROOT);
        Sale sale = saleRepository.findByReceiptNumber(normalized)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Transaksi tidak ditemukan: " + normalized));
        return SaleResponse.from(sale);
    }

    // Ringkasan harian: jumlah transaksi, total item terjual, dan total omzet.
    @Transactional(readOnly = true)
    public SaleSummaryResponse summary(LocalDate date) {
        LocalDate day = date != null ? date : LocalDate.now(clock.withZone(AppConfig.ZONE));
        List<Sale> sales = saleRepository.findByCreatedAtGreaterThanEqualAndCreatedAtLessThan(
                day.atStartOfDay(), day.plusDays(1).atStartOfDay());

        long totalItemsSold = 0;
        BigDecimal totalRevenue = money(BigDecimal.ZERO);
        for (Sale sale : sales) {
            totalRevenue = totalRevenue.add(sale.getTotal());
            for (SaleItem item : sale.getItems()) {
                totalItemsSold += item.getQty();
            }
        }

        return new SaleSummaryResponse(day, sales.size(), totalItemsSold, money(totalRevenue));
    }

    // Ubah daftar item menjadi map kode -> qty; kode yang sama dua kali ditolak.
    private Map<String, Integer> normalizeItems(List<SaleItemRequest> items) {
        Map<String, Integer> quantities = new TreeMap<>();
        for (SaleItemRequest item : items) {
            String code = item.productCode().trim().toUpperCase(Locale.ROOT);
            if (quantities.containsKey(code)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Kode produk duplikat dalam satu transaksi: " + code);
            }
            quantities.put(code, item.qty());
        }
        return quantities;
    }

    private static String formatReceiptNumber(LocalDate date, Long saleId) {
        return "TRX-" + date.format(RECEIPT_DATE) + "-" + String.format("%06d", saleId);
    }

    private static BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
