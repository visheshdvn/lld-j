package com.elevatorsystem.commands.impl;

import com.elevatorsystem.commands.ElevatorCommand;
import com.elevatorsystem.controllers.ElevatorController;
import com.elevatorsystem.enums.Direction;
import lombok.Getter;

@Getter
public class ElevatorRequest implements ElevatorCommand
{
//	made fields final because content of request object shouldn't be modified
	private final int elevatorId;
	private final int floor;
	private final Direction requestDirection;

	private final ElevatorController elevatorController;
	private final boolean isInternalRequest;

	public ElevatorRequest(
			int elevatorId,
			int floor,
			boolean isInternalRequest,
			Direction requestDirection
	)
	{
		this.elevatorId = elevatorId;
		this.floor = floor;
		this.requestDirection = requestDirection;
		this.elevatorController = new ElevatorController();
		this.isInternalRequest = isInternalRequest;
	}

	// Execute method to process the request via the controller
	@Override
	public void execute()
	{
		if(isInternalRequest) {
			elevatorController.requestFloor(elevatorId, floor);
		} else {
			elevatorController.requestElevator(elevatorId, floor, requestDirection);
		}
	}
}
