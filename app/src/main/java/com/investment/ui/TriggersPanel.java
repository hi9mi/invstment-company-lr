package com.investment.ui;

import com.investment.repository.TriggerRepository;
import java.awt.*;
import java.sql.SQLException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class TriggersPanel extends JPanel {

  private final TriggerRepository repository = new TriggerRepository();

  private final JTextField idField = new JTextField("4", 8);

  private final JTextArea resultArea = new JTextArea();

  private final JLabel statusLabel = new JLabel("Выберите проверку");

  @FunctionalInterface
  private interface TestOperation {
    void execute(int id) throws SQLException;
  }

  public TriggersPanel() {
    setLayout(new BorderLayout(10, 10));
    setBorder(new EmptyBorder(15, 15, 15, 15));

    JPanel controls = new JPanel();
    controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));

    JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

    inputPanel.add(new JLabel("ID инвестиции SECURITY:"));
    inputPanel.add(idField);

    JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

    JButton updateButton = new JButton("Изменить комиссию");

    JButton changeTypeButton = new JButton("Изменить тип на DEPOSIT");

    JButton deleteButton = new JButton("Удалить подтип SECURITY");

    buttonsPanel.add(updateButton);
    buttonsPanel.add(changeTypeButton);
    buttonsPanel.add(deleteButton);

    controls.add(inputPanel);
    controls.add(buttonsPanel);

    resultArea.setEditable(false);
    resultArea.setLineWrap(true);
    resultArea.setWrapStyleWord(true);
    resultArea.setMargin(new Insets(10, 10, 10, 10));

    resultArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

    JScrollPane scrollPane = new JScrollPane(resultArea);

    scrollPane.setBorder(
      BorderFactory.createTitledBorder("Результат выполнения")
    );

    add(controls, BorderLayout.NORTH);
    add(scrollPane, BorderLayout.CENTER);
    add(statusLabel, BorderLayout.SOUTH);

    updateButton.addActionListener(e ->
      runTest("Изменение комиссии", repository::updateCommission)
    );

    changeTypeButton.addActionListener(e ->
      runTest("Изменение типа инвестиции", repository::changeInvestmentType)
    );

    deleteButton.addActionListener(e ->
      runTest("Удаление дочерней записи", repository::deleteSecuritySubtype)
    );
  }

  private void runTest(String title, TestOperation operation) {
    resultArea.setText("");

    try {
      int id = Integer.parseInt(idField.getText().trim());

      resultArea.append("Операция: " + title + "\n");
      resultArea.append("ID инвестиции: " + id + "\n\n");

      operation.execute(id);

      resultArea.append("Операция успешно выполнена.\n");

      resultArea.append("Проверка ограничений пройдена.\n");

      resultArea.append("ROLLBACK: изменения отменены.\n");

      statusLabel.setText("Операция разрешена");
    } catch (NumberFormatException e) {
      statusLabel.setText("Некорректный ввод");

      resultArea.append("Введите корректный ID инвестиции.");
    } catch (SQLException e) {
      resultArea.append("Ошибка PostgreSQL:\n\n");

      resultArea.append(e.getMessage());

      resultArea.append("\n\nSQLState: " + e.getSQLState());

      statusLabel.setText("Операция не выполнена");
    }
  }
}
