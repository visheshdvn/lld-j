package com.parkinglot.parkingSpot.impl;

import com.parkinglot.enums.VehicleType;
import com.parkinglot.parkingSpot.ParkingSpot;
import com.parkinglot.vehicle.Vehicle;

public class CarParkingSpot extends ParkingSpot
{
	public CarParkingSpot(int spotNumber, VehicleType spotType) {
		super(spotNumber, spotType);
	}

	@Override
	public boolean canParkVehicle(Vehicle vehicle)
	{
		return vehicle.getVehicleType() == VehicleType.CAR;
	}
}
