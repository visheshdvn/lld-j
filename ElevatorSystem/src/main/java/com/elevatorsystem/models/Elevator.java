package com.elevatorsystem.models;

import com.elevatorsystem.commands.impl.ElevatorRequest;
import com.elevatorsystem.enums.Direction;
import com.elevatorsystem.enums.ElevatorState;
import com.elevatorsystem.observers.ElevatorObserver;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

@Getter
@Setter
public class Elevator
{
	private int id;
	private int currentFloor;
	private Direction direction;
	private ElevatorState state;

	List<ElevatorObserver> observers;
	private Queue<ElevatorRequest> elevatorRequests;

	public Elevator(int id, int currentFloor)
	{
		this.id = id;
		this.currentFloor = currentFloor;
		this.direction = Direction.IDLE;
		this.state = ElevatorState.IDLE;

		this.observers = new ArrayList<>();
		this.elevatorRequests = new LinkedList<>();
	}

	// Add an observer to monitor elevator events
	public void addObserver(ElevatorObserver observer) {
		observers.add(observer);
	}

	// Remove an observer
	public void removeObserver(ElevatorObserver observer) {
		observers.remove(observer);
	}

	//	notify all observers of floor change
	private void notifyStateChange(ElevatorState state) {
		observers.forEach(obs -> obs.onElevatorStateChange(this, state));
	}

	private void notifyFloorChange(int floor) {
		observers.forEach(obs -> obs.onElevatorFloorChange(this, floor));
	}

	public void setState(ElevatorState newState) {
		this.state = newState;
		notifyStateChange(newState);
	}

	// Add new floor request to the queue
	public void addRequest(ElevatorRequest elevatorRequest) {
		if(!elevatorRequests.contains(elevatorRequest)) {
			elevatorRequests.add(elevatorRequest);
		}

		int requestedFloor = elevatorRequest.getFloor();

		// If elevator is idle, determine direction and start moving
		if(state == ElevatorState.IDLE && !elevatorRequests.isEmpty()) {
			if(requestedFloor > currentFloor) {
				direction = Direction.UP;
			} else if(requestedFloor < currentFloor) {
				direction = Direction.DOWN;
			}
			setState(ElevatorState.MOVING);
		}
	}

	// Move the elevator to the next stop as decided by the scheduling strategy
	public void moveToNextStop(int nextStop)
	{
		// Only move if the elevator is currently in the MOVING state
		if (state != ElevatorState.MOVING) {
			return;
		}
		while (currentFloor != nextStop) {
			// Update floor based on direction
			if (direction == Direction.UP) {
				currentFloor++;
			}
			else {
				currentFloor--;
			}
			// Notify observers about the floor change
			notifyFloorChange(currentFloor);
			// Complete arrival once the target floor is reached
			if (currentFloor == nextStop) {
				completeArrival();
				return;
			}
		}
	}

	// Handle the elevator's arrival at a destination floor
	private void completeArrival()
	{
		// Stop the elevator and notify observers
		setState(ElevatorState.STOPPED);

		// Remove the current floor from the requests queue
		elevatorRequests.removeIf(request -> request.getFloor() == currentFloor);

		// If no more requests, set state to IDLE
		if (elevatorRequests.isEmpty()) {
			direction = Direction.IDLE;
			setState(ElevatorState.IDLE);
		}
		else {
			// Otherwise, continue moving after a brief stop
			setState(ElevatorState.MOVING);
		}
	}

	// Get a list of all destination floors for display purposes
	public List<ElevatorRequest> getDestinationFloors() {
		return new ArrayList<>(elevatorRequests);
	}
}
