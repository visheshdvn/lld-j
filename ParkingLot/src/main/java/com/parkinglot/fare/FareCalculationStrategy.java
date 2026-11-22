package com.parkinglot.fare;

import com.parkinglot.enums.DurationType;
import com.parkinglot.enums.VehicleType;

public interface FareCalculationStrategy
{
	/**
	 * - Calculate parking fee based on vehicle type and duration
	 * -
	 * - @param vehicleType Type of vehicle being parked
	 * - @param duration Duration of parking (in hours or days)
	 * - @param durationType Type of duration (HOURS or DAYS)
	 * - @return Calculated parking fee
	 */
	double calculateFare(VehicleType vehicleType, int duration, DurationType durationType);
}
