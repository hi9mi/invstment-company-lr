package com.investment.ui;

import com.investment.repository.CrudRepository;
import com.investment.repository.InvestmentCrudRepository;
import com.investment.repository.InvestmentCrudRepository.Kind;
import com.investment.repository.TableRepository;
import java.awt.*;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class TablesPanel extends JPanel {

  private final TableRepository reader = new TableRepository();
  private final CrudRepository writer = new CrudRepository();
  private final InvestmentCrudRepository investments =
    new InvestmentCrudRepository();
  private final JTable table = new JTable();
  private final JComboBox<String> selector = new JComboBox<>(
    TableRepository.TABLES.toArray(String[]::new)
  );
  private final JButton create = new JButton("Добавить");
  private final JButton edit = new JButton("Редактировать");
  private final JButton delete = new JButton("Удалить");
  private final JLabel status = new JLabel("Готово");
  private String loadedTable;

  public TablesPanel() {
    setLayout(new BorderLayout(10, 10));
    setBorder(new EmptyBorder(15, 15, 15, 15));
    JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JButton refresh = new JButton("Обновить");
    toolbar.add(new JLabel("Таблица:"));
    toolbar.add(selector);
    toolbar.add(refresh);
    toolbar.add(create);
    toolbar.add(edit);
    toolbar.add(delete);
    table.setRowHeight(28);
    table.setFillsViewportHeight(true);
    table.setAutoCreateRowSorter(true);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.getTableHeader().setReorderingAllowed(false);
    add(toolbar, BorderLayout.NORTH);
    add(new JScrollPane(table), BorderLayout.CENTER);
    add(status, BorderLayout.SOUTH);
    selector.addActionListener(e -> loadTable());
    refresh.addActionListener(e -> loadTable());
    create.addActionListener(e -> openForm(false));
    edit.addActionListener(e -> openForm(true));
    delete.addActionListener(e -> deleteRow());
    table.getSelectionModel().addListSelectionListener(e -> updateButtons());
    loadTable();
  }

  public void loadTable() {
    String selected = (String) selector.getSelectedItem();
    loadedTable = null;
    updateButtons();
    try {
      table.setModel(reader.findAll(selected));
      loadedTable = selected;
      status.setText(
        "Таблица: " + selected + " | Количество записей: " + table.getRowCount()
      );
    } catch (SQLException e) {
      table.setModel(new DefaultTableModel());
      status.setText("Ошибка загрузки данных");
      showError(e.getMessage());
    } finally {
      updateButtons();
    }
  }

  private void updateButtons() {
    boolean allowed =
      loadedTable != null &&
      (CrudRepository.EDITABLE_TABLES.contains(loadedTable) ||
        InvestmentCrudRepository.TABLES.contains(loadedTable));
    boolean selected = table.getSelectedRow() >= 0;
    create.setEnabled(allowed);
    edit.setEnabled(allowed && selected);
    delete.setEnabled(allowed && selected);
  }

  private int selectedModelRow() {
    if (table.getSelectedRow() < 0) throw new IllegalArgumentException(
      "Выберите запись"
    );
    return table.convertRowIndexToModel(table.getSelectedRow());
  }

  private Object valueAt(int row, String name) {
    for (int i = 0; i < table.getModel().getColumnCount(); i++) {
      if (name.equals(table.getModel().getColumnName(i))) return table
        .getModel()
        .getValueAt(row, i);
    }
    throw new IllegalArgumentException("Столбец не найден: " + name);
  }

  private void openForm(boolean editing) {
    if (loadedTable == null) return;
    if (InvestmentCrudRepository.TABLES.contains(loadedTable)) {
      openInvestmentForm(editing);
      return;
    }
    if (!CrudRepository.EDITABLE_TABLES.contains(loadedTable)) return;
    String name = loadedTable;
    try {
      int row = editing ? selectedModelRow() : -1;
      int id = editing ? ((Number) valueAt(row, "id")).intValue() : 0;
      List<CrudRepository.Column> columns = writer.columns(name);
      JPanel form = new JPanel(new GridLayout(0, 2, 10, 8));
      Map<String, JTextField> fields = new LinkedHashMap<>();
      for (CrudRepository.Column column : columns) {
        String key = column.name();
        JTextField field = new JTextField(24);
        if (editing) {
          Object value = valueAt(row, key);
          field.setText(value == null ? "" : value.toString());
          if (key.equals("id")) field.setEditable(false);
        }
        form.add(new JLabel(key + (column.nullable() ? "" : " *")));
        form.add(field);
        fields.put(key, field);
      }
      JPanel content = new JPanel(new BorderLayout(0, 8));
      content.add(form, BorderLayout.CENTER);
      content.add(
        new JLabel(
          "* обязательное поле; дата: YYYY-MM-DD; пустое необязательное поле: NULL"
        ),
        BorderLayout.SOUTH
      );
      String title = (editing ? "Редактирование: " : "Добавление: ") + name;
      while (
        JOptionPane.showConfirmDialog(
          this,
          content,
          title,
          JOptionPane.OK_CANCEL_OPTION,
          JOptionPane.PLAIN_MESSAGE
        ) == JOptionPane.OK_OPTION
      ) {
        Map<String, String> values = new LinkedHashMap<>();
        fields.forEach((key, field) -> values.put(key, field.getText()));
        try {
          if (editing) writer.update(name, id, values);
          else writer.create(name, values);
          loadTable();
          return;
        } catch (SQLException | IllegalArgumentException e) {
          showError(e.getMessage());
        }
      }
    } catch (SQLException | IllegalArgumentException e) {
      showError(e.getMessage());
    }
  }

  private void deleteRow() {
    if (loadedTable == null) return;
    if (InvestmentCrudRepository.TABLES.contains(loadedTable)) {
      deleteInvestment();
      return;
    }
    if (!CrudRepository.EDITABLE_TABLES.contains(loadedTable)) return;
    try {
      int id = ((Number) valueAt(selectedModelRow(), "id")).intValue();
      int answer = JOptionPane.showConfirmDialog(
        this,
        "Удалить запись " + loadedTable + " с ID " + id + "?",
        "Подтверждение удаления",
        JOptionPane.YES_NO_OPTION
      );
      if (answer != JOptionPane.YES_OPTION) return;
      writer.delete(loadedTable, id);
      loadTable();
    } catch (SQLException | IllegalArgumentException e) {
      showError(e.getMessage());
    }
  }

  private Kind kindForTable(String name) {
    return switch (name) {
      case "security_investment" -> Kind.SECURITY;
      case "deposit_investment" -> Kind.DEPOSIT;
      default -> null;
    };
  }

  private void requireKind(Kind expected, Kind actual) throws SQLException {
    if (expected != null && expected != actual) {
      throw new SQLException("Тип инвестиции изменился. Обновите таблицу.");
    }
  }

  private void openInvestmentForm(boolean editing) {
    try {
      Kind kind = kindForTable(loadedTable);
      int id = editing
        ? ((Number) valueAt(selectedModelRow(), "id")).intValue()
        : 0;
      Map<String, String> initial = Map.of();
      if (editing) {
        InvestmentCrudRepository.Entry entry = investments.find(id);
        requireKind(kind, entry.kind());
        kind = entry.kind();
        initial = entry.values();
      } else if (kind == null) {
        kind = (Kind) JOptionPane.showInputDialog(
          this,
          "Тип инвестиции:",
          "Добавление инвестиции",
          JOptionPane.PLAIN_MESSAGE,
          null,
          Kind.values(),
          Kind.SECURITY
        );
        if (kind == null) return;
      }

      JPanel form = new JPanel(new GridLayout(0, 2, 10, 6));
      Map<String, JTextField> fields = new LinkedHashMap<>();
      form.add(new JLabel("investment_type"));
      form.add(new JLabel(kind.name()));
      for (InvestmentCrudRepository.Field f : InvestmentCrudRepository.fields(
        kind
      )) {
        JTextField field = new JTextField(24);
        if (editing) {
          field.setText(initial.get(f.name()));
          if (f.name().equals("id")) field.setEditable(false);
        }
        form.add(new JLabel(f.name() + (f.required() ? " *" : "")));
        form.add(field);
        fields.put(f.name(), field);
      }
      JPanel content = new JPanel(new BorderLayout(0, 8));
      content.add(form, BorderLayout.CENTER);
      content.add(
        new JLabel(
          "* обязательное поле; дата: YYYY-MM-DD; пустое необязательное поле: NULL"
        ),
        BorderLayout.SOUTH
      );
      String title =
        (editing ? "Редактирование" : "Добавление") + " инвестиции: " + kind;
      while (
        JOptionPane.showConfirmDialog(
          this,
          content,
          title,
          JOptionPane.OK_CANCEL_OPTION,
          JOptionPane.PLAIN_MESSAGE
        ) == JOptionPane.OK_OPTION
      ) {
        Map<String, String> values = new LinkedHashMap<>();
        fields.forEach((key, field) -> values.put(key, field.getText()));
        try {
          if (editing) investments.update(id, kind, values);
          else investments.create(kind, values);
          loadTable();
          return;
        } catch (SQLException | IllegalArgumentException e) {
          showError(e.getMessage());
        }
      }
    } catch (SQLException | IllegalArgumentException e) {
      showError(e.getMessage());
    }
  }

  private void deleteInvestment() {
    try {
      int id = ((Number) valueAt(selectedModelRow(), "id")).intValue();
      Kind kind = investments.find(id).kind();
      requireKind(kindForTable(loadedTable), kind);
      int answer = JOptionPane.showConfirmDialog(
        this,
        "Удалить всю инвестицию " +
          id +
          " (" +
          kind +
          ") вместе с дочерней записью?",
        "Каскадное удаление",
        JOptionPane.YES_NO_OPTION
      );
      if (answer != JOptionPane.YES_OPTION) return;
      investments.delete(id, kind);
      loadTable();
    } catch (SQLException | IllegalArgumentException e) {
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
