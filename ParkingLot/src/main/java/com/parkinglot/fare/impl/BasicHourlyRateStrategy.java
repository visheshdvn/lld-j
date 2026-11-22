package com.parkinglot.fare.impl;

import com.parkinglot.enums.VehicleType;
import com.parkinglot.fare.FareCalculationStrategy;
import com.parkinglot.enums.DurationType;

public class BasicHourlyRateStrategy implements FareCalculationStrategy
{
	@Override
	public double calculateFare(VehicleType vehicleType, int duration, DurationType durationType)
	{
		switch (vehicleType) {
			case VehicleType.CAR:
				return durationType == DurationType.HOURS
						? duration * 10.0   // $10 per hour for cars
						: duration * 10.0 * 24;  // Daily rate

			case VehicleType.BIKE:
				return durationType == DurationType.HOURS
						? duration * 5.0    // $5 per hour for bikes
						: duration * 5.0 * 24;  // Daily rate

			case VehicleType.AUTO:
				return durationType == DurationType.HOURS
						? duration * 8.0    // $8 per hour for autos
						: duration * 8.0 * 24;  // Daily rate

			default:
				return durationType == DurationType.HOURS
						? duration * 15.0   // $15 per hour for other vehicles
						: duration * 15.0 * 24;  // Daily rate
		}
	}
}
