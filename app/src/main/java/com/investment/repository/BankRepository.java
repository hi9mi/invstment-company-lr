package com.investment.repository;

import com.investment.config.Database;
import java.sql.*;

public class BankRepository {

  public void create(
    int id,
    String name,
    String address,
    String phone
  ) throws SQLException {
    String sql = """
    INSERT INTO bank (id, name, address, phone)
    VALUES (?, ?, ?, ?)
    """;

    try (
      Connection connection = Database.getConnection();
      PreparedStatement statement = connection.prepareStatement(sql)
    ) {
      statement.setInt(1, id);
      statement.setString(2, name);
      statement.setString(3, address);
      statement.setString(4, phone);

      statement.executeUpdate();
    }
  }

  public void update(
    int id,
    String name,
    String address,
    String phone
  ) throws SQLException {
    String sql = """
    UPDATE bank
    SET name = ?, address = ?, phone = ?
    WHERE id = ?
    """;

    try (
      Connection connection = Database.getConnection();
      PreparedStatement statement = connection.prepareStatement(sql)
    ) {
      statement.setString(1, name);
      statement.setString(2, address);
      statement.setString(3, phone);
      statement.setInt(4, id);

      statement.executeUpdate();
    }
  }

  public void delete(int id) throws SQLException {
    String sql = """
    DELETE FROM bank
    WHERE id = ?
    """;

    try (
      Connection connection = Database.getConnection();
      PreparedStatement statement = connection.prepareStatement(sql)
    ) {
      statement.setInt(1, id);

      statement.executeUpdate();
    }
  }
}
