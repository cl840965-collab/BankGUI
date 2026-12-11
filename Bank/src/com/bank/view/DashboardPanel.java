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
    // Folder holding Bank_Customer.csv, Bank_Employee.csv and Bank_Account.csv.
    // Relative paths start from where you run the program (the project root); change this to your own folder.
    private static final String DATA_FOLDER = "D:\\BANK\\BankGUI\\Bank\\data";

    private BankService bank;

    // Top filter & action bar
    private JTextField txtSearch;
    private JComboBox<String> cmbFilterType;
    private JButton btnRefresh;
    private JButton btnLoadCsv;

    // Tables
    private DefaultTableModel peopleModel;
    private DefaultTableModel accountModel;
    JTable tblPeople;
    JTable tblAccounts;

    // Bottom summary strip
    private JLabel lblTotalPeople;
    private JLabel lblTotalAccounts;
    private JLabel lblTotalDeposits;
    private JLabel lblStatus;

    // Index 0 = All, 1-3 filter the people table, 4-6 filter the accounts table
    private String[] filterItems = {"All", "Customers", "Bankers", "Managers", "Savings", "Checking", "Credit"};

    public DashboardPanel(BankService bank) {
        this.bank = bank;
        setLayout(new BorderLayout());

        // ---------- Top toolbar (FlowLayout) ----------
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        txtSearch = new JTextField(18);
        txtSearch.setToolTipText("Filters both tables by any text in a row");
        txtSearch.getDocument().addDocumentListener(this);
        cmbFilterType = new JComboBox<String>(filterItems);
        cmbFilterType.setToolTipText("Customers / Bankers / Managers filter People; Savings / Checking / Credit filter Accounts");
        cmbFilterType.addActionListener(this);
        btnRefresh = new JButton("Refresh Data");
        btnRefresh.addActionListener(this);
        btnLoadCsv = new JButton("Reload CSV");
        btnLoadCsv.setToolTipText("Loads the three CSV files from the data folder");
        btnLoadCsv.addActionListener(this);

        toolbar.add(new JLabel("Search:"));
        toolbar.add(txtSearch);
        toolbar.add(new JLabel("Filter:"));
        toolbar.add(cmbFilterType);
        toolbar.add(btnRefresh);
        toolbar.add(btnLoadCsv);
        add(toolbar, BorderLayout.NORTH);

        // ---------- Tables inside a JSplitPane ----------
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

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, peopleScroll, accountScroll);
        split.setResizeWeight(0.5);
        add(split, BorderLayout.CENTER);

        // ---------- Bottom summary / status strip ----------
        lblTotalPeople = new JLabel();
        lblTotalAccounts = new JLabel();
        lblTotalDeposits = new JLabel();
        lblStatus = new JLabel();

        JPanel summary = new JPanel(new FlowLayout(FlowLayout.LEFT, 25, 6));
        summary.add(lblTotalPeople);
        summary.add(lblTotalAccounts);
        summary.add(lblTotalDeposits);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(BorderFactory.createEtchedBorder());
        bottom.add(summary, BorderLayout.WEST);
        bottom.add(lblStatus, BorderLayout.EAST);
        lblStatus.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        add(bottom, BorderLayout.SOUTH);

        refresh();
    }

    // ------------------------------------------------------------------
    // Polymorphic rendering using the methods your model classes already override
    // ------------------------------------------------------------------

    // Runs display() / displayAccount() and returns the text it printed to the console
    private String capture(Runnable action) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        try {
            action.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString();
    }

    // One table row for any Person, built from that object's own overridden display()
    //   Customer: "Customer ID: 1001 | Name: James" / "Dedicated Banker: none" / "Number of Accounts: 4"
    //   Banker:   "Banker ID: ... | Salary: 75000.0" / "Supervisor: none"     / "Number of Clients: 0"
    //   Manager:  "Manager ID: ... | Salary: 90000.0" / "Number of Bankers Supervised: 0"
    private Object[] personRow(final Person p) {
        String[] lines = capture(new Runnable() {
            public void run() {
                p.display();
            }
        }).trim().split("\n");

        String first = lines[0].trim();
        String role = first.substring(0, first.indexOf(" ID:"));

        String salaryOrBanker = "";
        String details = "";
        int salaryAt = first.indexOf("Salary: ");
        if (salaryAt >= 0) {
            double salary = Double.parseDouble(first.substring(salaryAt + 8).trim());
            salaryOrBanker = BankAccount.money(salary);
        }
        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.startsWith("Dedicated Banker: ")) {
                salaryOrBanker = line.substring("Dedicated Banker: ".length());
            } else {
                details = details.isEmpty() ? line : details + " | " + line;
            }
        }
        return new Object[]{p.getId(), p.getName(), role, salaryOrBanker, details};
    }

    // Rate / Limit text for any account, taken from that account's own overridden displayAccount()
    //   Savings:  "... | Interest Rate: 2.00%"
    //   Checking: "... | Overdraft Limit: $500.00 | ..."
    //   Credit:   "... | Credit Limit: $10,000.00 | ... | APR: 18.00%"
    private String rateOrLimit(final BankAccount a) {
        String text = capture(new Runnable() {
            public void run() {
                a.displayAccount();
            }
        }).trim();

        String result = "";
        for (String part : text.split("\\|")) {
            part = part.trim();
            if (part.startsWith("Interest Rate:") || part.startsWith("Overdraft Limit:")
                    || part.startsWith("Credit Limit:") || part.startsWith("APR:")) {
                result = result.isEmpty() ? part : result + " | " + part;
            }
        }
        return result;
    }

    // Rebuilds both tables from the bank's collections, applying the search text and type filter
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

        // Counters always show the totals, not the filtered counts
        lblTotalPeople.setText("Total People: " + people.size());
        lblTotalAccounts.setText("Total Accounts: " + accounts.size());
        lblTotalDeposits.setText("Total Bank Deposits: " + BankAccount.money(totalDeposits));
        lblStatus.setText("Showing " + peopleModel.getRowCount() + " of " + people.size() + " people, "
                + accountModel.getRowCount() + " of " + accounts.size() + " accounts");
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

    // Loads the three CSV files. Rows whose ID already exists are skipped, so nothing gets duplicated.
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

        int peopleBefore = bank.getPeople().size();
        int accountsBefore = bank.getAccounts().size();

        // The loaders print a "Skipped ..." line for every row they reject; count those instead of printing
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        try {
            bank.loadPeople(customers.getPath());
            bank.loadPeople(employees.getPath());
            bank.loadAccounts(accountFile.getPath());
        } catch (FileNotFoundException ex) {
            System.setOut(original);
            JOptionPane.showMessageDialog(this, "Could not find data file: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            System.setOut(original);
        }
        String output = buffer.toString().trim();
        int skipped = output.isEmpty() ? 0 : output.split("\n").length;

        refresh();
        lblStatus.setText("Loaded " + (bank.getPeople().size() - peopleBefore) + " new people and "
                + (bank.getAccounts().size() - accountsBefore) + " new accounts ("
                + skipped + " rows skipped)");
        return true;
    }

    // ---------- ActionListener ----------
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == btnRefresh || src == cmbFilterType) {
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
