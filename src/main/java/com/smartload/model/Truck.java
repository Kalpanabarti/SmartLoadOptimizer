package com.smartload.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class Truck {

    @NotBlank
    private String id;

    @Positive
    private long maxWeightLbs;

    @Positive
    private long maxVolumeCuft;
}
