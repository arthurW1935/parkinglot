package com.sst.lld.models.vehicle;

import com.sst.lld.models.enums.VehicleType;

public class ElectricBike extends Vehicle implements ElectricVehicle{
    private boolean usingCharging;

    public ElectricBike(String licensePlate) {
        super(licensePlate, VehicleType.ELECTRIC_BIKE);
        this.usingCharging = false;
    }

    public boolean isUsingCharging() {
        return usingCharging;
    }

    public void setUsingCharging(boolean usingCharging) {
        this.usingCharging = usingCharging;
    }
}