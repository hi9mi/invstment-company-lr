package com.investment.ui;

import com.investment.repository.InvestmentRepository;
import com.investment.repository.InvestmentRepository.Profit;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class InvestmentsPanel extends JPanel {

  private final InvestmentRepository repository = new InvestmentRepository();

  private final JTextField idField = new JTextField("1", 8);

  private final JTextField saleDateField = new JTextField("2026-10-01", 12);

  private final JTextField salePriceField = new JTextField("10450.00", 12);

  private final JCheckBox saveChangesCheckbox = new JCheckBox(
    "Сохранить изменения",
    false
  );

  private final JLabel grossProfitLabel = new JLabel("—");
  private final JLabel companyProfitLabel = new JLabel("—");
  private final JLabel clientProfitLabel = new JLabel("—");

  private final JLabel statusLabel = new JLabel("Выберите операцию");

  public InvestmentsPanel() {
    setLayout(new BorderLayout(10, 10));
    setBorder(new EmptyBorder(15, 15, 15, 15));

    JPanel controls = new JPanel();
    controls.setLayout(new BoxLayout(controls, BoxLayout.Y_AXIS));

    JPanel profitPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

    profitPanel.setBorder(BorderFactory.createTitledBorder("Расчёт прибыли"));

    JButton calculateButton = new JButton("Рассчитать прибыль");

    profitPanel.add(new JLabel("ID инвестиции:"));
    profitPanel.add(idField);
    profitPanel.add(calculateButton);

    JPanel closePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

    closePanel.setBorder(
      BorderFactory.createTitledBorder("Завершение инвестиции")
    );

    JButton closeButton = new JButton("Завершить инвестицию");

    closePanel.add(new JLabel("Дата продажи:"));
    closePanel.add(saleDateField);
    closePanel.add(new JLabel("Цена продажи:"));
    closePanel.add(salePriceField);
    closePanel.add(saveChangesCheckbox);
    closePanel.add(closeButton);

    JPanel resultPanel = new JPanel(new GridLayout(3, 2, 10, 10));

    resultPanel.setBorder(BorderFactory.createTitledBorder("Результат"));

    resultPanel.add(new JLabel("Общая прибыль:"));
    resultPanel.add(grossProfitLabel);

    resultPanel.add(new JLabel("Прибыль компании:"));
    resultPanel.add(companyProfitLabel);

    resultPanel.add(new JLabel("Прибыль клиента:"));
    resultPanel.add(clientProfitLabel);

    controls.add(profitPanel);
    controls.add(closePanel);
    controls.add(resultPanel);

    add(controls, BorderLayout.NORTH);
    add(statusLabel, BorderLayout.SOUTH);

    calculateButton.addActionListener(e -> calculateProfit());
    closeButton.addActionListener(e -> closeInvestment());
  }

  private void calculateProfit() {
    try {
      int id = Integer.parseInt(idField.getText().trim());

      Profit profit = repository.calculateProfit(id);

      showProfit(profit);

      statusLabel.setText("Прибыль инвестиции " + id + " рассчитана");
    } catch (NumberFormatException e) {
      showError("Введите корректный ID инвестиции");
    } catch (SQLException e) {
      showError(e.getMessage());
    }
  }

  private void closeInvestment() {
    try {
      int id = Integer.parseInt(idField.getText().trim());

      LocalDate saleDate = LocalDate.parse(saleDateField.getText().trim());

      BigDecimal salePrice = new BigDecimal(
        salePriceField.getText().trim().replace(',', '.')
      );

      boolean saveChanges = saveChangesCheckbox.isSelected();

      if (saveChanges) {
        int result = JOptionPane.showConfirmDialog(
          this,
          "Сохранить завершение инвестиции " + id + "?",
          "Подтверждение",
          JOptionPane.YES_NO_OPTION
        );

        if (result != JOptionPane.YES_OPTION) {
          return;
        }
      }

      Profit profit = repository.closeInvestment(
        id,
        saleDate,
        salePrice,
        saveChanges
      );

      showProfit(profit);

      statusLabel.setText(
        saveChanges
          ? "Инвестиция завершена. Изменения сохранены."
          : "Процедура выполнена. Изменения отменены."
      );
    } catch (NumberFormatException e) {
      showError("Проверьте ID и цену продажи");
    } catch (DateTimeParseException e) {
      showError("Введите дату в формате YYYY-MM-DD");
    } catch (SQLException e) {
      showError(e.getMessage());
    }
  }

  private void showProfit(Profit profit) {
    grossProfitLabel.setText(profit.grossProfit().toPlainString() + " ₸");

    companyProfitLabel.setText(profit.companyProfit().toPlainString() + " ₸");

    clientProfitLabel.setText(profit.clientProfit().toPlainString() + " ₸");
  }

  private void showError(String message) {
    grossProfitLabel.setText("—");
    companyProfitLabel.setText("—");
    clientProfitLabel.setText("—");

    statusLabel.setText("Операция не выполнена");

    JOptionPane.showMessageDialog(
      this,
      message,
      "Ошибка",
      JOptionPane.ERROR_MESSAGE
    );
  }
}
