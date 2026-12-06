package com.investment.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Database {

  private static final String URL =
    "jdbc:postgresql://127.0.0.1:5432/investment_company";

  private static final String USER = "investment";

  private Database() {}

  public static Connection getConnection() throws SQLException {
    String password = System.getenv("DB_PASSWORD");

    if (password == null) {
      throw new IllegalStateException("DB_PASSWORD is not configured");
    }

    return DriverManager.getConnection(URL, USER, password);
  }
}
