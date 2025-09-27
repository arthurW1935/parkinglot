package com.sst.lld.strategy.pricing;

import com.sst.lld.models.ParkingSlot;
import com.sst.lld.models.Ticket;
import com.sst.lld.models.enums.SlotType;
import com.sst.lld.models.vehicle.ElectricVehicle;
import com.sst.lld.models.vehicle.Vehicle;

import java.util.HashMap;
import java.util.Map;

public class FlatPricingStrategy implements PricingStrategy {
    private final Map<SlotType, Double> flatRates;
    private final double chargingRate;

    public FlatPricingStrategy() {
        flatRates = new HashMap<>();
        flatRates.put(SlotType.BIKE, 50.0);
        flatRates.put(SlotType.CAR, 100.0);
        flatRates.put(SlotType.TRUCK, 200.0);
        chargingRate = 25.0;
    }

    @Override
    public double calculatePrice(Ticket ticket, ParkingSlot slot, Vehicle vehicle) {
        double basePrice = flatRates.get(slot.getType());

        double chargingCost = 0;
        if (vehicle instanceof ElectricVehicle) {
            boolean usingCharging = ((ElectricVehicle) vehicle).isUsingCharging();

            if (usingCharging) {
                chargingCost = chargingRate;
            }
        }

        return basePrice + chargingCost;
    }
}
