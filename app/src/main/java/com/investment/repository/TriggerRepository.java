package com.investment.repository;

import com.investment.config.Database;
import java.sql.*;

public class TriggerRepository {

  public void updateCommission(int id) throws SQLException {
    executeTest(
      """
      UPDATE investment
      SET commission_rate = 15.00
      WHERE id = ?
      """,
      id
    );
  }

  public void changeInvestmentType(int id) throws SQLException {
    executeTest(
      """
      UPDATE investment
      SET investment_type = 'DEPOSIT'
      WHERE id = ?
      """,
      id
    );
  }

  public void deleteSecuritySubtype(int id) throws SQLException {
    executeTest(
      """
      DELETE FROM security_investment
      WHERE id = ?
      """,
      id
    );
  }

  private void executeTest(String sql, int id) throws SQLException {
    try (Connection connection = Database.getConnection()) {
      connection.setAutoCommit(false);

      try {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
          statement.setInt(1, id);

          int affectedRows = statement.executeUpdate();

          if (affectedRows == 0) {
            throw new SQLException("Запись не найдена");
          }
        }

        try (Statement statement = connection.createStatement()) {
          statement.execute("SET CONSTRAINTS ALL IMMEDIATE");
        }
      } finally {
        connection.rollback();
      }
    }
  }
}
