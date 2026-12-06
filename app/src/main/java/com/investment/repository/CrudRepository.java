package com.investment.repository;

import com.investment.config.Database;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class CrudRepository {

  public static final Set<String> EDITABLE_TABLES = Set.of(
    "ownership_type",
    "client",
    "contract",
    "security_type",
    "security",
    "security_quote",
    "bank"
  );

  public record Column(String name, int type, boolean nullable) {}

  public List<Column> columns(String table) throws SQLException {
    checkTable(table);
    try (
      Connection connection = Database.getConnection();
      PreparedStatement statement = connection.prepareStatement(
        "SELECT * FROM public." + table + " WHERE FALSE"
      );
      ResultSet result = statement.executeQuery()
    ) {
      ResultSetMetaData meta = result.getMetaData();
      List<Column> columns = new ArrayList<>();
      for (int i = 1; i <= meta.getColumnCount(); i++) {
        columns.add(
          new Column(
            meta.getColumnName(i),
            meta.getColumnType(i),
            meta.isNullable(i) == ResultSetMetaData.columnNullable
          )
        );
      }
      return List.copyOf(columns);
    }
  }

  public void create(
    String table,
    Map<String, String> values
  ) throws SQLException {
    List<Column> columns = columns(table);
    String names = columns
      .stream()
      .map(c -> quote(c.name()))
      .collect(Collectors.joining(", "));
    String placeholders = String.join(
      ", ",
      Collections.nCopies(columns.size(), "?")
    );
    String sql =
      "INSERT INTO public." +
      table +
      " (" +
      names +
      ") VALUES (" +
      placeholders +
      ")";
    try (
      Connection connection = Database.getConnection();
      PreparedStatement statement = connection.prepareStatement(sql)
    ) {
      bindValues(statement, columns, values);
      requireOne(statement.executeUpdate());
    }
  }

  public void update(
    String table,
    int id,
    Map<String, String> values
  ) throws SQLException {
    List<Column> columns = columns(table)
      .stream()
      .filter(c -> !c.name().equals("id"))
      .toList();
    String assignments = columns
      .stream()
      .map(c -> quote(c.name()) + " = ?")
      .collect(Collectors.joining(", "));
    String sql =
      "UPDATE public." + table + " SET " + assignments + " WHERE id = ?";
    try (
      Connection connection = Database.getConnection();
      PreparedStatement statement = connection.prepareStatement(sql)
    ) {
      bindValues(statement, columns, values);
      statement.setInt(columns.size() + 1, id);
      requireOne(statement.executeUpdate());
    }
  }

  public void delete(String table, int id) throws SQLException {
    checkTable(table);
    try (
      Connection connection = Database.getConnection();
      PreparedStatement statement = connection.prepareStatement(
        "DELETE FROM public." + table + " WHERE id = ?"
      )
    ) {
      statement.setInt(1, id);
      requireOne(statement.executeUpdate());
    }
  }

  private static void bindValues(
    PreparedStatement statement,
    List<Column> columns,
    Map<String, String> values
  ) throws SQLException {
    for (int i = 0; i < columns.size(); i++) {
      Column column = columns.get(i);
      String raw = values.get(column.name());
      String value = raw == null ? "" : raw.trim();
      int index = i + 1;
      if (value.isEmpty()) {
        if (!column.nullable()) {
          throw new IllegalArgumentException("Заполните поле " + column.name());
        }
        statement.setNull(index, column.type());
        continue;
      }
      try {
        switch (column.type()) {
          case Types.INTEGER, Types.SMALLINT, Types.TINYINT -> {
            int number = Integer.parseInt(value);
            if (column.name().equals("id") && number <= 0) {
              throw new IllegalArgumentException(
                "ID должен быть положительным"
              );
            }
            statement.setInt(index, number);
          }
          case Types.BIGINT -> statement.setLong(index, Long.parseLong(value));
          case Types.NUMERIC, Types.DECIMAL -> statement.setBigDecimal(
            index,
            new BigDecimal(value.replace(',', '.'))
          );
          case Types.DATE -> statement.setObject(index, LocalDate.parse(value));
          case
            Types.VARCHAR,
            Types.CHAR,
            Types.LONGVARCHAR -> statement.setString(index, value);
          default -> throw new IllegalArgumentException(
            "Неподдерживаемый тип поля"
          );
        }
      } catch (RuntimeException e) {
        throw new IllegalArgumentException(
          "Некорректное значение поля " + column.name(),
          e
        );
      }
    }
  }

  private static String quote(String identifier) {
    return "\"" + identifier.replace("\"", "\"\"") + "\"";
  }

  private static void checkTable(String table) {
    if (!EDITABLE_TABLES.contains(table)) {
      throw new IllegalArgumentException(
        "Изменение этой таблицы пока недоступно"
      );
    }
  }

  private static void requireOne(int count) throws SQLException {
    if (count != 1) throw new SQLException(
      "Запись не найдена или была изменена"
    );
  }
}
