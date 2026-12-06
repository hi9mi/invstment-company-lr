package com.investment.repository;

import com.investment.config.Database;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;

public class InvestmentRepository {

  public record Profit(
    BigDecimal grossProfit,
    BigDecimal companyProfit,
    BigDecimal clientProfit
  ) {}

  public Profit calculateProfit(int id) throws SQLException {
    try (Connection connection = Database.getConnection()) {
      return calculateProfit(connection, id);
    }
  }

  private Profit calculateProfit(
    Connection connection,
    int id
  ) throws SQLException {
    String sql = """
    SELECT *
    FROM calculate_security_profit(?)
    """;

    try (PreparedStatement statement = connection.prepareStatement(sql)) {
      statement.setInt(1, id);

      try (ResultSet result = statement.executeQuery()) {
        if (!result.next()) {
          throw new SQLException("Результат не найден");
        }

        return new Profit(
          result.getBigDecimal("gross_profit"),
          result.getBigDecimal("company_profit"),
          result.getBigDecimal("client_profit")
        );
      }
    }
  }

  public Profit closeInvestment(
    int id,
    LocalDate saleDate,
    BigDecimal salePrice,
    boolean saveChanges
  ) throws SQLException {
    String sql = """
    CALL close_security_investment(?, ?, ?)
    """;

    try (Connection connection = Database.getConnection()) {
      connection.setAutoCommit(false);

      try {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
          statement.setInt(1, id);
          statement.setObject(2, saleDate);
          statement.setBigDecimal(3, salePrice);

          statement.execute();
        }

        try (Statement statement = connection.createStatement()) {
          statement.execute("SET CONSTRAINTS ALL IMMEDIATE");
        }

        Profit profit = calculateProfit(connection, id);

        if (saveChanges) {
          connection.commit();
        } else {
          connection.rollback();
        }

        return profit;
      } catch (SQLException | RuntimeException e) {
        connection.rollback();
        throw e;
      }
    }
  }
}
