package com.unimelb.swen90007.data_source;

import com.unimelb.swen90007.domain.rides.Ride;
import com.unimelb.swen90007.domain.rides.RideStatus;
import com.unimelb.swen90007.domain.schedules.TimeBlock;

import java.sql.*;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;


public class RideMapper {
    private final ConnectionProvider connectionProvider;
    private static String targetSchema = "app";

    public RideMapper(ConnectionProvider connectionProvider) {this.connectionProvider = connectionProvider;}


    public void insert(Ride ride) {
        var connection = connectionProvider.nextConnection();
        try {
            String sql = "INSERT INTO "
                        + targetSchema + ".rides "
                        + "(rider_email, driver_email, pickup_location, dropoff_location, "
                        + "fare, ride_status, requested_time, day_of_week)"
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, ride.getRiderEmail());
            stmt.setString(2, ride.getDriverEmail());
            stmt.setInt(3, ride.getPickupLocation());
            stmt.setInt(4, ride.getDropOffLocation());
            stmt.setDouble(5, ride.getFare());
            stmt.setInt(6, ride.getRideStatus());
            stmt.setTimestamp(7, ride.getRequestedTime());
            stmt.setString(8, ride.getDayOfWeek());
            stmt.executeUpdate();
        } catch (SQLException e) {
        System.out.println("SQLException: " + e.getMessage());
        throw new RuntimeException(String.format("failed to update ride: %s", e.getMessage()), e);
    } finally {
        connectionProvider.releaseConnection(connection);
        }
    }

    public void commitRideAcceptance(Ride ride) {
        var connection = connectionProvider.nextConnection();
        try {

            String sql = "UPDATE " + targetSchema
                    + ".rides SET driver_email = ?, "
                    + "ride_status = ?"
                    + "WHERE id = ?";

            PreparedStatement stmt = connection.prepareStatement(sql);

            stmt.setString(1, ride.getDriverEmail());
            stmt.setInt(2,  ride.getRideStatus());
            stmt.setInt(3,  ride.getId());

            int result = stmt.executeUpdate();
            System.out.println("Update statement returns: " + result);

        } catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            throw new RuntimeException(String.format("failed to update ride: %s", e.getMessage()), e);
        } finally {
            connectionProvider.releaseConnection(connection);
        }
    }

    public void commitRideCancellation(Ride ride){
        var connection = connectionProvider.nextConnection();
        try {

            String sql = "UPDATE " + targetSchema
                    + ".rides SET "
                    + "ride_status = ?"
                    + " WHERE id = ?";

            PreparedStatement stmt = connection.prepareStatement(sql);

            stmt.setInt(1,  ride.getRideStatus());
            stmt.setInt(2,  ride.getId());

            int result = stmt.executeUpdate();
            System.out.println("Update statement returns: " + result);

        } catch (SQLException e) {
        System.out.println("SQLException: " + e.getMessage());
        throw new RuntimeException(String.format("failed to update ride: %s", e.getMessage()), e);
    } finally {
        connectionProvider.releaseConnection(connection);
        }
    }

    public void commitRideBegin(Ride ride){
        var connection = connectionProvider.nextConnection();
        try {

            String sql = "UPDATE " + targetSchema
                    + ".rides SET "
                    + "ride_status = ?"
                    + "WHERE id = ?";

            PreparedStatement stmt = connection.prepareStatement(sql);

            stmt.setInt(1,  ride.getRideStatus());
            stmt.setInt(2,  ride.getId());

            int result = stmt.executeUpdate();
            System.out.println("Update statement returns: " + result);

        } catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            throw new RuntimeException(String.format("failed to update ride: %s", e.getMessage()), e);
        } finally {
            connectionProvider.releaseConnection(connection);
        }
    }

    public void commitRideCompletion(Ride ride){
        var connection = connectionProvider.nextConnection();
        try {

            String sql = "UPDATE " + targetSchema
                    + ".rides SET "
                    + "ride_status = ?"
                    + "WHERE id = ?";

            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1,  ride.getRideStatus());
            stmt.setInt(2,  ride.getId());
            //System.out.println("Update statement returns: " + stmt.executeUpdate());
            int result = stmt.executeUpdate();
            System.out.println("Update statement returns: " + result);

        } catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            throw new RuntimeException(String.format("failed to update ride: %s", e.getMessage()), e);
        } finally {
            connectionProvider.releaseConnection(connection);
        }
    }

    public Ride findById(int id) {
        var connection = connectionProvider.nextConnection();
        try {
            System.out.println("RideMapper.indById: Finding ride by id: " + id);
            String sql = "SELECT id, rider_email, driver_email, pickup_location, dropoff_location, " +
                    "fare, ride_status, requested_time, day_of_week " +
                    "FROM app.rides WHERE id = ?";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                return null; // ride not found
            }
            return new Ride(
                        rs.getString("rider_email"),
                        rs.getString("driver_email"),
                        Integer.parseInt(rs.getString("pickup_location")),
                        Integer.parseInt(rs.getString("dropoff_location")),
                        rs.getDouble("fare"),
                        rs.getInt("ride_status"),
                        rs.getInt("id"),
                        rs.getTimestamp("requested_time"),
                        rs.getString("day_of_week")
                );

        } catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            throw new RuntimeException(String.format("failed to get schedule: %s", e.getMessage()), e);
        } finally {
            connectionProvider.releaseConnection(connection);
            }
    }

    public Ride findByIdForUpdate(int rideId) throws SQLException {
        var connection = connectionProvider.nextConnection();
        try {
            String sql = "SELECT id, rider_email, driver_email, pickup_location, dropoff_location, " +
                    "fare, ride_status, requested_time, day_of_week " +
                    "FROM app.rides WHERE id = ?" +
                    " FOR UPDATE";

            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setInt(1, rideId);
            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                return null; // ride not found
            }
            return new Ride(
                    rs.getString("rider_email"),
                    rs.getString("driver_email"),
                    Integer.parseInt(rs.getString("pickup_location")),
                    Integer.parseInt(rs.getString("dropoff_location")),
                    rs.getDouble("fare"),
                    rs.getInt("ride_status"),
                    rs.getInt("id"),
                    rs.getTimestamp("requested_time"),
                    rs.getString("day_of_week")
            );
        } catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            throw new RuntimeException(String.format("failed to get ride: %s", e.getMessage()), e);
        } finally {
            connectionProvider.releaseConnection(connection);
        }
    }

    public Ride findActiveRide(String email, String role) {
        var connection = connectionProvider.nextConnection();
        String sql;
        try {
            if (role.equals("rider")) {
                sql = "SELECT id, rider_email, driver_email, pickup_location, dropoff_location, " +
                        "fare, ride_status, requested_time, day_of_week " +
                        "FROM app.rides WHERE rider_email = ? AND  ride_status != ? AND ride_status != ?";

            } else if (role.equals("driver")) {
                sql = "SELECT id, rider_email, driver_email, pickup_location, dropoff_location, " +
                        "fare, ride_status, requested_time, day_of_week " +
                        "FROM app.rides WHERE driver_email = ? AND  ride_status != ? AND ride_status != ?";
            } else {
                throw new IllegalArgumentException("Invalid role");
            }
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, email);
            stmt.setInt(2, RideStatus.CANCELLED.ordinal());
            stmt.setInt(3, RideStatus.COMPLETED.ordinal());
            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                return null; // ride not found
            }
            return new Ride(
                    rs.getString("rider_email"),
                    rs.getString("driver_email"),
                    Integer.parseInt(rs.getString("pickup_location")),
                    Integer.parseInt(rs.getString("dropoff_location")),
                    rs.getDouble("fare"),
                    rs.getInt("ride_status"),
                    rs.getInt("id"),
                    rs.getTimestamp("requested_time"),
                    rs.getString("day_of_week")
            );

        } catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
        } finally {
            connectionProvider.releaseConnection(connection);
        }
        return null;
    }

    public List<Ride> findAllRidesForUsername(String email, String role) {
        var connection = connectionProvider.nextConnection();
        String sql;
        try {
            if (role.equals("rider")) {
                sql = "SELECT id, rider_email, driver_email, pickup_location, dropoff_location, " +
                        "fare, ride_status, requested_time, day_of_week " +
                        "FROM app.rides WHERE rider_email = ?";

            } else if (role.equals("driver")) {
                sql = "SELECT id, rider_email, driver_email, pickup_location, dropoff_location, " +
                        "fare, ride_status, requested_time, day_of_week " +
                        "FROM app.rides WHERE driver_email = ?";
            } else {
                throw new IllegalArgumentException("Invalid role");
            }
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            List<Ride> userRides = new ArrayList<>();

            while (rs.next()) {
                System.out.println("loading ride");
                Ride ride = new Ride(
                        rs.getString("rider_email"),
                        rs.getString("driver_email"),
                        Integer.parseInt(rs.getString("pickup_location")),
                        Integer.parseInt(rs.getString("dropoff_location")),
                        rs.getDouble("fare"),
                        rs.getInt("ride_status"),
                        rs.getInt("id"),
                        rs.getTimestamp("requested_time"),
                        rs.getString("day_of_week")
                );
                userRides.add(ride);
                System.out.println("ride: " + ride.toString());
            }
            return userRides;

        } catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            throw new RuntimeException(String.format("failed to get ride: %s", e.getMessage()), e);
        } finally {
            connectionProvider.releaseConnection(connection);
        }
    }

    public ArrayList<Ride> findRidesWithinTimeBlocks(List<TimeBlock> blocks) {
        var connection = connectionProvider.nextConnection();
        try {
            System.out.println("Querying for rides with time blocks");
            StringBuilder where = new StringBuilder();
            List<Object> params = new ArrayList<>();
            where.append("driver_email is NULL");
            if (!blocks.isEmpty()) {
                where.append(" AND ( ");
                for (int i = 0; i < blocks.size(); i++) {
                    TimeBlock b = blocks.get(i);
                    if (i > 0) where.append(" OR ");
                    where.append("(day_of_week = ? AND CAST(requested_time AS TIME) BETWEEN ? AND ?)");
                    params.add(b.getDay().toString());
                    System.out.println("day of week: " + b.getDay().toString());
                    params.add(Time.valueOf(b.getStartTime()));
                    params.add(Time.valueOf(b.getEndTime()));
                }
                where .append(" ) ");
            }

            String sql = "SELECT id, rider_email, driver_email, pickup_location, dropoff_location, " +
                    "fare, ride_status, requested_time, day_of_week " +
                    "FROM app.rides WHERE " + where;

            PreparedStatement stmt = connection.prepareStatement(sql);
            for (int i = 0; i < params.size(); i++) {
                System.out.println(params.get(i));
                stmt.setObject(i + 1, params.get(i));
            }
            System.out.println("Executing query: " + sql);
            ResultSet rs = stmt.executeQuery();
            ArrayList<Ride> rides = new ArrayList<>();
            while (rs.next()) {
                System.out.println("making ride");
                Ride ride = new Ride(
                                    rs.getString("rider_email"),
                                    rs.getString("driver_email"),
                                    Integer.parseInt(rs.getString("pickup_location")),
                                    Integer.parseInt(rs.getString("dropoff_location")),
                                    rs.getDouble("fare"),
                                    rs.getInt("ride_status"),
                                    rs.getInt("id"),
                                    rs.getTimestamp("requested_time"),
                                    rs.getString("day_of_week")
                        );
                System.out.println("Ride time: " + ride.getRequestedTime());
                System.out.println("Ride day" + ride.getDayOfWeek());
                rides.add(ride);
                System.out.println("ride: " + ride.toString());
            }
            System.out.println("ride made");
            return rides;

        } catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            throw new RuntimeException(String.format("failed to get schedule: %s", e.getMessage()), e);
        } finally {
            connectionProvider.releaseConnection(connection);
        }
    }


}

