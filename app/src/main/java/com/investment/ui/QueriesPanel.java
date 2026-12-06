package com.investment.ui;

import com.investment.repository.SecurityRepository;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class QueriesPanel extends JPanel {

  private final SecurityRepository repository = new SecurityRepository();

  private final JTextField minYieldField = new JTextField("10", 8);

  private final JComboBox<String> ratingSelector = new JComboBox<>(
    new String[] { "ALL", "AAA", "AA+", "AA", "A+", "A", "BBB" }
  );

  private final JTable table = new JTable();

  private final JLabel statusLabel = new JLabel("Введите параметры запроса");

  public QueriesPanel() {
    setLayout(new BorderLayout(10, 10));
    setBorder(new EmptyBorder(15, 15, 15, 15));

    JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));

    JButton searchButton = new JButton("Выполнить запрос");

    toolbar.add(new JLabel("Мин. доходность, %:"));
    toolbar.add(minYieldField);

    toolbar.add(new JLabel("Рейтинг:"));
    toolbar.add(ratingSelector);

    toolbar.add(searchButton);

    table.setRowHeight(28);
    table.setFillsViewportHeight(true);
    table.setAutoCreateRowSorter(true);

    add(toolbar, BorderLayout.NORTH);
    add(new JScrollPane(table), BorderLayout.CENTER);
    add(statusLabel, BorderLayout.SOUTH);

    searchButton.addActionListener(e -> executeQuery());
    minYieldField.addActionListener(e -> executeQuery());
  }

  private void executeQuery() {
    try {
      BigDecimal minYield = new BigDecimal(
        minYieldField.getText().trim().replace(',', '.')
      );

      String rating = (String) ratingSelector.getSelectedItem();

      table.setModel(repository.findByFilters(minYield, rating));

      statusLabel.setText("Найдено записей: " + table.getRowCount());
    } catch (NumberFormatException e) {
      showError("Введите корректное значение доходности");
    } catch (SQLException e) {
      showError(e.getMessage());
    }
  }

  private void showError(String message) {
    JOptionPane.showMessageDialog(
      this,
      message,
      "Ошибка",
      JOptionPane.ERROR_MESSAGE
    );
  }
}
