package view;

import dao.AddressBookDAO;
import model.Contact;
import javax.swing.*;
import java.awt.*;

public class ContactForm extends JDialog {
    private static final long serialVersionUID = 1L;
    private final AddressBookDAO dao;
    private final Contact contact; // null if adding new
    private final JTextField nameField = new JTextField(20);
    private final JTextField phoneField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JTextField addressField = new JTextField(20);
    private final JTextArea notesArea = new JTextArea(5, 20);

    public ContactForm(JFrame parent, AddressBookDAO dao, Contact contact) {
        super(parent, "Contact Form", true); // modal
        this.dao = dao;
        this.contact = contact;
        setSize(400, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        createForm();
        createButtons();
        fillFieldsIfEditing();
    }
private void createForm() {
    JPanel formPanel = new JPanel(new GridBagLayout());
    GridBagConstraints gbc = new GridBagConstraints();
    gbc.insets = new Insets(5, 5, 5, 5);
    gbc.fill = GridBagConstraints.HORIZONTAL;
    gbc.weightx = 1.0;

    gbc.gridx = 0;
    gbc.gridy = 0;
    gbc.weightx = 0;
    formPanel.add(new JLabel("Name:"), gbc);
    gbc.gridx = 1;
    gbc.weightx = 1.0;
    formPanel.add(nameField, gbc);

    gbc.gridx = 0;
    gbc.gridy++;
    gbc.weightx = 0;
    formPanel.add(new JLabel("Phone:"), gbc);
    gbc.gridx = 1;
    gbc.weightx = 1.0;
    formPanel.add(phoneField, gbc);

    gbc.gridx = 0;
    gbc.gridy++;
    gbc.weightx = 0;
    formPanel.add(new JLabel("Email:"), gbc);
    gbc.gridx = 1;
    gbc.weightx = 1.0;
    formPanel.add(emailField, gbc);

    gbc.gridx = 0;
    gbc.gridy++;
    gbc.weightx = 0;
    formPanel.add(new JLabel("Address:"), gbc);
    gbc.gridx = 1;
    gbc.weightx = 1.0;
    formPanel.add(addressField, gbc);

    gbc.gridx = 0;
    gbc.gridy++;
    gbc.weightx = 0;
    formPanel.add(new JLabel("Notes:"), gbc);
    gbc.gridx = 1;
    gbc.weightx = 1.0;
    formPanel.add(new JScrollPane(notesArea), gbc);

    add(formPanel, BorderLayout.CENTER);
}

    private void createButtons() {
        JPanel buttonPanel = new JPanel();
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        saveBtn.addActionListener(e -> saveContact());
        cancelBtn.addActionListener(e -> dispose());
        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void fillFieldsIfEditing() {
        if (contact != null) {
            nameField.setText(contact.getName());
            phoneField.setText(contact.getPhone());
            emailField.setText(contact.getEmail());
            addressField.setText(contact.getAddress());
            notesArea.setText(contact.getNotes());
        }
    }

    private void saveContact() {
        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String address = addressField.getText().trim();
        String notes = notesArea.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required.");
            return;
        }
        if (contact == null) {
            // Add new contact
            Contact c = new Contact(0, name, phone, email, address, notes);
            dao.addContact(c);
        } else {
            // Update existing contact
            contact.setName(name);
            contact.setPhone(phone);
            contact.setEmail(email);
            contact.setAddress(address);
            contact.setNotes(notes);
            dao.updateContact(contact);
        }
        ((AddressBookGUI) getParent()).loadTableData(); // refresh table
        dispose(); // close form
    }
}