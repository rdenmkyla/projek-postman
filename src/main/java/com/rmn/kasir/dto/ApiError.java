package com.rmn.kasir.dto;

// Bentuk respons error yang dipakai di semua endpoint.
public record ApiError(int status, String error, String message, String path) {
}
