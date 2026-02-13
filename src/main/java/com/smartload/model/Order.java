package com.smartload.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;

import java.time.LocalDate;

@Data
public class Order {
    @NotBlank
    private String id;

    @Positive
    private long payoutCents;

    @Positive
    private long weightLbs;

    @Positive
    private long volumeCuft;

    @NotBlank
    private String origin;

    @NotBlank
    private String destination;

    @NotNull
    private LocalDate pickupDate;

    @NotNull
    private LocalDate deliveryDate;

    private boolean isHazmat;
}
