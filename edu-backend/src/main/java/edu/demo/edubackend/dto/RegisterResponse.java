package edu.demo.edubackend.dto;

public record RegisterResponse(
        String message,
        String name,
        String email,
        String role
) {}

