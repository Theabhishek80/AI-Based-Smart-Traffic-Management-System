package com.traffic.dto;
import jakarta.validation.constraints.*;
public record ObservationRequest(@NotNull Long intersectionId, @NotBlank String direction,
 @Min(0) int vehicleCount, @Min(0) int cars, @Min(0) int motorcycles,
 @Min(0) int buses, @Min(0) int trucks) {}
