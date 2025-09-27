package com.sst.lld.models.vehicle;

import com.sst.lld.models.enums.VehicleType;

public class Car extends Vehicle {
    public Car(String licensePlate) {
        super(licensePlate, VehicleType.CAR);
    }
}
