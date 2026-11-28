package com.parkinglot.parkingSpot.impl;

import com.parkinglot.enums.VehicleType;
import com.parkinglot.parkingSpot.ParkingSpot;
import com.parkinglot.vehicle.Vehicle;

public class BikeParkingSpot extends ParkingSpot
{
	public BikeParkingSpot(int spotNumber, VehicleType spotType) {
		super(spotNumber, spotType);
	}

	@Override
	public boolean canParkVehicle(Vehicle vehicle)
	{
		return vehicle.getVehicleType() == VehicleType.BIKE;
	}
}
