# LLD of Parking Lot

Requirements -
1. Parking Lot has multiple slot types for various vehicle types like bike, car, truck
2. Dynamic slot allocation based on vehicle type
3. user can pay while exiting with multiple methods like UPI, Card
4. Entry ticket issuance with exit validation

Out of Scope
1. Concurrent processing of parking slot

## Object Identification
1. Vehicle
2. Parking Lot
3. Parking spot
4. Ticket/Invoice
5. Payment

## Approach
- Use Factory pattern for Vehicle object creation
- Use Strategy pattern for Payment to support various payment modes
- Use Strategy Pattern for slot pricing - some parking spaces like airports have dynamic pricing.
- Use Singeton for Parking Lot as there will be only one PL object.
- Observer Pattern for exit notifications (optional feature though)


## Extensibility: Multi-Floor Parking Lot
### Problem Statement:
Currently, the implementation is based on a single floor. If the interviewer asks how will we accommodate multi floor parking, here is how to approach it.

Solution
We can crate `ParkingFloor` class & encapsulate the logic of handling parking spots within this class. The `ParkingLot` class would then manage multiple floors, while each floor manages its own parking spots.

> This approach adheres to single responsibility principle(SRP), ensuring that each class has a distinct responsibility.

