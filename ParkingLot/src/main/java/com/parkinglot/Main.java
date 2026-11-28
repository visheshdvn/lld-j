package com.parkinglot;

import com.parkinglot.enums.DurationType;
import com.parkinglot.enums.VehicleType;
import com.parkinglot.fare.FareCalculationStrategy;
import com.parkinglot.fare.impl.BasicHourlyRateStrategy;
import com.parkinglot.fare.impl.PremiumRateStrategy;
import com.parkinglot.parkingSpot.ParkingSpot;
import com.parkinglot.parkingSpot.impl.BikeParkingSpot;
import com.parkinglot.parkingSpot.impl.CarParkingSpot;
import com.parkinglot.parkinglotcontroller.ParkingLot;
import com.parkinglot.payment.PaymentStrategy;
import com.parkinglot.payment.impl.CardPayment;
import com.parkinglot.payment.impl.UPIPayment;
import com.parkinglot.vehicle.Vehicle;
import com.parkinglot.vehicle.VehicleFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main
{
	static void main()
	{
		// Initialize parking spots
		List<ParkingSpot> parkingSpots = new ArrayList<>();
		parkingSpots.add(new CarParkingSpot(1, VehicleType.CAR));
		parkingSpots.add(new CarParkingSpot(2, VehicleType.CAR));
		parkingSpots.add(new BikeParkingSpot(3, VehicleType.BIKE));
		parkingSpots.add(new BikeParkingSpot(4, VehicleType.BIKE));

		// Initialize parking lot
		ParkingLot parkingLot = new ParkingLot(parkingSpots);

		// Create fee strategies
		FareCalculationStrategy basicHourlyRateStrategy = new BasicHourlyRateStrategy();
		FareCalculationStrategy premiumRateStrategy = new PremiumRateStrategy();

		// Create vehicles using Factory Pattern with fee strategies
		Vehicle car1 = VehicleFactory.createVehicle(VehicleType.CAR, "CAR123", basicHourlyRateStrategy);
		Vehicle car2 = VehicleFactory.createVehicle(VehicleType.CAR, "CAR345", basicHourlyRateStrategy);

		Vehicle bike1 = VehicleFactory.createVehicle(VehicleType.BIKE, "BIKE456", premiumRateStrategy);
		Vehicle bike2 = VehicleFactory.createVehicle(VehicleType.BIKE, "BIKE123", premiumRateStrategy);

		// Park vehicles
		ParkingSpot carSpot = parkingLot.parkVehicle(car1);
		ParkingSpot bikeSpot = parkingLot.parkVehicle(bike1);

		ParkingSpot carSpot2 = parkingLot.parkVehicle(car2);
		ParkingSpot bikeSpot2 = parkingLot.parkVehicle(bike2);

		Scanner scanner = new Scanner(System.in);
		System.out.println("Select payment method for your vehicle:");
		System.out.println("1. Credit Card");
		System.out.println("2. Cash");
		int paymentMethod = scanner.nextInt();

		// Process payments using Strategy Patterns
		if (carSpot != null) {
			// Calculate fee using the specific strategy for the vehicle
			double carFee = car1.calculateFare(2, DurationType.HOURS);
			PaymentStrategy carPaymentStrategy =
					getPaymentStrategy(paymentMethod);
			carPaymentStrategy.processPayment(carFee);
			parkingLot.vacateSpot(carSpot, car1);
		}
		if (bikeSpot != null) {
			// Calculate fee using the specific strategy for the vehicle
			double bikeFee = bike1.calculateFare(3, DurationType.HOURS);
			PaymentStrategy bikePaymentStrategy =
					getPaymentStrategy(paymentMethod);
			bikePaymentStrategy.processPayment(bikeFee);
			parkingLot.vacateSpot(bikeSpot, bike1);
		}
		scanner.close();
	}

	private static PaymentStrategy getPaymentStrategy(
			int paymentMethod) {
		switch (paymentMethod) {
			case 1:
				return new CardPayment();
			case 2:
				return new UPIPayment();
			default:
				System.out.println("Invalid choice! Default to Credit card payment.");
				return new CardPayment();
		}
	}
}
