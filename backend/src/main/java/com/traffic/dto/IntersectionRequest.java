package com.traffic.dto;
import jakarta.validation.constraints.NotBlank;
public record IntersectionRequest(@NotBlank String name, String location) {}
