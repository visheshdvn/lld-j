package com.parkinglot.fare.impl;

import com.parkinglot.enums.DurationType;
import com.parkinglot.enums.VehicleType;
import com.parkinglot.fare.FareCalculationStrategy;

public class PremiumRateStrategy implements FareCalculationStrategy
{
	@Override
	public double calculateFare(VehicleType vehicleType, int duration, DurationType durationType) {
		// Premium rates with higher multipliers
		switch (vehicleType) {
			case CAR:
				return durationType == DurationType.HOURS
						? duration * 15.0   // $15 per hour for cars
						: duration * 15.0 * 24;  // Daily rate

			case BIKE:
				return durationType == DurationType.HOURS
						? duration * 8.0    // $8 per hour for bikes
						: duration * 8.0 * 24;  // Daily rate

			case AUTO:
				return durationType == DurationType.HOURS
						? duration * 12.0   // $12 per hour for autos
						: duration * 12.0 * 24;  // Daily rate

			default:
				return durationType == DurationType.HOURS
						? duration * 20.0   // $20 per hour for other vehicles
						: duration * 20.0 * 24;  // Daily rate
		}
	}
}
