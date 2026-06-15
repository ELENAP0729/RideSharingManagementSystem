package com.unimelb.swen90007.domain.rides;

import java.sql.Timestamp;

public class Payment {

	private double amount;

	private Timestamp payTime;

	private int rideId;

	public Payment(int rideId, double amount, Timestamp payTime) {
		this.rideId = rideId;
		this.amount = amount;
		this.payTime = payTime;
	}

	public double getAmount() {
		return amount;
	}

	public Timestamp getPayTime() {
		return payTime;
	}

	public int getRideId() {
		return rideId;
	}
	
	
}
