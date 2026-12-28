package com.rmn.kasir;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

class SaleIntegrationTest extends IntegrationTestSupport {

    @Test
    void buatTransaksiMenghitungTotalKembalianDanMengurangiStok() throws Exception {
        String token = login();

        MvcResult result = mockMvc.perform(post("/api/sales")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"items":[{"productCode":"P003","qty":1},{"productCode":"p001","qty":2}],"paidAmount":50000}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.receiptNumber").value(matchesPattern("^TRX-20261228-\\d{6}$")))
                .andExpect(jsonPath("$.createdAt").value("2026-12-28T14:05:00"))
                .andExpect(jsonPath("$.cashier").value("admin"))
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.items[0].productCode").value("P001"))
                .andExpect(jsonPath("$.items[0].productName").value("Kopi Susu"))
                .andExpect(jsonPath("$.items[0].unitPrice").value(12000.00))
                .andExpect(jsonPath("$.items[0].qty").value(2))
                .andExpect(jsonPath("$.items[0].subtotal").value(24000.00))
                .andExpect(jsonPath("$.items[1].productCode").value("P003"))
                .andExpect(jsonPath("$.items[1].subtotal").value(5000.00))
                .andExpect(jsonPath("$.total").value(29000.00))
                .andExpect(jsonPath("$.paidAmount").value(50000.00))
                .andExpect(jsonPath("$.change").value(21000.00))
                .andReturn();

        String receiptNumber = objectMapper.readTree(result.getResponse().getContentAsString())
                .get("receiptNumber").asText();

        mockMvc.perform(get("/api/products/P001").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(48));

        mockMvc.perform(get("/api/products/P003").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(39));

        mockMvc.perform(get("/api/products/P002").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(30));

        mockMvc.perform(get("/api/sales/" + receiptNumber)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.receiptNumber").value(receiptNumber))
                .andExpect(jsonPath("$.total").value(29000.00))
                .andExpect(jsonPath("$.change").value(21000.00))
                .andExpect(jsonPath("$.items", hasSize(2)));

        mockMvc.perform(get("/api/sales/summary").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.date").value("2026-12-28"))
                .andExpect(jsonPath("$.totalTransactions").value(1))
                .andExpect(jsonPath("$.totalItemsSold").value(3))
                .andExpect(jsonPath("$.totalRevenue").value(29000.00));
    }

    @Test
    void riwayatTransaksiFilterTanggalDanUrutanTerbaru() throws Exception {
        String token = login();

        MvcResult first = mockMvc.perform(post("/api/sales")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"items":[{"productCode":"P002","qty":1}],"paidAmount":8000}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.change").value(0.00))
                .andReturn();
        String firstReceipt = objectMapper.readTree(first.getResponse().getContentAsString())
                .get("receiptNumber").asText();

        MvcResult second = mockMvc.perform(post("/api/sales")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"items":[{"productCode":"P003","qty":1}],"paidAmount":5000}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.change").value(0.00))
                .andReturn();
        String secondReceipt = objectMapper.readTree(second.getResponse().getContentAsString())
                .get("receiptNumber").asText();

        mockMvc.perform(get("/api/sales").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].receiptNumber").value(secondReceipt))
                .andExpect(jsonPath("$[1].receiptNumber").value(firstReceipt));

        mockMvc.perform(get("/api/sales").param("from", "2026-12-28").param("to", "2026-12-28")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));

        mockMvc.perform(get("/api/sales").param("from", "2026-12-29").param("to", "2026-12-29")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/api/sales").param("from", "2026-12-28")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Parameter from dan to harus diisi berdua"));

        mockMvc.perform(get("/api/sales").param("to", "2026-12-28")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Parameter from dan to harus diisi berdua"));

        mockMvc.perform(get("/api/sales").param("from", "2026-12-29").param("to", "2026-12-28")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Parameter from tidak boleh setelah to"));

        mockMvc.perform(get("/api/sales").param("from", "28-12-2026").param("to", "2026-12-28")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Format tanggal tidak valid. Gunakan YYYY-MM-DD"));

        mockMvc.perform(get("/api/sales/summary").param("date", "2026-12-29")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.date").value("2026-12-29"))
                .andExpect(jsonPath("$.totalTransactions").value(0))
                .andExpect(jsonPath("$.totalItemsSold").value(0))
                .andExpect(jsonPath("$.totalRevenue").value(0.00));

        mockMvc.perform(get("/api/sales/summary").param("date", "2026-12-28")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTransactions").value(2))
                .andExpect(jsonPath("$.totalItemsSold").value(2))
                .andExpect(jsonPath("$.totalRevenue").value(13000.00));
    }

    @Test
    void pembayaranKurangMengembalikan400TanpaMengubahStok() throws Exception {
        String token = login();

        mockMvc.perform(post("/api/sales")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"items":[{"productCode":"P002","qty":1}],"paidAmount":7000}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Pembayaran kurang dari total: 8000.00"))
                .andExpect(jsonPath("$.path").value("/api/sales"));

        mockMvc.perform(get("/api/products/P002").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(30));

        mockMvc.perform(get("/api/sales").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void stokKurangMengembalikan409DanTidakAdaStokYangBerubah() throws Exception {
        String token = login();

        mockMvc.perform(post("/api/sales")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"items":[{"productCode":"P001","qty":2},{"productCode":"P002","qty":99}],"paidAmount":999999}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Stok tidak cukup untuk P002 (tersedia 30, diminta 99)"))
                .andExpect(jsonPath("$.path").value("/api/sales"));

        mockMvc.perform(get("/api/products/P001").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(50));

        mockMvc.perform(get("/api/products/P002").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(30));

        mockMvc.perform(get("/api/sales").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void produkTidakAdaMengembalikan404TanpaMengubahStok() throws Exception {
        String token = login();

        mockMvc.perform(post("/api/sales")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"items":[{"productCode":"P001","qty":1},{"productCode":"P999","qty":1}],"paidAmount":50000}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Produk tidak ditemukan: P999"))
                .andExpect(jsonPath("$.path").value("/api/sales"));

        mockMvc.perform(get("/api/products/P001").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(50));

        mockMvc.perform(get("/api/sales").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void kodeProdukDuplikatDalamTransaksiMengembalikan400() throws Exception {
        String token = login();

        mockMvc.perform(post("/api/sales")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"items":[{"productCode":"P001","qty":1},{"productCode":"p001","qty":1}],"paidAmount":50000}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Kode produk duplikat dalam satu transaksi: P001"));

        mockMvc.perform(get("/api/products/P001").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(50));

        mockMvc.perform(get("/api/sales").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void validasiRequestPenjualanMengembalikan400() throws Exception {
        String token = login();

        mockMvc.perform(post("/api/sales")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[],\"paidAmount\":50000}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Daftar item wajib diisi"));

        mockMvc.perform(post("/api/sales")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"productCode\":\"P001\",\"qty\":0}],\"paidAmount\":50000}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Qty minimal 1"));

        mockMvc.perform(post("/api/sales")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"productCode\":\"P001\",\"qty\":1}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Pembayaran wajib diisi"));

        mockMvc.perform(post("/api/sales")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":["))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Format JSON tidak valid"))
                .andExpect(jsonPath("$.path").value("/api/sales"));
    }

    @Test
    void transaksiTidakAda404DanTidakBisaDiubahAtauDihapus() throws Exception {
        String token = login();

        mockMvc.perform(get("/api/sales/TRX-20261228-999999")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Transaksi tidak ditemukan: TRX-20261228-999999"));

        MvcResult result = mockMvc.perform(post("/api/sales")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"items":[{"productCode":"P002","qty":1}],"paidAmount":8000}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String receiptNumber = objectMapper.readTree(result.getResponse().getContentAsString())
                .get("receiptNumber").asText();

        mockMvc.perform(delete("/api/sales/" + receiptNumber)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.error").value("Method Not Allowed"))
                .andExpect(jsonPath("$.message")
                        .value("Method DELETE tidak didukung untuk /api/sales/" + receiptNumber))
                .andExpect(jsonPath("$.path").value("/api/sales/" + receiptNumber));

        mockMvc.perform(put("/api/sales/" + receiptNumber)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.message")
                        .value("Method PUT tidak didukung untuk /api/sales/" + receiptNumber));

        mockMvc.perform(get("/api/sales/" + receiptNumber)
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(8000.00));
    }
}
