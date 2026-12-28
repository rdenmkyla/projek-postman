package com.rmn.kasir.dto;

public record ApiError(int status, String error, String message, String path) {
}
