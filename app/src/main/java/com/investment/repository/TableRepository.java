package com.investment.repository;

import com.investment.config.Database;
import java.sql.*;
import java.util.List;
import javax.swing.table.DefaultTableModel;

public class TableRepository {

  public static final List<String> TABLES = List.of(
    "ownership_type",
    "client",
    "contract",
    "security_type",
    "security",
    "security_quote",
    "bank",
    "investment",
    "security_investment",
    "deposit_investment"
  );

  public DefaultTableModel findAll(String tableName) throws SQLException {
    if (!TABLES.contains(tableName)) {
      throw new IllegalArgumentException("Unknown table: " + tableName);
    }

    String sql = "SELECT * FROM " + tableName + " ORDER BY id";

    try (
      Connection connection = Database.getConnection();
      PreparedStatement statement = connection.prepareStatement(sql);
      ResultSet result = statement.executeQuery()
    ) {
      ResultSetMetaData metadata = result.getMetaData();
      int columnCount = metadata.getColumnCount();

      DefaultTableModel model = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
          return false;
        }
      };

      for (int i = 1; i <= columnCount; i++) {
        model.addColumn(metadata.getColumnLabel(i));
      }

      while (result.next()) {
        Object[] row = new Object[columnCount];

        for (int i = 0; i < columnCount; i++) {
          row[i] = result.getObject(i + 1);
        }

        model.addRow(row);
      }

      return model;
    }
  }
}
