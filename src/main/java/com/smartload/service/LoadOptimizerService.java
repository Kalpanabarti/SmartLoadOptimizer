package com.smartload.service;

import com.smartload.engine.OptimizationEngine;
import com.smartload.model.Order;
import com.smartload.model.OptimizeRequest;
import com.smartload.model.OptimizeResponse;
import com.smartload.model.Truck;
import com.smartload.validation.RequestValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LoadOptimizerService {

    private final OptimizationEngine engine;
    private final RequestValidator validator;

    public OptimizeResponse optimize(OptimizeRequest request) {

        validator.validate(request);

        Truck truck = request.getTruck();
        List<Order> orders = request.getOrders();

        // Group orders by lane (origin + destination)
        Map<String, List<Order>> ordersByLane =
                orders.stream()
                        .collect(Collectors.groupingBy(
                                o -> o.getOrigin() + "->" + o.getDestination()
                        ));

        OptimizeResponse bestResponse = null;
        long bestRevenue = 0;

        // Run optimization per compatible lane
        for (List<Order> laneOrders : ordersByLane.values()) {

            OptimizeResponse response =
                    engine.solve(truck, laneOrders);

            if (response.getTotalPayoutCents() > bestRevenue) {
                bestRevenue = response.getTotalPayoutCents();
                bestResponse = response;
            }
        }

        // If no feasible combination found, return empty result
        if (bestResponse == null) {
            return OptimizeResponse.builder()
                    .truckId(truck.getId())
                    .selectedOrderIds(Collections.emptyList())
                    .totalPayoutCents(0)
                    .totalWeightLbs(0)
                    .totalVolumeCuft(0)
                    .utilizationWeightPercent(0)
                    .utilizationVolumePercent(0)
                    .build();
        }

        return bestResponse;
    }
}
