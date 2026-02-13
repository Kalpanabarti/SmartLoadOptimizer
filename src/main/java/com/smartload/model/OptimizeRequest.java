package com.smartload.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class OptimizeRequest {

    @Valid
    @NotNull
    private Truck truck;

    @Valid
    @NotEmpty
    private List<Order> orders;

}
