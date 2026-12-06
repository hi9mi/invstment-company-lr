package com.investment.repository;

import com.investment.config.Database;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.*;

public class InvestmentCrudRepository {

  public static final Set<String> TABLES = Set.of(
    "investment",
    "security_investment",
    "deposit_investment"
  );

  public enum Kind {
    SECURITY,
    DEPOSIT,
  }

  public record Field(String name, boolean required) {}

  public static List<Field> fields(Kind kind) {
    List<Field> fields = new ArrayList<>(
      List.of(
        new Field("id", true),
        new Field("amount", true),
        new Field("start_date", true),
        new Field("end_date", false),
        new Field("commission_rate", true),
        new Field("contract_id", true)
      )
    );
    if (kind == Kind.SECURITY) {
      fields.addAll(
        List.of(
          new Field("quantity", true),
          new Field("purchase_price", true),
          new Field("sale_price", false),
          new Field("security_id", true)
        )
      );
    } else {
      fields.addAll(
        List.of(
          new Field("interest_rate", true),
          new Field("maturity_date", true),
          new Field("bank_id", true)
        )
      );
    }
    return List.copyOf(fields);
  }

  public record Entry(Kind kind, Map<String, String> values) {}

  public Entry find(int id) throws SQLException {
    String sql = """
    SELECT i.*, si.quantity, si.purchase_price, si.sale_price, si.security_id,
           di.interest_rate, di.maturity_date, di.bank_id
    FROM public.investment i
    LEFT JOIN public.security_investment si ON si.id = i.id
    LEFT JOIN public.deposit_investment di ON di.id = i.id
    WHERE i.id = ?
    """;
    try (
      Connection c = Database.getConnection();
      PreparedStatement s = c.prepareStatement(sql)
    ) {
      s.setInt(1, id);
      try (ResultSet r = s.executeQuery()) {
        if (!r.next()) throw new SQLException("Инвестиция не найдена");
        Kind kind = Kind.valueOf(r.getString("investment_type"));
        Map<String, String> values = new LinkedHashMap<>();
        for (Field f : fields(kind))
          values.put(f.name(), r.getString(f.name()));
        return new Entry(kind, Collections.unmodifiableMap(values));
      }
    }
  }

  public void create(
    Kind kind,
    Map<String, String> values
  ) throws SQLException {
    int id = positiveInt(values, "id");
    transaction(c -> {
      try (
        PreparedStatement s = c.prepareStatement(
          """
          INSERT INTO public.investment
              (amount, start_date, end_date, commission_rate, contract_id, investment_type, id)
          VALUES (?, ?, ?, ?, ?, ?, ?)
          """
        )
      ) {
        bindParent(s, values);
        s.setString(6, kind.name());
        s.setInt(7, id);
        requireOne(s.executeUpdate());
      }
      writeSubtype(c, kind, id, values, false);
    });
  }

  public void update(
    int id,
    Kind kind,
    Map<String, String> values
  ) throws SQLException {
    transaction(c -> {
      try (
        PreparedStatement s = c.prepareStatement(
          """
          UPDATE public.investment
          SET amount = ?, start_date = ?, end_date = ?, commission_rate = ?, contract_id = ?
          WHERE id = ? AND investment_type = ?
          """
        )
      ) {
        bindParent(s, values);
        s.setInt(6, id);
        s.setString(7, kind.name());
        requireOne(s.executeUpdate());
      }
      writeSubtype(c, kind, id, values, true);
    });
  }

  public void delete(int id, Kind kind) throws SQLException {
    transaction(c -> {
      try (
        PreparedStatement s = c.prepareStatement(
          "DELETE FROM public.investment WHERE id = ? AND investment_type = ?"
        )
      ) {
        s.setInt(1, id);
        s.setString(2, kind.name());
        requireOne(s.executeUpdate());
      }
    });
  }

  private static void bindParent(
    PreparedStatement s,
    Map<String, String> v
  ) throws SQLException {
    s.setBigDecimal(1, decimal(v, "amount"));
    s.setObject(2, date(v, "start_date"));
    bindDate(s, 3, optional(v, "end_date"));
    s.setBigDecimal(4, decimal(v, "commission_rate"));
    s.setInt(5, positiveInt(v, "contract_id"));
  }

