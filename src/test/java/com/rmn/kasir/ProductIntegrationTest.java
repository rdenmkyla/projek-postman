package com.rmn.kasir;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

class ProductIntegrationTest extends IntegrationTestSupport {

    @Test
    void daftarProdukSeedTerurutBerdasarkanKode() throws Exception {
        mockMvc.perform(get("/api/products").header(HttpHeaders.AUTHORIZATION, authHeader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].code").value("P001"))
                .andExpect(jsonPath("$[0].name").value("Kopi Susu"))
                .andExpect(jsonPath("$[0].category").value("Minuman"))
                .andExpect(jsonPath("$[0].price").value(12000.00))
                .andExpect(jsonPath("$[0].stock").value(50))
                .andExpect(jsonPath("$[1].code").value("P002"))
                .andExpect(jsonPath("$[2].code").value("P003"));
    }

    @Test
    void cariProdukBerdasarkanNamaAtauKode() throws Exception {
        String token = login();

        mockMvc.perform(get("/api/products").param("search", "kopi")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].code").value("P001"));

        mockMvc.perform(get("/api/products").param("search", "p002")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Roti Coklat"));
    }

    @Test
    void detailProdukMenormalisasiKodeKeHurufBesar() throws Exception {
        mockMvc.perform(get("/api/products/p001").header(HttpHeaders.AUTHORIZATION, authHeader()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("P001"))
                .andExpect(jsonPath("$.name").value("Kopi Susu"));
    }

    @Test
    void tambahProdukBerhasilDanMengembalikan201() throws Exception {
        String token = login();

        mockMvc.perform(post("/api/products")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code":"p004","name":"  Es Teh Manis  ","category":" Minuman ","price":6000,"stock":25}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("P004"))
                .andExpect(jsonPath("$.name").value("Es Teh Manis"))
                .andExpect(jsonPath("$.category").value("Minuman"))
                .andExpect(jsonPath("$.price").value(6000.00))
                .andExpect(jsonPath("$.stock").value(25));

        mockMvc.perform(get("/api/products/P004").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Es Teh Manis"));

        mockMvc.perform(get("/api/products").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)));
    }

    @Test
    void tambahProdukDenganKodeDuplikatMengembalikan409() throws Exception {
        mockMvc.perform(post("/api/products")
                        .header(HttpHeaders.AUTHORIZATION, authHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code":"p001","name":"Kopi Lain","category":"Minuman","price":15000,"stock":5}
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Kode produk sudah dipakai: P001"))
                .andExpect(jsonPath("$.path").value("/api/products"));
    }

    @Test
    void tambahProdukDenganDataTidakValidMengembalikan400() throws Exception {
        String token = login();

        mockMvc.perform(post("/api/products")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code":"P004","name":"Es Teh","category":"Minuman","price":0,"stock":5}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Harga harus lebih dari 0"))
                .andExpect(jsonPath("$.path").value("/api/products"));

        mockMvc.perform(post("/api/products")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code":"P004","name":"Es Teh","category":"Minuman","price":5000,"stock":-1}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Stok tidak boleh negatif"));
    }

    @Test
    void detailProdukTidakAdaMengembalikan404() throws Exception {
        mockMvc.perform(get("/api/products/P999").header(HttpHeaders.AUTHORIZATION, authHeader()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Produk tidak ditemukan: P999"))
                .andExpect(jsonPath("$.path").value("/api/products/P999"));
    }

    @Test
    void ubahProdukBerhasil() throws Exception {
        String token = login();

        mockMvc.perform(post("/api/products")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code":"P004","name":"Es Teh Manis","category":"Minuman","price":6000,"stock":25}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(put("/api/products/p004")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Es Teh Jumbo","category":"Minuman","price":8000,"stock":12}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("P004"))
                .andExpect(jsonPath("$.name").value("Es Teh Jumbo"))
                .andExpect(jsonPath("$.price").value(8000.00))
                .andExpect(jsonPath("$.stock").value(12));

        mockMvc.perform(get("/api/products/P004").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Es Teh Jumbo"))
                .andExpect(jsonPath("$.stock").value(12));
    }

    @Test
    void ubahProdukTidakAdaMengembalikan404() throws Exception {
        mockMvc.perform(put("/api/products/P999")
                        .header(HttpHeaders.AUTHORIZATION, authHeader())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Tidak Ada","category":"Uji","price":1000,"stock":1}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Produk tidak ditemukan: P999"));
    }

    @Test
    void hapusProdukBelumTerjualMengembalikan204() throws Exception {
        String token = login();

        mockMvc.perform(post("/api/products")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code":"P004","name":"Produk Sementara","category":"Uji","price":1000,"stock":1}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/products/P004").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        mockMvc.perform(get("/api/products/P004").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isNotFound());
    }

    @Test
    void hapusProdukYangSudahTerjualMengembalikan409() throws Exception {
        String token = login();

        mockMvc.perform(post("/api/sales")
                        .header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"items":[{"productCode":"P001","qty":1}],"paidAmount":12000}
                                """))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/products/P001").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message")
                        .value("Produk sudah dipakai transaksi dan tidak bisa dihapus: P001"))
                .andExpect(jsonPath("$.path").value("/api/products/P001"));

        mockMvc.perform(get("/api/products/P001").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(49));
    }
}
