package com.bank.view;

import java.awt.*;
import java.awt.event.*;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.util.Collection;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import com.bank.model.*;
import com.bank.service.BankService;

public class DashboardPanel extends JPanel implements ActionListener, DocumentListener {
    // Folder holding Bank_Customer.csv, Bank_Employee.csv and Bank_Account.csv. Change to your own folder.
    private static final String DATA_FOLDER = "D:\\BANK\\BankGUI\\Bank\\data";

    private BankService bank;

    // Toolbar
    private JTextField txtSearch;
    private JComboBox<String> cmbFilterType;
    private JButton btnLoadCsv;

    // Tables
    private DefaultTableModel peopleModel;
    private DefaultTableModel accountModel;
    JTable tblPeople;
    JTable tblAccounts;

    // Summary strip
    private JLabel lblTotalPeople;
    private JLabel lblTotalAccounts;
    private JLabel lblTotalDeposits;

    // Index 0 = All, 1-3 filter the people table, 4-6 filter the accounts table
    private String[] filterItems = {"All", "Customers", "Bankers", "Managers", "Savings", "Checking", "Credit"};

    public DashboardPanel(BankService bank) {
        this.bank = bank;
        setLayout(new BorderLayout());

        // ---------- Toolbar ----------
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        txtSearch = new JTextField(18);
        txtSearch.getDocument().addDocumentListener(this);
        cmbFilterType = new JComboBox<String>(filterItems);
        cmbFilterType.addActionListener(this);
        btnLoadCsv = new JButton("Load CSV");
        btnLoadCsv.addActionListener(this);

        toolbar.add(new JLabel("Search:"));
        toolbar.add(txtSearch);
        toolbar.add(new JLabel("Filter:"));
        toolbar.add(cmbFilterType);
        toolbar.add(btnLoadCsv);
        add(toolbar, BorderLayout.NORTH);

        // ---------- Tables ----------
        String[] peopleCols = {"ID", "Name", "Role", "Salary / Dedicated Banker", "Details"};
        peopleModel = new DefaultTableModel(peopleCols, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tblPeople = new JTable(peopleModel);
        int[] peopleWidths = {60, 170, 80, 170, 330};
        for (int i = 0; i < peopleWidths.length; i++) {
            tblPeople.getColumnModel().getColumn(i).setPreferredWidth(peopleWidths[i]);
        }

        String[] accountCols = {"Account ID", "Account Type", "Owner", "Balance", "Rate / Limit"};
        accountModel = new DefaultTableModel(accountCols, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tblAccounts = new JTable(accountModel);
        int[] accountWidths = {80, 100, 200, 110, 300};
        for (int i = 0; i < accountWidths.length; i++) {
            tblAccounts.getColumnModel().getColumn(i).setPreferredWidth(accountWidths[i]);
        }

        JScrollPane peopleScroll = new JScrollPane(tblPeople);
        peopleScroll.setBorder(BorderFactory.createTitledBorder("People"));
        JScrollPane accountScroll = new JScrollPane(tblAccounts);
        accountScroll.setBorder(BorderFactory.createTitledBorder("Bank Accounts"));

        JPanel tables = new JPanel(new GridLayout(2, 1, 0, 5));
        tables.add(peopleScroll);
        tables.add(accountScroll);
        add(tables, BorderLayout.CENTER);

        // ---------- Summary strip ----------
        lblTotalPeople = new JLabel();
        lblTotalAccounts = new JLabel();
        lblTotalDeposits = new JLabel();

        JPanel summary = new JPanel(new FlowLayout(FlowLayout.LEFT, 25, 6));
        summary.setBorder(BorderFactory.createEtchedBorder());
        summary.add(lblTotalPeople);
        summary.add(lblTotalAccounts);
        summary.add(lblTotalDeposits);
        add(summary, BorderLayout.SOUTH);

        refresh();
    }

    // Rebuilds both tables from the bank, applying the search text and the filter
    public void refresh() {
        String search = txtSearch.getText().trim().toLowerCase();
        int filter = cmbFilterType.getSelectedIndex();

        Collection<Person> people = bank.getPeople();
        Collection<BankAccount> accounts = bank.getAccounts();

        peopleModel.setRowCount(0);
        for (Person p : people) {
            Object[] row = personRow(p);
            boolean typeOk = (filter < 1 || filter > 3) || filterItems[filter].equals(row[2] + "s");
            if (typeOk && matchesSearch(row, search)) {
                peopleModel.addRow(row);
            }
        }

        accountModel.setRowCount(0);
        double totalDeposits = 0;
        for (BankAccount a : accounts) {
            Customer owner = a.getOwner();
            String ownerText = (owner == null) ? "none" : owner.getName() + " (" + owner.getId() + ")";
            Object[] row = {a.getAccountId(), a.getAccountType(), ownerText,
                    BankAccount.money(a.getBalance()), rateOrLimit(a)};
            boolean typeOk = (filter < 4) || filterItems[filter].equals(a.getAccountType());
            if (typeOk && matchesSearch(row, search)) {
                accountModel.addRow(row);
            }
            if (!a.getAccountType().equals("Credit")) {
                totalDeposits += a.getBalance();   // a credit balance is money owed, not a deposit
            }
        }

        // The counters always show totals, not filtered counts
        lblTotalPeople.setText("Total People: " + people.size());
        lblTotalAccounts.setText("Total Accounts: " + accounts.size());
        lblTotalDeposits.setText("Total Bank Deposits: " + BankAccount.money(totalDeposits));
    }

    // NOTE: the last two columns are still blank, as in your original. Fill them from your
    // models' display() / displayAccount() methods when you are ready.
    private Object[] personRow(Person p) {
        return new Object[]{p.getId(), p.getName(), p.getClass().getSimpleName(), "", ""};
    }

    private String rateOrLimit(BankAccount a) {
        return "";
    }

    private boolean matchesSearch(Object[] row, String search) {
        if (search.isEmpty()) {
            return true;
        }
        for (Object cell : row) {
            if (String.valueOf(cell).toLowerCase().contains(search)) {
                return true;
            }
        }
        return false;
    }

    // Loads the three CSV files. Rows whose ID already exists are skipped, so nothing is duplicated.
    public boolean loadFromFolder(File folder) {
        File customers = new File(folder, "Bank_Customer.csv");
        File employees = new File(folder, "Bank_Employee.csv");
        File accountFile = new File(folder, "Bank_Account.csv");

        if (!customers.exists() || !employees.exists() || !accountFile.exists()) {
            JOptionPane.showMessageDialog(this,
                    "Could not find Bank_Customer.csv, Bank_Employee.csv and Bank_Account.csv in:\n" + folder.getAbsolutePath(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // The loaders print a "Skipped ..." line for every rejected row; keep those out of the console
        PrintStream original = System.out;
        System.setOut(new PrintStream(new ByteArrayOutputStream()));
        try {
            bank.loadPeople(customers.getPath());
            bank.loadPeople(employees.getPath());
            bank.loadAccounts(accountFile.getPath());
        } catch (FileNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "Could not find data file: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            System.setOut(original);
        }

        refresh();
        return true;
    }

    // ---------- ActionListener ----------
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == cmbFilterType) {
            refresh();
        } else if (src == btnLoadCsv) {
            loadFromFolder(new File(DATA_FOLDER));
        }
    }

    // ---------- DocumentListener (search box) ----------
    public void insertUpdate(DocumentEvent e) {
        refresh();
    }

    public void removeUpdate(DocumentEvent e) {
        refresh();
    }

    public void changedUpdate(DocumentEvent e) {
        refresh();
    }
}
