package com.unimelb.swen90007.data_source;
import com.unimelb.swen90007.domain.schedules.Schedule;
import com.unimelb.swen90007.domain.schedules.TimeBlock;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;


public class ScheduleMapper {
    private final ConnectionProvider connectionProvider;
    private static String targetSchema = "app";
    public ScheduleMapper(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }
    public static void SetTargetSchema(String targetSchema) {
        ScheduleMapper.targetSchema = targetSchema;
    }

    public Schedule findById(int userID) {
        System.out.println("in find by id");
        Schedule schedule = new Schedule(userID);
        var connection = connectionProvider.nextConnection();

        ArrayList<TimeBlock> timeBlocks = new ArrayList<>();
        try {
            PreparedStatement statement = connection.prepareStatement(
                    "SELECT start_time, end_time, weekday FROM " + targetSchema + ".schedule WHERE user_id = ?"
            );
            statement.setInt(1, userID);
            System.out.println("Executing query: " + statement.toString());
            ResultSet rs = statement.executeQuery();
            while (rs.next()) {
                    LocalTime startTime = rs.getTime("start_time").toLocalTime();
                    LocalTime endTime = rs.getTime("end_time").toLocalTime();
                    DayOfWeek day = DayOfWeek.valueOf(rs.getString("weekday").toUpperCase());
                    timeBlocks.add(new TimeBlock(startTime, endTime, day));
                    System.out.println(day + " " + startTime + " " + endTime + " " + rs.getString("weekday"));
            }
        schedule.setSchedule(timeBlocks);
        } catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            throw new RuntimeException(String.format("failed to get schedule: %s", e.getMessage()), e);
        } finally {
            connectionProvider.releaseConnection(connection);
        }
        return schedule;
    }
    public Schedule insert(Schedule schedule) {
        var connection = connectionProvider.nextConnection();
        try {
            int userID = schedule.getUserID();
            List<TimeBlock> timeBlocks = schedule.getTimeBlocks();
            for (int i = 0; i < timeBlocks.size(); i++) {
                PreparedStatement statement = connection.prepareStatement(
                        "INSERT INTO " + targetSchema
                                + ".schedule (user_id, start_time, end_time, weekday) VALUES (?, ?, ?, ?)"
                );
                TimeBlock timeBlock = timeBlocks.get(i);
                statement.setInt(1, userID);
                statement.setTime(2, Time.valueOf(timeBlock.getStartTime()));
                statement.setTime(3, Time.valueOf(timeBlock.getEndTime()));
                statement.setString(4, timeBlock.getDay().toString());
                statement.execute();

            }


        } catch (SQLException e) {
            throw new RuntimeException(String.format("failed to insert new driver: %s", e.getMessage()), e);
        } finally {
            connectionProvider.releaseConnection(connection);
        }
        return schedule;
    }

    public Schedule update(Schedule schedule) {
        var connection = connectionProvider.nextConnection();
        try {
            int userID = schedule.getUserID();
            List<TimeBlock> timeBlocks = schedule.getTimeBlocks();
            for (int i = 0; i < timeBlocks.size(); i++) {
                PreparedStatement statement = connection.prepareStatement(
                        "UPDATE " + targetSchema + ".schedule SET start_time = ?, end_time = ?, weekday = ? WHERE user_id = ?"
                );
                TimeBlock timeBlock = timeBlocks.get(i);
                statement.setTime(1, Time.valueOf(timeBlock.getStartTime()));
                statement.setTime(2, Time.valueOf(timeBlock.getEndTime()));
                statement.setString(3, timeBlock.getDay().toString());
                statement.setInt(4, userID);
                statement.execute();

            }


        } catch (SQLException e) {
            throw new RuntimeException(String.format("failed to insert new driver: %s", e.getMessage()), e);
        } finally {
            connectionProvider.releaseConnection(connection);
        }
        return schedule;
    }

    public Schedule delete(Schedule schedule) {
        var connection = connectionProvider.nextConnection();
        try {
            int userID = schedule.getUserID();
            List<TimeBlock> timeBlocks = schedule.getTimeBlocks();
            for (int i = 0; i < timeBlocks.size(); i++) {
                PreparedStatement statement = connection.prepareStatement(
                        "DELETE from " + targetSchema + ".schedule WHERE user_id = ?"
                );
                //TimeBlock timeBlock = timeBlocks.get(i);
                statement.setInt(1, userID);
                statement.execute();

            }


        } catch (SQLException e) {
            throw new RuntimeException(String.format("failed to insert new driver: %s", e.getMessage()), e);
        } finally {
            connectionProvider.releaseConnection(connection);
        }
        return schedule;
    }
}
