package com.sst.lld.models;

import com.sst.lld.models.enums.SlotType;
import com.sst.lld.strategy.allocation.NearestSlotStrategy;
import com.sst.lld.strategy.allocation.SlotAllocationStrategy;
import com.sst.lld.strategy.pricing.HourlyPricingStrategy;
import com.sst.lld.strategy.pricing.PricingStrategy;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ParkingLot {
    private final String name;
    private final List<ParkingSlot> slots;
    private final Map<String, Ticket> activeTickets;
    private SlotAllocationStrategy allocationStrategy;
    private PricingStrategy pricingStrategy;

    public ParkingLot(String name) {
        this.name = name;
        this.slots = new ArrayList<>();
        this.activeTickets = new HashMap<>();
        this.allocationStrategy = new NearestSlotStrategy();
        this.pricingStrategy = new HourlyPricingStrategy();
    }

    public void addSlot(ParkingSlot slot) {
        slots.add(slot);
    }

    // Public getters and setters for strategies and state
    public void setAllocationStrategy(SlotAllocationStrategy strategy) {
        this.allocationStrategy = strategy;
    }

    public void setPricingStrategy(PricingStrategy strategy) {
        this.pricingStrategy = strategy;
    }

    public SlotAllocationStrategy getAllocationStrategy() {
        return allocationStrategy;
    }

    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }

    public List<ParkingSlot> getSlots() {
        return new ArrayList<>(slots); // Return a copy for immutability
    }

    public Map<String, Ticket> getActiveTickets() {
        return activeTickets;
    }

    public ParkingSlot findSlotById(String slotId) {
        return slots.stream()
                .filter(slot -> slot.getSlotId().equals(slotId))
                .findFirst()
                .orElse(null);
    }

    public void displayAvailability() {
        Map<SlotType, Long> availability = new HashMap<>();
        Map<SlotType, Long> occupied = new HashMap<>();

        for (SlotType type : SlotType.values()) {
            long availableCount = slots.stream()
                    .filter(slot -> slot.getType() == type && !slot.isOccupied())
                    .count();
            long occupiedCount = slots.stream()
                    .filter(slot -> slot.getType() == type && slot.isOccupied())
                    .count();

            availability.put(type, availableCount);
            occupied.put(type, occupiedCount);
        }

        System.out.println("\n === " + name + " Availability ===");
        for (SlotType type : SlotType.values()) {
            long avail = availability.get(type);
            long occ = occupied.get(type);
            long total = avail + occ;
            System.out.printf("%-12s: %d/%d available (%.1f%% occupancy)\n",
                    type, avail, total, total > 0 ? (occ * 100.0 / total) : 0);
        }

        long chargingAvailable = slots.stream()
                .filter(slot -> slot.hasChargingStation() && !slot.isOccupied())
                .count();
        long chargingTotal = slots.stream()
                .filter(ParkingSlot::hasChargingStation)
                .count();

        System.out.printf("Charging    : %d/%d available\n", chargingAvailable, chargingTotal);
        System.out.println("Active Tickets: " + activeTickets.size());
    }
}