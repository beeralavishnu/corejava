package com.iispl.connectionpool;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public final class ConnectionPool {

	private static final HikariDataSource dataSource;

	static {
		try {
			Properties props = new Properties();

			InputStream in = ConnectionPool.class.getClassLoader().getResourceAsStream("db.properties");

			if (in == null)
				throw new RuntimeException("db.properties not found in classpath");

			props.load(in);

			String url = props.getProperty("CONNECTION_STRING");
			String username = props.getProperty("USERNAME");
			String password = props.getProperty("PASSWORD");

			HikariConfig config = new HikariConfig();
			config.setJdbcUrl(url);
			config.setUsername(username);
			config.setPassword(password);

			// Pool sizing
			config.setMaximumPoolSize(10);
			config.setMinimumIdle(2);

			// Timeouts
			config.setIdleTimeout(30000);
			config.setConnectionTimeout(30000);
			config.setMaxLifetime(1800000);

			config.setAutoCommit(true);

			// Performance
			config.addDataSourceProperty("cachePrepStmts", "true");
			config.addDataSourceProperty("prepStmtCacheSize", "250");
			config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");

			config.setPoolName("BankingPool");

			dataSource = new HikariDataSource(config);

			System.out.println("");
			System.out.println("Connection Pool Initialised");
			System.out.println("Database  : banksettlement");
			System.out.println("Schema    : settlement_schema");
			System.out.println("Pool Name : BankingPool");

		} catch (Exception e) {
			throw new ExceptionInInitializerError("Failed to initialise ConnectionPool: " + e.getMessage());
		}
	}

	// Private constructor — no instantiation
	private ConnectionPool() {
	}

	// Get connection from pool
	public static Connection getConnection() throws SQLException {
		return dataSource.getConnection();
	}

	// Shutdown pool
	public static void shutdown() {
		if (dataSource != null && !dataSource.isClosed()) {
			dataSource.close();
			System.out.println("Connection Pool Shutdown");
		}
	}

	// Silent close helper
	public static void close(AutoCloseable... resources) {
		for (AutoCloseable r : resources) {
			if (r != null) {
				try {
					r.close();
				} catch (Exception ignored) {
				}
			}
		}
	}
}