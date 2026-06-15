package com.unimelb.swen90007.domain.rides;

import com.unimelb.swen90007.domain.rides.RideStatus;
import java.sql.Timestamp;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.DayOfWeek;

public class Ride {
	private String riderEmail;
	private String driverEmail;
	private int pickupLocation;
	private int dropOffLocation;
	private Double fare;
	private int rideStatus;
	private int id;
	private String dayOfWeek;
	private Timestamp requestedTime;

	public Ride(String riderEmail, Double riderWalletBalance, int pickupLocation, int dropOffLocation,
			Timestamp requestedTime) {
		this.riderEmail = riderEmail;
		this.dayOfWeek = requestedTime.toLocalDateTime().getDayOfWeek().toString();
		this.pickupLocation = pickupLocation;
		this.dropOffLocation = dropOffLocation;
		this.rideStatus = 0;
		this.requestedTime = requestedTime;
		this.fare = this.getFare(riderWalletBalance, pickupLocation, dropOffLocation);
	}

	public Double getFare(Double riderWalletBalance, int pickupLocation, int dropOffLocation) {
		Double fare = new FareCalculator().computeRideFare(pickupLocation, dropOffLocation);
		if (riderWalletBalance < fare) {
			throw new InsufficientFundsException("Insufficient funds");
		}
		return fare;
	}

	public Ride(String riderEmail, String driverEmail, int pickupLocation, int dropOffLocation, Double fare,
			int rideStatus, int id, Timestamp requestedTime, String dayOfWeek) {
		this.riderEmail = riderEmail;
		this.driverEmail = driverEmail;
		this.pickupLocation = pickupLocation;
		this.dropOffLocation = dropOffLocation;
		this.fare = fare;
		this.rideStatus = rideStatus;
		this.id = id;
		this.requestedTime = requestedTime;
		this.dayOfWeek = dayOfWeek;
	}

	public String getRiderEmail() {
		return this.riderEmail;
	}

	public String getDriverEmail() {
		return this.driverEmail;
	}

	public int getPickupLocation() {
		return this.pickupLocation;
	}

	public int getDropOffLocation() {
		return this.dropOffLocation;
	}

	public Double getFare() {
		return this.fare;
	}

	public int getRideStatus() {
		return this.rideStatus;
	}

	public int getId() {
		return this.id;
	}

	public String getDayOfWeek() {
		return this.dayOfWeek;
	}

	public Timestamp getRequestedTime() {
		return this.requestedTime;
	}

	public void updateStatus(RideStatus status) {
		this.rideStatus = status.ordinal();
	}

	public void assignToDriver(String driverEmail) {
		System.out.println(
				"Ride.AssignToDriver," + " driverEmail: " + this.driverEmail + ", rideStatus: " + this.rideStatus);
		if (this.driverEmail == null && this.rideStatus == RideStatus.REQUESTED.ordinal()) {
			this.driverEmail = driverEmail;
			this.rideStatus = RideStatus.ACCEPTED.ordinal();
		} else {
			throw new RuntimeException("Ride already accepted");
		}
	}
}
