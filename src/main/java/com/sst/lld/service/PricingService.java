package com.sst.lld.service;

import com.sst.lld.models.ParkingSlot;
import com.sst.lld.models.Ticket;
import com.sst.lld.models.vehicle.Vehicle;
import com.sst.lld.strategy.pricing.PricingStrategy;

public class PricingService {
    public double calculatePrice(Ticket ticket, ParkingSlot slot, Vehicle vehicle, PricingStrategy pricingStrategy) {

        if (pricingStrategy == null) {
            throw new IllegalStateException("Pricing strategy is not configured for the parking lot.");
        }

        return pricingStrategy.calculatePrice(ticket, slot, vehicle);
    }
}