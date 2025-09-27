package com.sst.lld.strategy.pricing;

import com.sst.lld.models.ParkingSlot;
import com.sst.lld.models.Ticket;
import com.sst.lld.models.enums.SlotType;
import com.sst.lld.models.vehicle.ElectricVehicle;
import com.sst.lld.models.vehicle.Vehicle;

import java.util.HashMap;
import java.util.Map;

public class HourlyPricingStrategy implements PricingStrategy {
    private final Map<SlotType, Double> hourlyRates;
    private final double chargingRate;

    public HourlyPricingStrategy() {
        hourlyRates = new HashMap<>();
        hourlyRates.put(SlotType.BIKE, 10.0);
        hourlyRates.put(SlotType.CAR, 20.0);
        hourlyRates.put(SlotType.TRUCK, 50.0);
        chargingRate = 5.0;
    }

    @Override
    public double calculatePrice(Ticket ticket, ParkingSlot slot, Vehicle vehicle) {
        long hours = java.time.Duration.between(ticket.getEntryTime(), ticket.getExitTime()).toHours();
        if (hours == 0) hours = 1;

        double basePrice = hourlyRates.get(slot.getType()) * hours;

        double chargingCost = 0;
        if (vehicle instanceof ElectricVehicle) {
            boolean usingCharging = ((ElectricVehicle) vehicle).isUsingCharging();

            if (usingCharging) {
                chargingCost = chargingRate * hours;
            }
        }

        return basePrice + chargingCost;
    }
}