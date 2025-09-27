package com.sst.lld.strategy.pricing;

import com.sst.lld.models.ParkingSlot;
import com.sst.lld.models.Ticket;
import com.sst.lld.models.vehicle.Vehicle;

public interface PricingStrategy {
    double calculatePrice(Ticket ticket, ParkingSlot slot, Vehicle vehicle);
}