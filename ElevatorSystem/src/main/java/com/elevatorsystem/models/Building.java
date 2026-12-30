package com.elevatorsystem.models;

import com.elevatorsystem.controllers.ElevatorController;
import com.elevatorsystem.schedulers.impl.FCFSScheduler;
import lombok.Getter;

@Getter
public class Building
{
	private final String name;
	private final int numberOfFloors;

//	controller to manage all elevators in the building
	private final ElevatorController elevatorController;

	public Building(String name, int numberOfFloors, int numberOfElevators) {
		this.name = name;
		this.numberOfFloors = numberOfFloors;

		this.elevatorController = new ElevatorController(numberOfElevators, numberOfFloors);
		this.elevatorController.setSchedulingStrategy(new FCFSScheduler());
	}

}
