package com.unimelb.swen90007.domain.accounts;

import com.unimelb.swen90007.domain.rides.Ride;
import com.unimelb.swen90007.domain.schedules.Schedule;
import com.unimelb.swen90007.domain.schedules.TimeBlock;
import jakarta.servlet.ServletException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class Driver extends User implements UserDetails {

    private Schedule schedule;

    public Driver(String firstname, String lastname, String email, String password) {
        super(firstname, lastname, email, password, "driver");
    }

    public Driver(String firstname, String lastname, String email, String password, int userID) {
        super(firstname, lastname, email, password, userID, "driver");
        this.schedule = new Schedule(userID);
    }

    public Ride AcceptRide(Ride ride){
            ride.assignToDriver(this.email);
            return ride;
    }

    public void UpdateSchedule(ArrayList<TimeBlock> newTimes){
        if (this.schedule == null) {
            this.schedule = new Schedule(this.userID);
        }
        this.schedule.setSchedule(newTimes);
    }

}
