package com.unimelb.swen90007.domain.rides;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

import com.unimelb.swen90007.data_source.RideMapper;
import com.unimelb.swen90007.data_source.TransactionManager;
import com.unimelb.swen90007.domain.accounts.Driver;
import com.unimelb.swen90007.domain.accounts.Rider;
import com.unimelb.swen90007.domain.accounts.User;
import com.unimelb.swen90007.domain.schedules.Schedule;
import com.unimelb.swen90007.domain.schedules.ScheduleService;
import com.unimelb.swen90007.domain.wallets.WalletService;

public class RideService {
	private final ScheduleService scheduleService;
	private final RideMapper rideMapper;
	private final WalletService walletService;
	private final FareCalculator fareCalculator = new FareCalculator();
	private final TransactionManager transactionManager;

	public List<Ride> getAcceptableRides(Driver driver) {
		// retrieve schedule
		Schedule schedule = this.scheduleService.getSchedule(driver.getUserID());
		return this.rideMapper.findRidesWithinTimeBlocks(schedule.getTimeBlocks());
	}

	public List<Ride> getRides(String userEmail, String userRole) {
		return (List<Ride>) this.rideMapper.findAllRidesForUsername(userEmail, userRole);

	}

	public Ride LookUpRide(int rideID) {
		return this.rideMapper.findById(rideID);
	}

	public void riderRequestRide(String riderEmail, int pickupLocation, int dropOffLocation, Timestamp requestedTime) {
		Double riderWalletBalance = this.walletService.getBalance(riderEmail);
		Ride ride = new Ride(riderEmail, riderWalletBalance, pickupLocation, dropOffLocation, requestedTime);
		this.rideMapper.insert(ride);
	}

	/*public RideService(RideMapper rideMapper, ScheduleService scheduleService, WalletService walletService, TransactionManager transactionManager) {
		this.rideMapper = rideMapper;
		this.scheduleService = scheduleService;
		this.walletService = walletService;
		this.transactionManager = transactionManager;
	}*/

	public RideService(RideMapper rideMapper, ScheduleService scheduleService, WalletService walletService,
					   TransactionManager transactionManager) {
		this.scheduleService = scheduleService;
		this.rideMapper = rideMapper;
		this.walletService = walletService;
		this.transactionManager = transactionManager;
	}

	public Double ComputeFare(int pickupLocation, int dropoffLocation) {
		return this.fareCalculator.computeRideFare(pickupLocation, dropoffLocation);
	}

	//--------------------------state update logic-----------------------------------
	public void assignDriverToRide(Driver driver, int rideID) throws SQLException, RuntimeException {
		this.transactionManager.executeInTransaction(conn -> {
			Ride ride = this.rideMapper.findById(rideID);
			/*if (this.rideMapper.findActiveRide(driver.getUsername(), driver.getRoleType()) != null){
				throw new RuntimeException("Driver already assigned to ride");
			}*/
			System.out.println(ride);
			System.out.println(ride.getRideStatus());
			System.out.println(RideStatus.REQUESTED.ordinal());
			if (ride == null || ride.getRideStatus() != RideStatus.REQUESTED.ordinal()) {
				throw new RuntimeException("rider can only be cancelled when in the 'REQUESTED' state");
			}
			driver.AcceptRide(ride);
			this.rideMapper.commitRideAcceptance(ride);
			return null;
		}
		);
	}

	public void beginRide(int rideID) throws SQLException {
		Ride r =  this.rideMapper.findById(rideID);
		// status not ACCEPTED throw exception
		if (r == null || r.getRideStatus() != RideStatus.ACCEPTED.ordinal()) {
			throw new RuntimeException("rider status is not ACCEPTED");
		}
		r.updateStatus(RideStatus.ENROUTE);
		this.rideMapper.commitRideBegin(r);
	}

	public void cancelRide(int rideID) throws SQLException {
			this.transactionManager.executeInTransaction(conn -> {
				Ride r = this.rideMapper.findByIdForUpdate(rideID);
				if (r == null || r.getRideStatus() != RideStatus.REQUESTED.ordinal()) {
					throw new RuntimeException("rider can only be cancelled when in the 'REQUESTED' state");
				}
				r.updateStatus(RideStatus.CANCELLED);
				this.rideMapper.commitRideCancellation(r);
				return null;
			}
			);
	}
	//-------------------------------------------------------------------------------------------------------
	public void completeRide(int rideID) throws SQLException {
		transactionManager.executeInTransaction(conn->{
			// status not ACCEPTED throw exception
			Ride r = this.rideMapper.findById(rideID);
			System.out.println(r == null);
			if (r == null || r.getRideStatus() != RideStatus.ENROUTE.ordinal()) {
				throw new RuntimeException("driver ride status is not ENROUTE");
			}
			// lock acquired here
			this.walletService.createPayment(r);
			r.updateStatus(RideStatus.COMPLETED);
			this.rideMapper.commitRideCompletion(r);
			return null;
			}
		);

	}
}
