package com.investment.ui;

import java.awt.*;
import javax.swing.*;

public class BankDialog extends JPanel {

  private final JTextField idField = new JTextField();
  private final JTextField nameField = new JTextField();
  private final JTextField addressField = new JTextField();
  private final JTextField phoneField = new JTextField();

  public BankDialog() {
    setLayout(new GridLayout(4, 2, 10, 10));
    setPreferredSize(new Dimension(450, 140));

    add(new JLabel("Идентификатор:"));
    add(idField);

    add(new JLabel("Название:"));
    add(nameField);

    add(new JLabel("Адрес:"));
    add(addressField);

    add(new JLabel("Телефон:"));
    add(phoneField);
  }

  public void setValues(int id, String name, String address, String phone) {
    idField.setText(String.valueOf(id));
    idField.setEditable(false);

    nameField.setText(name);
    addressField.setText(address);
    phoneField.setText(phone);
  }

  public int getId() {
    return Integer.parseInt(idField.getText().trim());
  }

  public String getNameValue() {
    return nameField.getText().trim();
  }

  public String getAddressValue() {
    return addressField.getText().trim();
  }

  public String getPhoneValue() {
    return phoneField.getText().trim();
  }

  public boolean isValidInput() {
    try {
      return (
        getId() > 0 &&
        !getNameValue().isBlank() &&
        !getAddressValue().isBlank() &&
        !getPhoneValue().isBlank()
      );
    } catch (NumberFormatException e) {
      return false;
    }
  }
}
