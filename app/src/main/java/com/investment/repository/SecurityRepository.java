package com.investment.repository;

import com.investment.config.Database;
import java.math.BigDecimal;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class SecurityRepository {

  public DefaultTableModel findByFilters(
    BigDecimal minYield,
    String rating
  ) throws SQLException {
    String sql = """
    SELECT
        s.id,
        s.name,
        st.name AS security_type,
        s.rating,
        s.annual_yield,
        s.min_transaction_amount
    FROM security AS s
    JOIN security_type AS st
        ON s.security_type_id = st.id
    WHERE s.annual_yield >= ?
        AND (? = 'ALL' OR s.rating = ?)
    ORDER BY s.annual_yield DESC
    """;

    try (
      Connection connection = Database.getConnection();
      PreparedStatement statement = connection.prepareStatement(sql)
    ) {
      statement.setBigDecimal(1, minYield);
      statement.setString(2, rating);
      statement.setString(3, rating);

      try (ResultSet result = statement.executeQuery()) {
        DefaultTableModel model = new DefaultTableModel(
          new String[] {
            "ID",
            "Название",
            "Тип",
            "Рейтинг",
            "Доходность, %",
            "Мин. сумма сделки",
          },
          0
        ) {
          @Override
          public boolean isCellEditable(int row, int column) {
            return false;
          }
        };

        while (result.next()) {
          model.addRow(new Object[] {
            result.getInt("id"),
            result.getString("name"),
            result.getString("security_type"),
            result.getString("rating"),
            result.getBigDecimal("annual_yield"),
            result.getBigDecimal("min_transaction_amount"),
          });
        }

        return model;
      }
    }
  }
}