  private static void writeSubtype(
    Connection c,
    Kind kind,
    int id,
    Map<String, String> v,
    boolean editing
  ) throws SQLException {
    if (kind == Kind.SECURITY) {
      String sql = editing
        ? """
          UPDATE public.security_investment
          SET quantity = ?, purchase_price = ?, sale_price = ?, security_id = ? WHERE id = ?
          """
        : """
          INSERT INTO public.security_investment (quantity, purchase_price, sale_price, security_id, id)
          VALUES (?, ?, ?, ?, ?)
          """;
      try (PreparedStatement s = c.prepareStatement(sql)) {
        s.setInt(1, positiveInt(v, "quantity"));
        s.setBigDecimal(2, decimal(v, "purchase_price"));
        String price = optional(v, "sale_price");
        if (price == null) s.setNull(3, Types.NUMERIC);
        else s.setBigDecimal(3, decimal(v, "sale_price"));
        s.setInt(4, positiveInt(v, "security_id"));
        s.setInt(5, id);
        requireOne(s.executeUpdate());
      }
    } else {
      String sql = editing
        ? """
          UPDATE public.deposit_investment
          SET interest_rate = ?, maturity_date = ?, bank_id = ? WHERE id = ?
          """
        : """
          INSERT INTO public.deposit_investment (interest_rate, maturity_date, bank_id, id)
          VALUES (?, ?, ?, ?)
          """;
      try (PreparedStatement s = c.prepareStatement(sql)) {
        s.setBigDecimal(1, decimal(v, "interest_rate"));
        s.setObject(2, date(v, "maturity_date"));
        s.setInt(3, positiveInt(v, "bank_id"));
        s.setInt(4, id);
        requireOne(s.executeUpdate());
      }
    }
  }

  @FunctionalInterface
  private interface Work {
    void run(Connection c) throws SQLException;
  }

  private static void transaction(Work work) throws SQLException {
    try (Connection c = Database.getConnection()) {
      c.setAutoCommit(false);
      try {
        work.run(c);
        try (Statement s = c.createStatement()) {
          s.execute("SET CONSTRAINTS ALL IMMEDIATE");
        }
        c.commit();
      } catch (SQLException | RuntimeException e) {
        try {
          c.rollback();
        } catch (SQLException rollback) {
          e.addSuppressed(rollback);
        }
        throw e;
      }
    }
  }

  private static void requireOne(int n) throws SQLException {
    if (n != 1) throw new SQLException("Запись не найдена или тип изменился");
  }

  private static String optional(Map<String, String> v, String key) {
    String raw = v.get(key);
    return raw == null || raw.isBlank() ? null : raw.trim();
  }

  private static String required(Map<String, String> v, String key) {
    String raw = optional(v, key);
    if (raw == null) throw new IllegalArgumentException(
      "Заполните поле " + key
    );
    return raw;
  }

  private static int positiveInt(Map<String, String> v, String key) {
    try {
      int n = Integer.parseInt(required(v, key));
      if (n <= 0) throw new NumberFormatException();
      return n;
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException(
        "Положительное целое число: " + key,
        e
      );
    }
  }

  private static BigDecimal decimal(Map<String, String> v, String key) {
    try {
      return new BigDecimal(required(v, key).replace(',', '.'));
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException("Некорректное число: " + key, e);
    }
  }

  private static LocalDate date(Map<String, String> v, String key) {
    try {
      return LocalDate.parse(required(v, key));
    } catch (java.time.format.DateTimeParseException e) {
      throw new IllegalArgumentException("Дата YYYY-MM-DD: " + key, e);
    }
  }

  private static void bindDate(
    PreparedStatement s,
    int index,
    String value
  ) throws SQLException {
    if (value == null) s.setNull(index, Types.DATE);
    else {
      try {
        s.setObject(index, LocalDate.parse(value));
      } catch (java.time.format.DateTimeParseException e) {
        throw new IllegalArgumentException("Дата YYYY-MM-DD: end_date", e);
      }
    }
  }
}
