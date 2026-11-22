package com.parkinglot.payment.impl;

import com.parkinglot.payment.PaymentStrategy;

public class UPIPayment implements PaymentStrategy
{
	@Override
	public void processPayment(double amount)
	{
		IO.println("Payment done through UPI");
	}
}
