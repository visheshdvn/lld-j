package com.parkinglot.vehicle.impl;

import com.parkinglot.enums.VehicleType;
import com.parkinglot.fare.FareCalculationStrategy;
import com.parkinglot.vehicle.Vehicle;

public class Car extends Vehicle
{
	public Car(String licensePlate, VehicleType vehicleType, FareCalculationStrategy fareCalculationStrategy)
	{
		super(licensePlate, vehicleType, fareCalculationStrategy);
	}
}
