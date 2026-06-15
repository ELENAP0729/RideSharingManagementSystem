package com.unimelb.swen90007.domain.rides;




public class FareCalculator implements FareStrategy {

    // postcode constants
    public static final int AIRPORT_POSTCODE = 3045;
    public static final int VICTORIA_MAX_BOUND = 3999;
    public static final int VICTORIA_MIN_BOUND = 3000;
    public static final int METRO_MAX_BOUND = 3299;
    public static final int METRO_MIN_BOUND = 3000;
    // fares
    public static final Double AIRPORT_FARE = 60.0;
    public static final Double REGIONAL_FARE = 222.0;
    public static final Double INTERSTATE_FARE = 500.0;
    public static final Double METRO_FARE = 40.0;

    private static boolean isInterState(int pickupLocation, int dropOffLocation) {
        return !((VICTORIA_MIN_BOUND <= pickupLocation && pickupLocation <= VICTORIA_MAX_BOUND)
                &&
                (VICTORIA_MIN_BOUND <= dropOffLocation && dropOffLocation <= VICTORIA_MAX_BOUND));
    }

    private static boolean isRegional(int pickupLocation, int dropOffLocation) {
        return ((METRO_MAX_BOUND < pickupLocation && pickupLocation <= VICTORIA_MAX_BOUND)
                ||
                (METRO_MAX_BOUND < dropOffLocation && dropOffLocation <= VICTORIA_MAX_BOUND));
    }
    public Double computeRideFare(int pickupLocation, int dropOffLocation) {
        if (pickupLocation == AIRPORT_POSTCODE || dropOffLocation == AIRPORT_POSTCODE) {
            return AIRPORT_FARE;
        } else if (isInterState(pickupLocation, dropOffLocation)) {
            return INTERSTATE_FARE;
        } else if (isRegional(pickupLocation, dropOffLocation)) {
            return REGIONAL_FARE;
        } else {
            return METRO_FARE;
        }
    }

    public FareCalculator() {}
}
