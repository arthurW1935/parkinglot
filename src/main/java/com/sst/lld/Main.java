package com.sst.lld;

import com.sst.lld.models.enums.SlotType;
import com.sst.lld.models.ParkingLot;
import com.sst.lld.models.ParkingSlot;
import com.sst.lld.models.Ticket;
import com.sst.lld.models.vehicle.*;
import com.sst.lld.payment.CardPayment;
import com.sst.lld.payment.CashPayment;
import com.sst.lld.payment.DigitalPayment;
import com.sst.lld.service.ParkingService;
import com.sst.lld.service.PricingService;
import com.sst.lld.strategy.allocation.NearestSlotStrategy;
import com.sst.lld.strategy.allocation.RandomSlotStrategy;
import com.sst.lld.strategy.pricing.FlatPricingStrategy;
import com.sst.lld.strategy.pricing.HourlyPricingStrategy;

import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        ParkingLot parkingLot = new ParkingLot("Gaadi ka Adda");
        PricingService pricingService = new PricingService();

        HourlyPricingStrategy defaultPricingStrategy = new HourlyPricingStrategy();
        NearestSlotStrategy defaultAllocationStrategy = new NearestSlotStrategy();

        parkingLot.setPricingStrategy(defaultPricingStrategy);
        parkingLot.setAllocationStrategy(defaultAllocationStrategy);

        ParkingService parkingService = new ParkingService(parkingLot, pricingService);

        setupParkingLot(parkingLot);

        try {
            parkingService.displayAvailability();

            demoBasicParking(parkingService);
            demoElectricVehicles(parkingService);
            demoStrategyChanges(parkingService);
            demoFullParkingLot(parkingService);

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void setupParkingLot(ParkingLot parkingLot) {
        parkingLot.addSlot(new ParkingSlot("F1-M001", SlotType.BIKE, 1, false));
        parkingLot.addSlot(new ParkingSlot("F1-M002", SlotType.BIKE, 1, true));
        parkingLot.addSlot(new ParkingSlot("F1-C001", SlotType.CAR, 1, false));
        parkingLot.addSlot(new ParkingSlot("F1-C002", SlotType.CAR, 1, true));
        parkingLot.addSlot(new ParkingSlot("F1-C003", SlotType.CAR, 1, true));
        parkingLot.addSlot(new ParkingSlot("F1-T001", SlotType.TRUCK, 1, false));

        parkingLot.addSlot(new ParkingSlot("F2-M001", SlotType.BIKE, 2, false));
        parkingLot.addSlot(new ParkingSlot("F2-M002", SlotType.BIKE, 2, true));
        parkingLot.addSlot(new ParkingSlot("F2-C001", SlotType.CAR, 2, false));
        parkingLot.addSlot(new ParkingSlot("F2-C002", SlotType.CAR, 2, true));
        parkingLot.addSlot(new ParkingSlot("F2-T001", SlotType.TRUCK, 2, false));

        parkingLot.addSlot(new ParkingSlot("F3-E001", SlotType.CAR, 3, true));
        parkingLot.addSlot(new ParkingSlot("F3-E002", SlotType.CAR, 3, true));
        parkingLot.addSlot(new ParkingSlot("F3-EM01", SlotType.BIKE, 3, true));
    }

    // All demo methods now take ParkingService
    private static void demoBasicParking(ParkingService parkingService) {
        System.out.println("\n === Basic Parking Operations ===");

        Vehicle car1 = new Car("ABC123");
        Vehicle motorcycle1 = new Bike("XYZ789");
        Vehicle truck1 = new Truck("TRUCK01");

        Ticket ticket1 = parkingService.parkVehicle(car1);
        Ticket ticket2 = parkingService.parkVehicle(motorcycle1);
        Ticket ticket3 = parkingService.parkVehicle(truck1);

        parkingService.displayAvailability();

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\n === Processing Exits ===");
        parkingService.exitVehicle(ticket1.getTicketId(), new CardPayment());
        parkingService.exitVehicle(ticket2.getTicketId(), new CashPayment());
        parkingService.exitVehicle(ticket3.getTicketId(), new DigitalPayment("PayPal"));

        parkingService.displayAvailability();
    }

    private static void demoElectricVehicles(ParkingService parkingService) {
        System.out.println("\n=== Electric Vehicle Parking ===");

        Vehicle electricCar1 = new ElectricCar("EV001");
        Vehicle electricCar2 = new ElectricBike("EV002");

        Ticket evTicket1 = parkingService.parkVehicle(electricCar1);
        Ticket evTicket2 = parkingService.parkVehicle(electricCar2);

        parkingService.displayAvailability();

        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\n=== Electric Vehicle Exits (with charging costs) ===");
        parkingService.exitVehicle(evTicket1.getTicketId(), new CardPayment("**** **** **** 5678"));
        parkingService.exitVehicle(evTicket2.getTicketId(), new DigitalPayment("Tesla Wallet"));
    }

    private static void demoStrategyChanges(ParkingService parkingService) {
        System.out.println("\n=== Strategy Pattern - Changing Strategies ===");

        System.out.println("Switching to Random Slot Allocation Strategy");
        parkingService.setAllocationStrategy(new RandomSlotStrategy());

        // Strategy is instantiated here, using its internal hardcoded rates.
        System.out.println("Switching to Flat Pricing Strategy");
        parkingService.setPricingStrategy(new FlatPricingStrategy());

        Vehicle car2 = new Car("NEW001");
        Vehicle motorcycle2 = new Bike("NEW002");

        Ticket newTicket1 = parkingService.parkVehicle(car2);
        Ticket newTicket2 = parkingService.parkVehicle(motorcycle2);

        parkingService.displayAvailability();

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\n=== Exits with Flat Pricing ===");
        parkingService.exitVehicle(newTicket1.getTicketId(), new CardPayment());
        parkingService.exitVehicle(newTicket2.getTicketId(), new DigitalPayment("Apple Pay"));
    }

    private static void demoFullParkingLot(ParkingService parkingService) {
        System.out.println("\n=== Full Parking Lot Scenario ===");

        List<Vehicle> moreVehicles = Arrays.asList(
                new Car("FULL001"), new Car("FULL002"), new Car("FULL003"),
                new Car("FULL004"), new Car("FULL005"), new Car("FULL006"),
                new Bike("FBIKE01"), new Bike("FBIKE02"), new ElectricBike("FBIKE03"),
                new Truck("FTRUCK1"), new Truck("FTRUCK2"),
                new ElectricCar("FEV001"), new ElectricCar("FEV002")
        );

        for (Vehicle vehicle : moreVehicles) {
            try {
                parkingService.parkVehicle(vehicle);
                System.out.println("Successfully parked: " + vehicle.getLicensePlate());
            } catch (RuntimeException e) {
                System.out.println("Failed to park " + vehicle.getLicensePlate() + ": " + e.getMessage());
            }
        }

        System.out.println("\n=== Final Parking Lot Status ===");
        parkingService.displayAvailability();

        System.out.println("\n=== Active Tickets ===");
        parkingService.getActiveTickets().forEach((ticketId, ticket) -> {
            System.out.println("• " + ticketId + " -> " + ticket.getVehicleLicense() +
                    " (Slot: " + ticket.getSlotId() + ")");
        });
    }
}