package com.smartload.engine;

import com.smartload.model.OptimizeResponse;
import com.smartload.model.Order;
import com.smartload.model.Truck;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OptimizationEngineTest {

    private final OptimizationEngine engine = new OptimizationEngine();

    private Truck createTruck() {
        Truck t = new Truck();
        t.setId("truck-1");
        t.setMaxWeightLbs(44000);
        t.setMaxVolumeCuft(3000);
        return t;
    }

    private Order createOrder(String id,
                              long payout,
                              long weight,
                              long volume,
                              boolean hazmat) {

        Order o = new Order();
        o.setId(id);
        o.setPayoutCents(payout);
        o.setWeightLbs(weight);
        o.setVolumeCuft(volume);
        o.setOrigin("LA");
        o.setDestination("TX");
        o.setPickupDate(LocalDate.now());
        o.setDeliveryDate(LocalDate.now().plusDays(1));
        o.setHazmat(hazmat);
        return o;
    }

    @Test
    void shouldReturnOptimalCombination() {

        Truck truck = createTruck();

        Order o1 = createOrder("1", 250000, 18000, 1200, false);
        Order o2 = createOrder("2", 180000, 12000, 900, false);
        Order o3 = createOrder("3", 320000, 30000, 1800, true);

        OptimizeResponse response =
                engine.solve(truck, List.of(o1, o2, o3));

        assertEquals(430000, response.getTotalPayoutCents());
        assertEquals(30000, response.getTotalWeightLbs());
        assertEquals(2100, response.getTotalVolumeCuft());
    }

    @Test
    void shouldNotMixHazmatAndNonHazmat() {

        Truck truck = createTruck();

        Order haz = createOrder("H", 200000, 10000, 500, true);
        Order non = createOrder("N", 300000, 10000, 500, false);

        OptimizeResponse response =
                engine.solve(truck, List.of(haz, non));

        assertTrue(response.getSelectedOrderIds().size() == 1);
    }

    @Test
    void shouldNotExceedWeight() {

        Truck truck = createTruck();

        Order heavy = createOrder("H", 500000, 50000, 1000, false);

        OptimizeResponse response =
                engine.solve(truck, List.of(heavy));

        assertEquals(0, response.getTotalPayoutCents());
    }

    @Test
    void shouldAllowExactCapacityMatch() {

        Truck truck = createTruck();

        Order o = createOrder("1", 100000, 44000, 3000, false);

        OptimizeResponse response =
                engine.solve(truck, List.of(o));

        assertEquals(100000, response.getTotalPayoutCents());
    }

    @Test
    void shouldHandleEmptyOrders() {

        Truck truck = createTruck();

        OptimizeResponse response =
                engine.solve(truck, List.of());

        assertEquals(0, response.getTotalPayoutCents());
    }

    @Test
    void shouldHandleMax22OrdersUnderTime() {

        Truck truck = createTruck();
        List<Order> orders = new ArrayList<>();

        for (int i = 0; i < 22; i++) {
            orders.add(createOrder(
                    "O" + i,
                    10000 + i,
                    1000,
                    100,
                    false));
        }

        long start = System.currentTimeMillis();

        engine.solve(truck, orders);

        long end = System.currentTimeMillis();

        assertTrue((end - start) < 2000);
    }
}
