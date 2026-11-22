package com.parkinglot.vehicle.impl;

import com.parkinglot.enums.VehicleType;
import com.parkinglot.fare.FareCalculationStrategy;
import com.parkinglot.vehicle.Vehicle;

public class OtherVehicle extends Vehicle
{
	public OtherVehicle(String licensePlate, VehicleType vehicleType, FareCalculationStrategy feeStrategy) {
		super(licensePlate, vehicleType, feeStrategy);
	}
}
