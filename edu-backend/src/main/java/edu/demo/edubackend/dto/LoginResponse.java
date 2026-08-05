package edu.demo.edubackend.dto;

public record LoginResponse(String token, String role, String name) {}
