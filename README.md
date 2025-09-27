# 🚗 Parking Lot Management System

A modular, object-oriented Java implementation of a Parking Lot Management System.
This project demonstrates **SOLID principles**, **design patterns** (Strategy, Composition), and a clean, extensible architecture suitable for production use.

---

## 📂 Directory Structure

```
Directory structure:
└── arthurw1935-parkinglot/
    ├── pom.xml
    └── src/
        └── main/
            └── java/
                └── com/
                    └── sst/
                        └── lld/
                            ├── Main.java
                            ├── models/
                            │   ├── ParkingLot.java
                            │   ├── ParkingSlot.java
                            │   ├── Ticket.java
                            │   ├── enums/
                            │   │   ├── SlotType.java
                            │   │   └── VehicleType.java
                            │   └── vehicle/
                            │       ├── Bike.java
                            │       ├── Car.java
                            │       ├── ElectricBike.java
                            │       ├── ElectricCar.java
                            │       ├── ElectricVehicle.java
                            │       ├── Truck.java
                            │       └── Vehicle.java
                            ├── payment/
                            │   ├── CardPayment.java
                            │   ├── CashPayment.java
                            │   ├── DigitalPayment.java
                            │   └── PaymentMethod.java
                            ├── service/
                            │   ├── ParkingService.java
                            │   └── PricingService.java
                            └── strategy/
                                ├── allocation/
                                │   ├── NearestSlotStrategy.java
                                │   ├── RandomSlotStrategy.java
                                │   └── SlotAllocationStrategy.java
                                └── pricing/
                                    ├── FlatPricingStrategy.java
                                    ├── HourlyPricingStrategy.java
                                    └── PricingStrategy.java

```

---

## ⚙️ Installation & Setup

### 1️⃣ Clone the Repository

```bash
git clone https://github.com/yourusername/parking-lot.git
cd parking-lot
```

### 2️⃣ Build with Maven

```bash
mvn clean install
```

### 3️⃣ Run the Application

```bash
mvn exec:java -Dexec.mainClass="com.example.parkinglot.Main"
```

---

## 🧩 Class Diagram

```mermaid
classDiagram
    class ParkingLot {
        -List~ParkingSlot~ slots
        -PricingStrategy pricingStrategy
        -SlotAllocationStrategy allocationStrategy
        +getSlots() List~ParkingSlot~
        +setPricingStrategy()
        +setAllocationStrategy()
    }

    class ParkingSlot {
        -slotId : int
        -floor : int
        -occupied : boolean
        -slotType : SlotType
        -chargingEnabled : boolean
        +canFit(vehicle: Vehicle) boolean
        +parkVehicle(vehicle: Vehicle)
        +removeVehicle()
    }

    class Vehicle {
        -licensePlate : String
        -type : String
        +getLicensePlate()
        +getType()
    }

    class Ticket {
        -ticketId : long
        -vehicle : Vehicle
        -slot : ParkingSlot
        -entryTime : LocalDateTime
        +getDuration()
    }

    class ParkingService {
        -Map~String, Ticket~ activeTickets
        +parkVehicle(vehicle: Vehicle)
        +unparkVehicle(ticketId: String)
        +getActiveTickets()
    }

    class PricingService {
        +calculateFare(ticket: Ticket, strategy: PricingStrategy)
    }

    class PricingStrategy {
        <<interface>>
        +calculatePrice(ticket: Ticket) double
    }

    class FlatPricingStrategy
    class HourlyPricingStrategy

    class SlotAllocationStrategy {
        <<interface>>
        +findSlot(vehicle: Vehicle, slots: List~ParkingSlot~) ParkingSlot
    }

    class NearestFirstAllocationStrategy
    class RandomAllocationStrategy

    class PaymentMethod {
        <<interface>>
        +pay(amount: double)
    }

    class CreditCardPayment
    class UpiPayment
    class PaymentService {
        +processPayment(amount: double, method: PaymentMethod)
    }

    ParkingService --> ParkingLot
    ParkingService --> Ticket
    ParkingService --> PricingService
    ParkingLot --> ParkingSlot
    ParkingLot --> PricingStrategy
    ParkingLot --> SlotAllocationStrategy
    Ticket --> Vehicle
    Ticket --> ParkingSlot
    PricingService --> PricingStrategy
    FlatPricingStrategy ..|> PricingStrategy
    HourlyPricingStrategy ..|> PricingStrategy
    NearestFirstAllocationStrategy ..|> SlotAllocationStrategy
    RandomAllocationStrategy ..|> SlotAllocationStrategy
    CreditCardPayment ..|> PaymentMethod
    UpiPayment ..|> PaymentMethod
    PaymentService --> PaymentMethod
```

---

## 🏗 Class Overview

### **1. ParkingLot**

Represents the entire parking facility. Holds slots, pricing strategy, and allocation strategy. Allows runtime switching of pricing and allocation logic (open for extension).

### **2. ParkingSlot**

Represents a single parking slot. Knows its type, occupancy status, and whether EV charging is enabled.

### **3. Vehicle**

Encapsulates vehicle details like license plate and type (car, bike, truck).

### **4. Ticket**

Issued upon entry. Stores vehicle, slot, and entry time. Used for calculating fare.

### **5. ParkingService**

Core service managing parking and unparking. Maintains a map of active tickets, ensuring each vehicle is tracked until exit.

### **6. PricingService**

Delegates price calculation to the configured `PricingStrategy`. Decouples business logic from pricing algorithms.

### **7. PricingStrategy**

Defines how parking fare is calculated. Implemented by:

* **FlatPricingStrategy** – fixed cost regardless of duration
* **HourlyPricingStrategy** – cost based on parking duration

### **8. SlotAllocationStrategy**

Determines how parking slots are selected for incoming vehicles.
Implemented by:

* **NearestFirstAllocationStrategy** – Picks the closest available slot first (best for reducing walking distance).
* **RandomAllocationStrategy** – Assigns a random available slot (can help distribute vehicles evenly across the lot).

### **9. PaymentMethod**

Defines payment methods. Implemented by:

* **CardPayment**
* **CashPayment**
* **DigitalPayment**
---

## 🚀 Future Improvements

* **Tax Support** – Add configurable tax rates (GST, VAT) to final fare calculation.
* **Dynamic Pricing** – Surge pricing during peak hours or discounted night parking.
* **Better Slot Allocation** – Extend allocation strategy to support:

    * Prioritizing VIP and disabled parking
    * Allowing reservation of slots in advance
    * Load balancing across multiple floors dynamically
* **EV Flexibility** – Allow EVs to park in regular slots if charging is not required, and vice versa with configurable penalties.
* **Multi-Floor Optimization** – Implement intelligent floor selection (fill lower floors first, or based on exit gate proximity).
* **Persistence Layer** – Use a database (PostgreSQL/MySQL) to store tickets, slots, and transaction history.
* **Web UI / REST API** – Expose functionality as a RESTful service or with a React dashboard.
* **Notifications** – Integrate SMS/Email notifications when parking time is about to expire.
* **Admin & Analytics** – Generate reports (occupancy rates, revenue stats, popular time slots).
