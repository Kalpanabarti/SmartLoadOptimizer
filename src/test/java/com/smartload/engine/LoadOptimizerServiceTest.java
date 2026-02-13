package com.smartload.engine;

import com.smartload.exception.BadRequestException;
import com.smartload.exception.PayloadTooLargeException;
import com.smartload.model.OptimizeRequest;
import com.smartload.model.OptimizeResponse;
import com.smartload.model.Order;
import com.smartload.model.Truck;
import com.smartload.service.LoadOptimizerService;
import com.smartload.validation.RequestValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LoadOptimizerServiceTest {

    private LoadOptimizerService service;

    @BeforeEach
    void setup() {

        OptimizationEngine engine = new OptimizationEngine();
        RequestValidator validator = new RequestValidator();

        service = new LoadOptimizerService(engine, validator);
    }

    // VALID CASE

    @Test
    void shouldOptimizeWithinWeightAndVolumeLimits() {

        Order o1 = createOrder("1", 10000, 1000, 100, false);
        Order o2 = createOrder("2", 20000, 2000, 200, false);

        OptimizeRequest req = new OptimizeRequest();
        req.setTruck(createTruck());
        req.setOrders(List.of(o1, o2));

        OptimizeResponse response = service.optimize(req);

        assertNotNull(response);
        assertEquals(2, response.getSelectedOrderIds().size());
        assertEquals(30000, response.getTotalPayoutCents());

    }

    // WEIGHT LIMIT TEST

    @Test
    void shouldNotExceedWeightLimit() {

        Order heavy = createOrder("1", 10000, 50000, 100, false);

        OptimizeRequest req = new OptimizeRequest();
        req.setTruck(createTruck());
        req.setOrders(List.of(heavy));

        OptimizeResponse response = service.optimize(req);

        assertTrue(response.getSelectedOrderIds().isEmpty());
    }

    // VOLUME LIMIT TEST

    @Test
    void shouldNotExceedVolumeLimit() {

        Order large = createOrder("1", 10000, 1000, 5000, false);

        OptimizeRequest req = new OptimizeRequest();
        req.setTruck(createTruck());
        req.setOrders(List.of(large));

        OptimizeResponse response = service.optimize(req);

        assertTrue(response.getSelectedOrderIds().isEmpty());
    }

    // INVALID DATE TEST

    @Test
    void shouldThrowExceptionForInvalidDate() {

        Order o = createOrder("1", 10000, 1000, 100, false);
        o.setPickupDate(LocalDate.now().plusDays(5));
        o.setDeliveryDate(LocalDate.now());

        OptimizeRequest req = new OptimizeRequest();
        req.setTruck(createTruck());
        req.setOrders(List.of(o));

        assertThrows(BadRequestException.class,
                () -> service.optimize(req));
    }

    // EMPTY ORDERS TEST

    @Test
    void shouldThrowExceptionForEmptyOrders() {

        OptimizeRequest req = new OptimizeRequest();
        req.setTruck(createTruck());
        req.setOrders(new ArrayList<>());

        assertThrows(BadRequestException.class,
                () -> service.optimize(req));
    }

    // NULL TRUCK TEST

    @Test
    void shouldThrowExceptionForNullTruck() {

        OptimizeRequest req = new OptimizeRequest();
        req.setTruck(null);
        req.setOrders(List.of(createOrder("1", 1000, 100, 100, false)));

        assertThrows(BadRequestException.class,
                () -> service.optimize(req));
    }

    // MAX 22 ORDERS TEST

    @Test
    void shouldThrowExceptionWhenMoreThan22Orders() {

        List<Order> orders = new ArrayList<>();

        for (int i = 0; i < 23; i++) {
            orders.add(createOrder(String.valueOf(i),
                    1000, 100, 100, false));
        }

        OptimizeRequest req = new OptimizeRequest();
        req.setTruck(createTruck());
        req.setOrders(orders);

        assertThrows(PayloadTooLargeException.class,
                () -> service.optimize(req));

    }

    // ROUTE FILTER TEST

    @Test
    void shouldFilterDifferentOrigins() {

        Order o1 = createOrder("1", 10000, 1000, 100, false);
        o1.setOrigin("LA");

        Order o2 = createOrder("2", 10000, 1000, 100, false);
        o2.setOrigin("NY");

        OptimizeRequest req = new OptimizeRequest();
        req.setTruck(createTruck());
        req.setOrders(List.of(o1, o2));

        OptimizeResponse response = service.optimize(req);

        assertTrue(response.getSelectedOrderIds().size() <= 1);
    }

    // HAZMAT TEST

    @Test
    void shouldHandleHazmatOrders() {

        Order hazmatOrder = createOrder("1", 20000, 1000, 100, true);

        OptimizeRequest req = new OptimizeRequest();
        req.setTruck(createTruck());
        req.setOrders(List.of(hazmatOrder));

        OptimizeResponse response = service.optimize(req);

        assertEquals(1, response.getSelectedOrderIds().size());

    }
    @Test
    void shouldSelectMostProfitableCombination() {

        Order o1 = createOrder("1", 30000, 30000, 2000, false);
        Order o2 = createOrder("2", 25000, 20000, 1500, false);
        Order o3 = createOrder("3", 10000, 10000, 500, false);

        OptimizeRequest req = new OptimizeRequest();
        req.setTruck(createTruck());
        req.setOrders(List.of(o1, o2, o3));

        OptimizeResponse response = service.optimize(req);

        assertEquals(40000, response.getTotalPayoutCents());

    }


    // HELPER METHODS

    private Order createOrder(String id,
                              long payout,
                              long weight,
                              long volume,
                              boolean hazmat) {

        Order order = new Order();
        order.setId(id);
        order.setPayoutCents(payout);
        order.setWeightLbs(weight);
        order.setVolumeCuft(volume);
        order.setOrigin("LA");
        order.setDestination("NY");
        order.setPickupDate(LocalDate.now());
        order.setDeliveryDate(LocalDate.now().plusDays(1));
        order.setHazmat(hazmat);

        return order;
    }

    private Truck createTruck() {

        Truck truck = new Truck();
        truck.setId("T1");
        truck.setMaxWeightLbs(44000);
        truck.setMaxVolumeCuft(3000);

        return truck;
    }
}
