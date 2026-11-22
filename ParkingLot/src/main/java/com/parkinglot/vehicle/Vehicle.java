package com.parkinglot.vehicle;

import com.parkinglot.enums.DurationType;
import com.parkinglot.enums.VehicleType;
import com.parkinglot.fare.FareCalculationStrategy;

public abstract class Vehicle
{
	private String licensePlate;
	private VehicleType vehicleType;
	private FareCalculationStrategy fareCalculationStrategy;

	public Vehicle(String licensePlate, VehicleType vehicleType, FareCalculationStrategy fareCalculationStrategy)
	{
		this.licensePlate = licensePlate;
		this.vehicleType = vehicleType;
		this.fareCalculationStrategy = fareCalculationStrategy;
	}

	public String getLicensePlate()
	{
		return licensePlate;
	}

	public VehicleType getVehicleType()
	{
		return vehicleType;
	}

	public double calculateFare(int duration, DurationType durationType)
	{
		return fareCalculationStrategy.calculateFare(this.vehicleType, duration, durationType);
	}
}
