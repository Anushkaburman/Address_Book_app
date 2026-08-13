package view;

import dao.AddressBookDAO;
import model.Contact;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AddressBookGUI extends JFrame {
    private static final long serialVersionUID = 1L;
    private final AddressBookDAO dao;
    private final JTable table;
    private final DefaultTableModel tableModel;
    private final JTextField searchField;

    public AddressBookGUI(AddressBookDAO dao) {
        this.dao = dao;
        dao.createTable(); // ensure table exists
        // Table setup
        tableModel = new DefaultTableModel(
                new Object[] { "ID", "Name", "Phone", "Email", "Address",
                        "Notes" },
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read-only
            }
        };
        table = new JTable(tableModel);
        searchField = new JTextField(20);
        initialize();
        loadTableData();
    }

    private void initialize() {
        setTitle("Address Book");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        // Table in scroll pane

        add(new JScrollPane(table), BorderLayout.CENTER);
        // Top panel: search + refresh
        JPanel topPanel = new JPanel();
        JButton searchBtn = new JButton("Search");
        JButton refreshBtn = new JButton("Refresh");
        topPanel.add(searchField);
        topPanel.add(searchBtn);
        topPanel.add(refreshBtn);
        add(topPanel, BorderLayout.NORTH);
        // Bottom panel: add, edit, delete
        JPanel bottomPanel = new JPanel();
        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete");
        bottomPanel.add(addBtn);
        bottomPanel.add(editBtn);
        bottomPanel.add(deleteBtn);
        add(bottomPanel, BorderLayout.SOUTH);
        // Button actions with correct 'AddressBookGUI.this'
        addBtn.addActionListener(e -> {
            ContactForm form = new ContactForm(AddressBookGUI.this, dao,
                    null);
            form.setVisible(true);
        });
        editBtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                Contact c = new Contact(
                        (int) tableModel.getValueAt(selectedRow, 0),
                        (String) tableModel.getValueAt(selectedRow, 1),
                        (String) tableModel.getValueAt(selectedRow, 2),
                        (String) tableModel.getValueAt(selectedRow, 3),
                        (String) tableModel.getValueAt(selectedRow, 4),
                        (String) tableModel.getValueAt(selectedRow, 5));
                ContactForm form = new ContactForm(AddressBookGUI.this, dao,
                        c);
                form.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(AddressBookGUI.this, "Please select a contact to edit.");
            }
        });
        deleteBtn.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow >= 0) {
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                int confirm = JOptionPane.showConfirmDialog(AddressBookGUI.this, "Are you sure?", "Confirm Delete",
                        JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    dao.deleteContact(id);
                    loadTableData();
                }
            } else {
                JOptionPane.showMessageDialog(AddressBookGUI.this, "Please select a contact to delete.");
            }
        });
        searchBtn.addActionListener(e -> {
            String keyword = searchField.getText();
            List<Contact> results = dao.searchContacts(keyword);
            tableModel.setRowCount(0);
            for (Contact c : results) {
                tableModel.addRow(new Object[] {
                        c.getId(), c.getName(), c.getPhone(), c.getEmail(),
                        c.getAddress(), c.getNotes()
                });
            }
        });
        refreshBtn.addActionListener(e -> loadTableData());
    }

    public void loadTableData() {
        tableModel.setRowCount(0); // clear table
        List<Contact> contacts = dao.getAllContacts();
        for (Contact c : contacts) {
            tableModel.addRow(new Object[] {
                    c.getId(), c.getName(), c.getPhone(), c.getEmail(),
                    c.getAddress(), c.getNotes()
            });
        }
    }
}