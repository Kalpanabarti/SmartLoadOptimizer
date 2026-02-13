package com.smartload.engine;

import com.smartload.model.Order;
import com.smartload.model.OptimizeResponse;
import com.smartload.model.Truck;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class OptimizationEngine {

    public OptimizeResponse solve(Truck truck, List<Order> orders) {

        if (truck == null || orders == null || orders.isEmpty()) {
            return emptyResponse(truck);
        }

        int n = orders.size();

        long bestRevenue = 0;
        long bestWeight = 0;
        long bestVolume = 0;
        int bestMask = 0;

        int totalCombinations = 1 << n;

        // Bitmask enumeration (2^n)
        for (int mask = 0; mask < totalCombinations; mask++) {

            long weight = 0;
            long volume = 0;
            long revenue = 0;

            List<Order> selected = new ArrayList<>();
            boolean valid = true;

            for (int i = 0; i < n; i++) {

                if ((mask & (1 << i)) != 0) {

                    Order o = orders.get(i);

                    selected.add(o);

                    weight += o.getWeightLbs();
                    volume += o.getVolumeCuft();
                    revenue += o.getPayoutCents();

                    // capacity pruning (fast exit)
                    if (weight > truck.getMaxWeightLbs()
                            || volume > truck.getMaxVolumeCuft()) {
                        valid = false;
                        break;
                    }
                }
            }

            if (!valid) continue;

            if (!isCompatible(selected)) continue;

            if (revenue > bestRevenue) {
                bestRevenue = revenue;
                bestWeight = weight;
                bestVolume = volume;
                bestMask = mask;
            }
        }

        return buildResponse(truck, orders,
                bestMask, bestRevenue, bestWeight, bestVolume);
    }


    private boolean isCompatible(List<Order> orders) {

        if (orders.isEmpty()) return true;

        String origin = orders.get(0).getOrigin();
        String dest = orders.get(0).getDestination();

        boolean hasHazmat = false;

        for (Order o : orders) {

            // same lane rule
            if (!origin.equals(o.getOrigin())
                    || !dest.equals(o.getDestination())) {
                return false;
            }


            if (o.isHazmat()) {
                if (orders.size() > 1) return false;
                hasHazmat = true;
            }

            LocalDate pickup = o.getPickupDate();
            LocalDate delivery = o.getDeliveryDate();

            if (pickup.isAfter(delivery)) return false;
        }

        return true;
    }


    private OptimizeResponse buildResponse(
            Truck truck,
            List<Order> orders,
            int mask,
            long revenue,
            long weight,
            long volume) {

        List<String> selectedIds = new ArrayList<>();

        for (int i = 0; i < orders.size(); i++) {
            if ((mask & (1 << i)) != 0) {
                selectedIds.add(orders.get(i).getId());
            }
        }

        double weightUtil =
                truck.getMaxWeightLbs() == 0 ? 0 :
                        (double) weight * 100 / truck.getMaxWeightLbs();

        double volumeUtil =
                truck.getMaxVolumeCuft() == 0 ? 0 :
                        (double) volume * 100 / truck.getMaxVolumeCuft();

        return OptimizeResponse.builder()
                .truckId(truck.getId())
                .selectedOrderIds(selectedIds)
                .totalPayoutCents(revenue)
                .totalWeightLbs(weight)
                .totalVolumeCuft(volume)
                .utilizationWeightPercent(weightUtil)
                .utilizationVolumePercent(volumeUtil)
                .build();
    }


    private OptimizeResponse emptyResponse(Truck truck) {
        return OptimizeResponse.builder()
                .truckId(truck != null ? truck.getId() : null)
                .selectedOrderIds(List.of())
                .totalPayoutCents(0)
                .totalWeightLbs(0)
                .totalVolumeCuft(0)
                .utilizationWeightPercent(0)
                .utilizationVolumePercent(0)
                .build();
    }
}
