package com.unimelb.swen90007.data_source;



import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;

import com.unimelb.swen90007.domain.accounts.Rider;
import com.unimelb.swen90007.domain.accounts.User;

import com.unimelb.swen90007.domain.accounts.Driver;
import com.unimelb.swen90007.domain.rides.Ride;


public class UserRepository {
    private final ConnectionProvider connectionProvider;
    private static String targetSchema = "app";

    public UserRepository(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    public static void SetTargetSchema(String targetSchema) {
        UserRepository.targetSchema = targetSchema;
    }

    public User findByEmail(String userEmail) {
        var connection = connectionProvider.nextConnection();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT id, first_name, last_name, email, password, role_type FROM " + targetSchema + ".users WHERE email = ?"
        )) {
            statement.setString(1, userEmail);
            System.out.println("Executing query: " + statement);

            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return null; // user not found
                }

                String firstname = rs.getString("first_name");
                String lastname = rs.getString("last_name");
                String email = rs.getString("email");
                String password = rs.getString("password");
                int id = rs.getInt("id");
                String role_type = rs.getString("role_type");

                if ("driver".equalsIgnoreCase(role_type)) {
                    System.out.println(firstname + " " + lastname + " " + email + " " + password + " " + id);
                    return new Driver(firstname, lastname, email, password, id);
                } else if ("rider".equalsIgnoreCase(role_type)) {
                    System.out.println(firstname + " " + lastname + " " + email + " " + password + " " + id);
                    return new Rider(firstname, lastname, email, password, id);
                } else {
                    System.out.println("Invalid role type: " + role_type);
                    throw new RuntimeException("Role type not recognized: " + role_type);
                }
            }
        } catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            throw new RuntimeException("Failed to get auth info: " + e.getMessage(), e);
        } finally {
            connectionProvider.releaseConnection(connection);
        }
    }


    public User findById(int userID){return null;};

    public void insert(User user) {
        var connection = connectionProvider.nextConnection();
        try {
            String sql = "INSERT INTO "
                    + targetSchema + ".users "
                    + "(first_name, last_name, email, password, role_type) "
                    + "VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, user.getFirstname());
            stmt.setString(2, user.getLastname());
            stmt.setString(3, user.getUsername());
            stmt.setString(4, user.getPassword());
            stmt.setString(5, user.getRoleType());
            System.out.println("UserRepository.insert: new user statement = " + stmt.toString());
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println("SQLException: " + e.getMessage());
            throw new RuntimeException(String.format("failed insert new user: %s", e.getMessage()), e);
        } finally {
            connectionProvider.releaseConnection(connection);
        }
    }

    public User update(User user){return null;};

    public User delete(User user){return null;};
}
