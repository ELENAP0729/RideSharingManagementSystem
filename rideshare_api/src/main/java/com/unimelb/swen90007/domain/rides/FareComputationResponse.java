package com.unimelb.swen90007.domain.rides;

public class FareComputationResponse {
    private Double fare;
    public FareComputationResponse(Double fare) {
        this.fare = fare;
    }
    public Double getFare() { return fare; }
}
