package com.elevatorsystem.schedulers;

import com.elevatorsystem.models.Elevator;

public interface SchedulingStrategy
{
    //	Determines the next stop for the given elevator
	int getNextStop(Elevator elevator);
}
