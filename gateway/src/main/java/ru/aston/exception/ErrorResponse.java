package ru.aston.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;


@AllArgsConstructor
@Getter
public class ErrorResponse {
    Instant timestamp;
    int status;
    String error;
    String service;
    String message;
    String path;
}
