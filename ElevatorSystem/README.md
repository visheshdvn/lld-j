# Elevator System

An elevator system is designed to efficiently transport people between different floors in a building. The system needs to handle multiple requests, optimize elevator movements, and ensure safety. The system should be able to accommodate different priorities, handle emergency situations & provide a smooth user experience.

## Rules of the System
1. The building has multiple floors and can have multiple elevators.
2. Elevators can be called from any floor & can travel to any floor.
3. Each elevator has a maximum capacity & weight limit.
4. The system schedules elevator movement based on requests & optimize for efficiency.

## Operation
1. Users can call the elevator from any floor by pressing *up/down* buttons.
2. Inside the elevator users can select the destination floor.
3. The system prioritizes and schedules these requests efficiently.
4. Elevators have indicators showing current floors and direction.

## Safety Features
1. Emergency stop functionality is there.
2. *Overloaded Detection* - prevents elevator movement if capacity exceeds.
3. Door sensors prevents doors from closing if obstructed.

## Design Patterns Used
1. Command Pattern - For elevator buttons
2. Strategy Pattern - For scheduling the elevator movements
3. Observer Pattern - To control the Elevator display