package com.unimelb.swen90007.data_source;

import com.unimelb.swen90007.domain.accounts.Driver;
import com.unimelb.swen90007.domain.accounts.Rider;
import com.unimelb.swen90007.domain.accounts.User;
import com.unimelb.swen90007.domain.rides.Ride;
import com.unimelb.swen90007.domain.wallets.Wallet;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class WalletMapper {
	private final ConnectionProvider connectionProvider;
	private static String targetSchema = "app";

	public WalletMapper(ConnectionProvider connectionProvider) {
		this.connectionProvider = connectionProvider;
	}

	public Wallet findById(String userEmail) {
		var connection = connectionProvider.nextConnection();
		try (PreparedStatement statement = connection
				.prepareStatement("SELECT balance, version FROM " + targetSchema + ".wallet WHERE user_email = ?")) {

			statement.setString(1, userEmail);
			System.out.println("Executing query: " + statement);

			try (ResultSet rs = statement.executeQuery()) {
				if (!rs.next()) {
					return null; // user not found
				}

				return new Wallet(userEmail, rs.getDouble("balance"), rs.getInt("version"));

			}
		} catch (SQLException e) {
			System.out.println("SQLException: " + e.getMessage());
			throw new RuntimeException("Failed to get wallet info: " + e.getMessage(), e);
		} finally {
			connectionProvider.releaseConnection(connection);
		}
	}


	public void insert(Wallet wallet) {
		var connection = connectionProvider.nextConnection();
		try {
			String sql = "INSERT INTO " + targetSchema + ".wallet "
					+ "(user_email, balance, version)" + "VALUES (?, ?, ?)";
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setString(1, wallet.getUserEmail());
			stmt.setDouble(2, wallet.getBalance());
			stmt.setDouble(3, wallet.getVersion());
			System.out.println("WalletMapper.insert: new user statement = " + stmt.toString());
			stmt.executeUpdate();
		} catch (SQLException e) {
			System.out.println("SQLException: " + e.getMessage());
			throw new RuntimeException(String.format("failed to update ride: %s", e.getMessage()), e);
		} finally {
			connectionProvider.releaseConnection(connection);
		}
	}

	public void update(Wallet wallet) {
		var connection = connectionProvider.nextConnection();
		try {
			String sql = "UPDATE " + targetSchema + ".wallet " +
					"SET balance = ?, version = version + 1 " +
					"WHERE user_email = ? AND version = ?";
			System.out.println("WalletMapper.update: update wallet statement = " + sql);
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setDouble(1, wallet.getBalance());
			stmt.setString(2, wallet.getUserEmail());
			stmt.setInt(3, wallet.getVersion());

			int result = stmt.executeUpdate();
			if (result != 1) {
				throw new RuntimeException("Failed to update wallet: version mismatch or user not found");
			}
		} catch (SQLException e) {
			System.out.println("SQLException: " + e.getMessage());
			throw new RuntimeException("Failed to update wallet: " + e.getMessage(), e);
		} finally {
			connectionProvider.releaseConnection(connection);
		}
	}

}
