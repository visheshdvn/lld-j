package com.elevatorsystem;

import com.elevatorsystem.controllers.ElevatorController;
import com.elevatorsystem.enums.Direction;
import com.elevatorsystem.models.Building;
import com.elevatorsystem.models.Elevator;
import com.elevatorsystem.observers.ElevatorDisplay;
import com.elevatorsystem.schedulers.impl.FCFSScheduler;

import java.util.List;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main
{
	static void main()
	{
		Building building = new Building("Office Tower", 10, 3);
		ElevatorController controller = building.getElevatorController();

		// Create an ElevatorDisplay to observe and display elevator events
		ElevatorDisplay display = new ElevatorDisplay();
		for (Elevator elevator : controller.getElevators()) {
			elevator.addObserver(display); // Add the display as an observer for all elevators
		}

		// Simulate elevator requests using a command-line interface
		Scanner scan = new Scanner(System.in);
		boolean running = true;

		// Display simulation details and options
		IO.println("Elevator System Simulation");
		IO.println("Building: " + building.getName());
		IO.println("Floors: " + building.getNumberOfFloors());
		IO.println("Elevators: " + controller.getElevators().size());

		while(running) {
			IO.println("nSelect an option:");
			IO.println("1. Request elevator (external)");
			IO.println("2. Request floor (internal)");
			IO.println("3. Simulate next step");
			IO.println("4. Change scheduling strategy");
			IO.println("5. Exit simulation");

			int choice = scan.nextInt();

			switch(choice) {
				case 1:
					// Handle external elevator request
					// Handle internal elevator floor request
					IO.print("Enter elevator ID: ");
					int externalElevatorId = scan.nextInt();
					controller.setCurrentElevatorId(externalElevatorId);

					IO.print("Enter floor number: ");
					int floorNum = scan.nextInt();
					IO.print("Direction (1 for UP, 2 for DOWN): ");
					int dirChoice = scan.nextInt();
					Direction dir = dirChoice == 1 ? Direction.UP : Direction.DOWN;
					controller.requestElevator(externalElevatorId, floorNum, dir); // means: pressed down button on 5th floor of 2nd elevator

					break;
				case 2:
					// Handle internal elevator request
					IO.print("Enter elevator ID: ");
					int elevatorId = scan.nextInt();
					controller.setCurrentElevatorId(elevatorId);

					IO.print("Enter destination floor: ");
					int destFloor = scan.nextInt();
					controller.requestFloor(elevatorId, destFloor);

					break;
				case 3:
					// Simulate the next step in the system
					IO.println("Simulating next step...");
					controller.step(); // Perform the simulation step
					displayElevatorStatus(controller.getElevators()); // Display elevator statuses
					break;

				case 4:
					// Change the scheduling strategy
					IO.println("Select strategy:");
					IO.println("1. SCAN Algorithm");
					IO.println("2. FCFS Algorithm");
					IO.println("3. Look Algorithm");
					int strategyChoice = scan.nextInt();
					if (strategyChoice == 1) {
//						controller.setSchedulingStrategy(new ScanSchedulingStrategy());
//						IO.println("Strategy set to SCAN Algorithm");
					} else {
						controller.setSchedulingStrategy(new FCFSScheduler());
						IO.println("Strategy set to Nearest Elevator First");
					}
					break;

				case 5:
					// Exit the simulation
					running = false;
					break;
				default:
					// Handle invalid choices
					IO.println("Invalid choice!");
			}
		}
	}

	private static void displayElevatorStatus(List<Elevator> elevators) {
		System.out.println("nElevator Status:");
		for (Elevator elevator : elevators) {
			// Print details of each elevator, including current floor, direction, and
			// state
			System.out.println("Elevator " + elevator.getId() + ": Floor "
									   + elevator.getCurrentFloor() + ", Direction "
									   + elevator.getDirection() + ", State " + elevator.getState()
									   + ", Destinations " + elevator.getDestinationFloors());
		}
	}
}
