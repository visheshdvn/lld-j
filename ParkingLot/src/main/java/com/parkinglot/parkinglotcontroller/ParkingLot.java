package com.parkinglot.parkinglotcontroller;

import com.parkinglot.enums.VehicleType;
import com.parkinglot.parkingSpot.ParkingSpot;
import com.parkinglot.vehicle.Vehicle;

import java.util.List;
import java.util.Optional;

public class ParkingLot
{
	private final List<ParkingSpot> parkingSpots;

	public ParkingLot(List<ParkingSpot> parkingSpots)
	{
		this.parkingSpots = parkingSpots;
	}

	public ParkingSpot findAvailableSpot(VehicleType vehicleType)
	{
		Optional<ParkingSpot> spot = parkingSpots.stream()
												 .filter(s -> !s.isOccupied() && s.getSpotType() == vehicleType)
												 .findFirst();

		return spot.orElse(null);
	}

	public ParkingSpot parkVehicle(Vehicle vehicle) {
		ParkingSpot spot = findAvailableSpot(vehicle.getVehicleType());
		if (spot == null) {
			IO.println("NO available spot to park");
			return null;
		}

		spot.parkVehicle(vehicle);
		IO.println("Vehicle parked successfully at spot" + spot.getSpotNumber());
		return spot;
	}

	public void vacateSpot(ParkingSpot spot, Vehicle vehicle) {
		if(spot != null && spot.isOccupied() && spot.getVehicle().equals(vehicle)) {
			spot.vacate();
			IO.println("Vehicle " + vehicle.getLicensePlate() + " vacated successfully from spot " + spot.getSpotNumber());
		}

		IO.println("Invalid operation! Either the spot is already vacant or the vehicle does not match.");
	}

	// Method to find a spot by its number
	public ParkingSpot getSpotByNumber(int spotNumber) {
		Optional<ParkingSpot> spot = parkingSpots.stream()
				.filter(s -> s.getSpotNumber() == spotNumber)
				.findFirst();

		return spot.orElse(null);
	}

	// Getter for parking spots
	public List<ParkingSpot> getParkingSpots() {
		return parkingSpots;
	}
}
