package com.unimelb.swen90007.data_source;

import java.sql.PreparedStatement;
import java.sql.SQLException;

import com.unimelb.swen90007.domain.rides.Payment;

public class PaymentMapper {
	private final ConnectionProvider connectionProvider;
	private static String targetSchema = "app";

	public PaymentMapper(ConnectionProvider connectionProvider) {
		this.connectionProvider = connectionProvider;
	}

	public void insert(Payment payment) {
		var connection = connectionProvider.nextConnection();
		try {
			String sql = "INSERT INTO " + targetSchema + ".payment " + "(ride_id, amount,pay_time)" + "VALUES (?, ?,?)";
			PreparedStatement stmt = connection.prepareStatement(sql);
			stmt.setInt(1, payment.getRideId());
			stmt.setDouble(2, payment.getAmount());
			stmt.setTimestamp(3, payment.getPayTime());
			System.out.println("Payment.insert: new payment statement = " + stmt.toString());
			stmt.executeUpdate();
		} catch (SQLException e) {
			System.out.println("SQLException: " + e.getMessage());
			throw new RuntimeException(String.format("failed to insert payment: %s", e.getMessage()), e);
		} finally {
			connectionProvider.releaseConnection(connection);
		}
	}

}
