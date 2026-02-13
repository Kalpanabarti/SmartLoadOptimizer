package com.smartload.validation;

import com.smartload.exception.BadRequestException;
import com.smartload.exception.PayloadTooLargeException;
import com.smartload.model.Order;
import com.smartload.model.OptimizeRequest;
import org.springframework.stereotype.Component;

@Component
public class RequestValidator {

    public void validate(OptimizeRequest request) {

        if (request == null) {
            throw new BadRequestException("Request cannot be null");
        }

        if (request.getTruck() == null) {
            throw new BadRequestException("Truck cannot be null");
        }

        if (request.getOrders() == null || request.getOrders().isEmpty()) {
            throw new BadRequestException("Orders list cannot be empty");
        }

        if (request.getOrders().size() > 22) {
            throw new PayloadTooLargeException("Maximum 22 orders allowed");
        }

        for (Order o : request.getOrders()) {

            if (o.getPickupDate() == null || o.getDeliveryDate() == null) {
                throw new BadRequestException(
                        "Pickup and delivery dates are required for order: " + o.getId());
            }

            if (o.getPickupDate().isAfter(o.getDeliveryDate())) {
                throw new BadRequestException(
                        "Pickup date cannot be after delivery date for order: " + o.getId());
            }
        }
    }
}
