package com.investment.ui;

import java.awt.Dimension;
import javax.swing.*;

public class MainFrame extends JFrame {

  public MainFrame() {
    setTitle("Investment Company");
    setSize(1100, 650);
    setMinimumSize(new Dimension(800, 450));
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setLocationRelativeTo(null);
    JTabbedPane tabs = new JTabbedPane();
    TablesPanel tablesPanel = new TablesPanel();
    tabs.addTab("Таблицы", tablesPanel);
    tabs.addTab("Запросы", new QueriesPanel());
    tabs.addTab("Инвестиции", new InvestmentsPanel());
    tabs.addTab("Триггеры", new TriggersPanel());
    tabs.addChangeListener(e -> {
      if (tabs.getSelectedComponent() == tablesPanel) tablesPanel.loadTable();
    });
    add(tabs);
  }
}
