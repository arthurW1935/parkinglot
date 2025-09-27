package com.sst.lld.strategy.allocation;

import com.sst.lld.models.ParkingSlot;
import com.sst.lld.models.vehicle.Vehicle;

import java.util.List;

public interface SlotAllocationStrategy {
    ParkingSlot findSlot(List<ParkingSlot> availableSlots, Vehicle vehicle);
}