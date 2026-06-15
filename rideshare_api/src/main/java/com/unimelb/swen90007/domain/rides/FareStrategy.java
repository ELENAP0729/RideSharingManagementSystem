package com.unimelb.swen90007.domain.rides;

interface FareStrategy {
    public Double computeRideFare(int PickupLocation, int DropoffLocation);
}
