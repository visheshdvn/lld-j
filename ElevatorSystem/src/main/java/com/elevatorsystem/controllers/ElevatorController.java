package com.elevatorsystem.controllers;

import com.elevatorsystem.commands.impl.ElevatorRequest;
import com.elevatorsystem.enums.Direction;
import com.elevatorsystem.models.Elevator;
import com.elevatorsystem.models.Floor;
import com.elevatorsystem.schedulers.SchedulingStrategy;
import com.elevatorsystem.schedulers.impl.FCFSScheduler;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@Getter
@Setter
public class ElevatorController
{
	private List<Elevator> elevators;
	private List<Floor> floors;

	private SchedulingStrategy schedulingStrategy;

	private int currentElevatorId;

	public ElevatorController(int numElevators, int numFloors) {
		this.elevators = new ArrayList<>();
		this.floors = new ArrayList<>();
		this.schedulingStrategy = new FCFSScheduler(); // default scheduling strategy

		for (int i = 0; i < numElevators; i++) {
			elevators.add(new Elevator(i, 1));
		}

		for (int i = 0; i < numFloors; i++) {
			floors.add(new Floor(i));
		}
	}

	private Elevator getElevatorById(int id) {
		return (elevators.stream().filter(e -> e.getId() == id).findFirst()).orElse(null);
	}

	public void requestElevator(int elevatorId, int floorNumber, Direction direction) {
		IO.println("External request: Floor " + floorNumber + ", Direction " + direction);

		Elevator elevator = getElevatorById(elevatorId);
		if(elevator != null) {
			elevator.addRequest(new ElevatorRequest(
					elevatorId,
					floorNumber,
					false,
					direction));
			IO.println("Assigned Elevator: " + elevator.getId() + " to floor " + floorNumber);
		} else {
			IO.println("No elevator available for floor " + floorNumber);
		}
	}

	public void requestFloor(int elevatorId, int floorNumber) {
		// find the elevator by its id
		Elevator elevator = getElevatorById(elevatorId);
		IO.println("Internal request: Elevator " + elevator.getId() + " to floor " + floorNumber);

		Direction direction = floorNumber > elevator.getCurrentFloor() ? Direction.UP : Direction.DOWN;

		elevator.addRequest(new ElevatorRequest(elevatorId, floorNumber, true, direction));
	}

	public void step() {
		// Iterate through all elevators
		for (Elevator elevator : elevators) {
			// Only process elevators with pending requests
			if (!elevator.getElevatorRequests().isEmpty()) {
				// Use the scheduling strategy to find the next stop
				int nextStop = schedulingStrategy.getNextStop(elevator);


				// Move the elevator to the next stop if needed
				if (elevator.getCurrentFloor() != nextStop)
					elevator.moveToNextStop(nextStop);
			}
		}
	}
}
