package com.unimelb.swen90007.data_source;

import java.sql.Connection;
import java.sql.SQLException;

public class TransactionManager {
    private final ConnectionProvider connectionProvider;

    public TransactionManager(ConnectionProvider connectionProvider) {
        this.connectionProvider = connectionProvider;
    }

    public interface TransactionCallback<T> {
        // was two different connection classes to choose from, keep in mind
        T execute(Connection conn) throws SQLException;
    }

    public <T> T executeInTransaction(TransactionCallback<T> callback) throws SQLException {
        try (Connection conn = connectionProvider.nextConnection()) {
            conn.setAutoCommit(false);
            try {
                T result = callback.execute(conn);
                conn.commit();
                return result;
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }
}
