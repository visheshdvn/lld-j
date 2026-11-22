package com.parkinglot.parkingSpot;

import com.parkinglot.enums.VehicleType;
import com.parkinglot.vehicle.Vehicle;

public abstract class ParkingSpot
{
	private int spotNumber;
	private boolean isOccupied;
	private Vehicle vehicle;
	private VehicleType spotType;

	public ParkingSpot(int spotNumber, VehicleType spotType) {
		this.spotNumber = spotNumber;
		this.isOccupied = false;
		this.spotType = spotType;
	}

	public boolean isOccupied()
	{
		return this.isOccupied;
	}

	// Abstract method to check if a vehicle can park in this spot
	public abstract boolean canParkVehicle(Vehicle vehicle);

	// Method to park a vehicle in the spot
	public void parkVehicle(Vehicle vehicle)
	{
		if(isOccupied) {
			throw new IllegalStateException("Parking Spot is already occupied");
		}

		if(!canParkVehicle(vehicle)) {
			throw new IllegalArgumentException(
					"This spot is not suitable for" + vehicle.getVehicleType());
		}

		this.vehicle = vehicle;
		this.isOccupied = true;
	}

	public void vacate() {
		if(!isOccupied) {
			throw new IllegalStateException("Parking Spot is already empty.");
		}

		this.vehicle = null;
		this.isOccupied = false;
	}

	// Getter for spot number
	public int getSpotNumber() {
		return spotNumber;
	}
	// Getter for the vehicle parked in the spot
	public Vehicle getVehicle() {
		return vehicle;
	}
	// Getter for spot type
	public VehicleType getSpotType() {
		return spotType;
	}

}
