package com.parkinglot.payment;

public interface PaymentStrategy
{
	void processPayment(double amount);
}
