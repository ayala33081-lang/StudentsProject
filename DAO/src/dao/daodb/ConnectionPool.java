package dao.daodb;

import dao.DaoException;
import java.sql.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/** מאגר חיבורים למסד הנתונים (Object Pool + Singleton). */
public class ConnectionPool {
    private static final String URL = "jdbc:mysql://localhost:3306/school_db";
    private static final String USER = "root";
    private static final String PASSWORD = System.getenv("DB_PASSWORD");
    private static final int SIZE = 5;

    private static ConnectionPool instance;
    private final BlockingQueue<Connection> pool = new ArrayBlockingQueue<>(SIZE);

    private ConnectionPool() throws DaoException {
        try {
            for (int i = 0; i < SIZE; i++)
                pool.add(DriverManager.getConnection(URL, USER, PASSWORD));
        } catch (SQLException e) {
            throw new DaoException("Cannot connect to DB: " + e.getMessage(), e);
        }
    }

    public static synchronized ConnectionPool getInstance() throws DaoException {
        if (instance == null) instance = new ConnectionPool();
        return instance;
    }

    public Connection getConnection() throws DaoException {
        try {
            return pool.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new DaoException("Interrupted while waiting for a connection", e);
        }
    }

    public void returnConnection(Connection connection) {
        pool.offer(connection);
    }

    public void closeAll() throws DaoException {
        try {
            for (Connection c : pool) c.close();
        } catch (SQLException e) {
            throw new DaoException("Cannot close connections", e);
        }
    }
}
