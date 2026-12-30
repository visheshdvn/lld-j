package com.elevatorsystem.schedulers.impl;

import com.elevatorsystem.commands.impl.ElevatorRequest;
import com.elevatorsystem.enums.Direction;
import com.elevatorsystem.models.Elevator;
import com.elevatorsystem.schedulers.SchedulingStrategy;

import java.util.Queue;

public class FCFSScheduler implements SchedulingStrategy
{
	@Override
	public int getNextStop(Elevator elevator)
	{
		// Get the elevator's current direction and floor
		Direction elevatorDirection = elevator.getDirection();
		int currentFloor = elevator.getCurrentFloor();

		Queue<ElevatorRequest> requestsQueue = elevator.getElevatorRequests();

		// if requests queue is empty, stay on the current floor
		if(requestsQueue.isEmpty()) {
			return currentFloor;
		}

		// Fetch the next requested floor
		int nextRequestedFloor = requestsQueue.poll().getFloor();

		// If the next floor is the current floor, return it
		if (nextRequestedFloor == currentFloor) {
			return currentFloor;
		}

		// Set elevator's direction based on its current state and next floor
		if (elevatorDirection == Direction.IDLE) {
			elevator.setDirection(nextRequestedFloor > currentFloor ? Direction.UP : Direction.DOWN);
		}
		else if (elevatorDirection == Direction.UP && nextRequestedFloor < currentFloor) {
			elevator.setDirection(Direction.DOWN);
		}
		else if (nextRequestedFloor > currentFloor) {
			elevator.setDirection(Direction.UP);
		}

		return nextRequestedFloor;
	}
}