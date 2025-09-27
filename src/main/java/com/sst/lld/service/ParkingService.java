package com.sst.lld.service;

import com.sst.lld.models.ParkingLot;
import com.sst.lld.models.ParkingSlot;
import com.sst.lld.models.Ticket;
import com.sst.lld.models.vehicle.Vehicle;
import com.sst.lld.payment.PaymentMethod;
import com.sst.lld.strategy.allocation.SlotAllocationStrategy;
import com.sst.lld.strategy.pricing.PricingStrategy;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Handles the core business logic (orchestration) for parking operations.
 * Separates core logic from the ParkingLot model (Entity).
 */
public class ParkingService {
    private final ParkingLot parkingLot;
    private final PricingService pricingService;

    public ParkingService(ParkingLot parkingLot, PricingService pricingService) {
        this.parkingLot = parkingLot;
        this.pricingService = pricingService;
    }

    public void setAllocationStrategy(SlotAllocationStrategy strategy) {
        parkingLot.setAllocationStrategy(strategy);
    }

    public void setPricingStrategy(PricingStrategy strategy) {
        parkingLot.setPricingStrategy(strategy);
    }

    public Ticket parkVehicle(Vehicle vehicle) {
        List<ParkingSlot> availableSlots = parkingLot.getSlots().stream()
                .filter(slot -> !slot.isOccupied())
                .collect(Collectors.toList());

        ParkingSlot allocatedSlot = parkingLot.getAllocationStrategy().findSlot(availableSlots, vehicle);

        if (allocatedSlot == null) {
            throw new RuntimeException("No available slot for vehicle: " + vehicle.getLicensePlate());
        }

        allocatedSlot.parkVehicle(vehicle);
        Ticket ticket = new Ticket(vehicle.getLicensePlate(), allocatedSlot.getSlotId());
        parkingLot.getActiveTickets().put(ticket.getTicketId(), ticket);

        System.out.println("Vehicle " + vehicle.getLicensePlate() + " parked in slot " +
                allocatedSlot.getSlotId() + " on floor " + allocatedSlot.getFloor());
        System.out.println("Ticket ID: " + ticket.getTicketId());

        return ticket;
    }

    public double exitVehicle(String ticketId, PaymentMethod paymentMethod) {
        Ticket ticket = parkingLot.getActiveTickets().get(ticketId);
        if (ticket == null) {
            throw new IllegalArgumentException("Invalid ticket ID: " + ticketId);
        }

        ParkingSlot slot = parkingLot.findSlotById(ticket.getSlotId());
        if (slot == null) {
            throw new IllegalStateException("Slot not found: " + ticket.getSlotId());
        }

        Vehicle vehicle = slot.getParkedVehicle(); // Get vehicle before removing

        ticket.setExitTime(LocalDateTime.now());

        // Delegate pricing calculation to the dedicated PricingService
        double amount = pricingService.calculatePrice(ticket, slot, vehicle, parkingLot.getPricingStrategy());
        ticket.setAmount(amount);

        // Delegate payment processing
        boolean paymentSuccess = paymentMethod.processPayment(amount);

        if (paymentSuccess) {
            slot.removeVehicle(); // Only remove after successful payment
            ticket.setPaid(true);
            parkingLot.getActiveTickets().remove(ticketId);

            System.out.println("Vehicle " + vehicle.getLicensePlate() + " exited successfully");
            System.out.println("Total amount: $" + String.format("%.2f", amount) +
                    " (Payment: " + paymentMethod.getPaymentType() + ")");

            return amount;
        } else {
            // Note: In a real system, we'd log this and potentially keep the gate closed
            throw new RuntimeException("Payment failed for ticket: " + ticketId + ". Vehicle remains parked.");
        }
    }

    // The display logic is a read-only operation and can remain here or move to a separate ReportingService
    public void displayAvailability() {
        parkingLot.displayAvailability();
    }

    public Map<String, Ticket> getActiveTickets() {
        return parkingLot.getActiveTickets();
    }
}
