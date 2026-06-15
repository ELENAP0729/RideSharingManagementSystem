package com.unimelb.swen90007.domain.schedules;
import java.util.ArrayList;import java.util.List;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Schedule {
    private List<TimeBlock> timeBlocks;
    private int userID;

    @JsonCreator
    public Schedule(
            @JsonProperty("userID") int userID,
            @JsonProperty("timeBlocks") List<TimeBlock> timeBlocks
    ) {
        this.userID = userID;
        this.timeBlocks = timeBlocks;
        System.out.println("timeBlocks: " + this.timeBlocks);
    }

    public Schedule(int userID) {
        this.userID=userID;
        this.timeBlocks = new ArrayList<>();
    };

    public Boolean isUnconfigured() { return this.timeBlocks.isEmpty(); }

    public int getUserID() {
        return userID;
    }
    public List<TimeBlock> getTimeBlocks() {
        return this.timeBlocks;
    }
    public void setSchedule(ArrayList<TimeBlock> timeBlocks){
        this.timeBlocks = timeBlocks;
    }
}
