package com.rmn.kasir.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

// Tabel sale_items. Nama dan harga produk disalin (snapshot) saat transaksi,
// jadi struk lama tidak berubah walaupun produknya nanti diubah.
@Entity
@Table(name = "sale_items")
public class SaleItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sale_id", nullable = false)
    private Sale sale;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "product_code", nullable = false, length = 20)
    private String productCode;

    @Column(name = "product_name", nullable = false, length = 100)
    private String productName;

    @Column(name = "unit_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private int qty;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal subtotal;

    protected SaleItem() {
    }

    public SaleItem(Product product, String productCode, String productName,
                    BigDecimal unitPrice, int qty, BigDecimal subtotal) {
        this.product = product;
        this.productCode = productCode;
        this.productName = productName;
        this.unitPrice = unitPrice;
        this.qty = qty;
        this.subtotal = subtotal;
    }

    void setSale(Sale sale) {
        this.sale = sale;
    }

    public Long getId() {
        return id;
    }

    public Product getProduct() {
        return product;
    }

    public String getProductCode() {
        return productCode;
    }

    public String getProductName() {
        return productName;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQty() {
        return qty;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
}
