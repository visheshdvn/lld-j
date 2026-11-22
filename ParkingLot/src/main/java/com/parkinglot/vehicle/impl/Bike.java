package com.parkinglot.vehicle.impl;

import com.parkinglot.enums.VehicleType;
import com.parkinglot.fare.FareCalculationStrategy;
import com.parkinglot.vehicle.Vehicle;

public class Bike extends Vehicle
{
	public Bike(String licensePlate, VehicleType vehicleType, FareCalculationStrategy fareCalculationStrategy) {
		super(licensePlate, vehicleType, fareCalculationStrategy);
	}
}
