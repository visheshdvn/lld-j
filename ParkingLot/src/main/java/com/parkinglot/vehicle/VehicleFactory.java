package com.parkinglot.vehicle;

import com.parkinglot.enums.VehicleType;
import com.parkinglot.fare.FareCalculationStrategy;
import com.parkinglot.vehicle.impl.Bike;
import com.parkinglot.vehicle.impl.Car;
import com.parkinglot.vehicle.impl.OtherVehicle;

public class VehicleFactory
{
	public static Vehicle createVehicle(
			VehicleType vehicleType,
			String licensePlate,
			FareCalculationStrategy fareCalculationStrategy)
	{
		switch (vehicleType) {
			case CAR -> {
				return new Car(licensePlate, VehicleType.CAR, fareCalculationStrategy);
			}
			case BIKE -> {
				return new Bike(licensePlate, VehicleType.BIKE, fareCalculationStrategy);
			}
			default -> {
				return new OtherVehicle(licensePlate, VehicleType.OTHER, fareCalculationStrategy);
			}
		}
	}
}
