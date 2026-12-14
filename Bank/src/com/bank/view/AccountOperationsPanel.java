package com.bank.view;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;

    
import com.bank.exception.BankException;
import com.bank.model.*;
import com.bank.service.BankService;

public class AccountOperationsPanel extends JPanel implements ActionListener {
    private BankService bank;
    private DashboardPanel dashboard;   // refreshed after every change
    private ReportsPanel reports;       // told about every change so it can record transaction times
    private boolean refreshing = false; // ignore combo events while the dropdowns are being refilled

    // Form A: Open / Close Bank Account
    private JLabel lblCustomer;
    private JComboBox<Customer> cmbCustomer;
    private JLabel lblAccountType;
    private JComboBox<String> cmbAccountType;
    private JLabel lblAccountId;
    private JTextField txtAccountId;
    private JLabel lblInitialBalance;
    private JTextField txtInitialBalance;
    private JLabel lblParam1;
    private JTextField txtParam1;
    private JLabel lblParam2;
    private JTextField txtParam2;
    private JButton btnOpenAccount;
    private JLabel lblCustomerAccounts;
    private JComboBox<BankAccount> cmbCustomerAccounts;
    private JButton btnCloseAccount;

    // Form B: Deposit / Withdraw
    private JLabel lblTxCustomer;
    private JComboBox<Customer> cmbTxCustomer;
    private JLabel lblTxAccount;
    private JComboBox<BankAccount> cmbTxAccount;
    private JLabel lblAmount;
    private JTextField txtAmount;
    private JButton btnDeposit;
    private JButton btnWithdraw;

    // Form B: Assign / Change Dedicated Banker
    private JLabel lblClientCustomer;
    private JComboBox<Customer> cmbClientCustomer;
    private JLabel lblDedicatedBanker;
    private JComboBox<Banker> cmbDedicatedBanker;
    private JButton btnAssignBanker;

    // "1001 - James Smith"
    private ListCellRenderer<Object> personRenderer = new DefaultListCellRenderer() {
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Person) {
                Person p = (Person) value;
                setText(p.getId() + " - " + p.getName());
            }
            return this;
        }
    };

    // "3001 - Savings ($5,200.50)"
    private ListCellRenderer<Object> accountRenderer = new DefaultListCellRenderer() {
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof BankAccount) {
                setText(accountText((BankAccount) value));
            }
            return this;
        }
    };

    public AccountOperationsPanel(BankService bank, DashboardPanel dashboard) {
        this(bank, dashboard, null);
    }

    public AccountOperationsPanel(BankService bank, DashboardPanel dashboard, ReportsPanel reports) {
        this.bank = bank;
        this.dashboard = dashboard;
        this.reports = reports;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ---------- Form A: Open / Close Bank Account ----------
        JPanel formA = makeForm("Open / Close Bank Account", 9);
        lblCustomer = new JLabel("Customer:");
        cmbCustomer = new JComboBox<Customer>();
        cmbCustomer.setRenderer(personRenderer);
        cmbCustomer.addActionListener(this);
        lblAccountType = new JLabel("Account Type:");
        cmbAccountType = new JComboBox<String>(new String[]{"Savings", "Checking", "Credit"});
        cmbAccountType.addActionListener(this);
        lblAccountId = new JLabel("Account ID:");
        txtAccountId = new JTextField(15);
        lblInitialBalance = new JLabel("Initial Balance ($):");
        txtInitialBalance = new JTextField(15);
        lblParam1 = new JLabel();
        txtParam1 = new JTextField(15);
        lblParam2 = new JLabel();
        txtParam2 = new JTextField(15);
        btnOpenAccount = new JButton("Open Account");
        btnOpenAccount.addActionListener(this);
        lblCustomerAccounts = new JLabel("Customer's Accounts:");
        cmbCustomerAccounts = new JComboBox<BankAccount>();
        cmbCustomerAccounts.setRenderer(accountRenderer);
        btnCloseAccount = new JButton("Close Selected Account");
        btnCloseAccount.addActionListener(this);

        formA.add(lblCustomer);
        formA.add(cmbCustomer);
        formA.add(lblAccountType);
        formA.add(cmbAccountType);
        formA.add(lblAccountId);
        formA.add(txtAccountId);
        formA.add(lblInitialBalance);
        formA.add(txtInitialBalance);
        formA.add(lblParam1);
        formA.add(txtParam1);
        formA.add(lblParam2);
        formA.add(txtParam2);
        formA.add(new JLabel());
        formA.add(btnOpenAccount);
        formA.add(lblCustomerAccounts);
        formA.add(cmbCustomerAccounts);
        formA.add(new JLabel());
        formA.add(btnCloseAccount);

        // ---------- Form B: Deposit / Withdraw ----------
        JPanel txForm = makeForm("Deposit / Withdraw", 4);
        lblTxCustomer = new JLabel("Customer:");
        cmbTxCustomer = new JComboBox<Customer>();
        cmbTxCustomer.setRenderer(personRenderer);
        cmbTxCustomer.addActionListener(this);
        lblTxAccount = new JLabel("Account:");
        cmbTxAccount = new JComboBox<BankAccount>();
        cmbTxAccount.setRenderer(accountRenderer);
        lblAmount = new JLabel("Amount ($):");
        txtAmount = new JTextField(15);
        btnDeposit = new JButton("Deposit");
        btnDeposit.addActionListener(this);
        btnWithdraw = new JButton("Withdraw");
        btnWithdraw.addActionListener(this);

        txForm.add(lblTxCustomer);
        txForm.add(cmbTxCustomer);
        txForm.add(lblTxAccount);
        txForm.add(cmbTxAccount);
        txForm.add(lblAmount);
        txForm.add(txtAmount);
        txForm.add(btnDeposit);
        txForm.add(btnWithdraw);

        // ---------- Form B: Assign / Change Dedicated Banker ----------
        JPanel bankerForm = makeForm("Assign / Change Dedicated Banker", 3);
        lblClientCustomer = new JLabel("Customer:");
        cmbClientCustomer = new JComboBox<Customer>();
        cmbClientCustomer.setRenderer(personRenderer);
        lblDedicatedBanker = new JLabel("Dedicated Banker:");
        cmbDedicatedBanker = new JComboBox<Banker>();
        cmbDedicatedBanker.setRenderer(personRenderer);
        btnAssignBanker = new JButton("Assign / Change Banker");
        btnAssignBanker.addActionListener(this);

        bankerForm.add(lblClientCustomer);
        bankerForm.add(cmbClientCustomer);
        bankerForm.add(lblDedicatedBanker);
        bankerForm.add(cmbDedicatedBanker);
        bankerForm.add(new JLabel());
        bankerForm.add(btnAssignBanker);

        // ---------- Arrange: Form A on the left, the two Form B panels stacked on the right ----------
        JPanel leftSide = new JPanel(new BorderLayout());
        leftSide.add(formA, BorderLayout.NORTH);

        JPanel bankerWrap = new JPanel(new BorderLayout());
        bankerWrap.add(bankerForm, BorderLayout.NORTH);
        JPanel rightSide = new JPanel(new BorderLayout(0, 15));
        rightSide.add(txForm, BorderLayout.NORTH);
        rightSide.add(bankerWrap, BorderLayout.CENTER);

        JPanel forms = new JPanel(new GridLayout(1, 2, 15, 0));
        forms.add(leftSide);
        forms.add(rightSide);
        add(forms, BorderLayout.NORTH);

        updateParamFields();
        refreshDropdowns();
    }

    private JPanel makeForm(String title, int rows) {
        JPanel form = new JPanel(new GridLayout(rows, 2, 8, 8));
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(title),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        return form;
    }

    // "3001 - Savings ($5,200.50)" or "3003 - Credit (owed $350.00)"
    private String accountText(BankAccount a) {
        String amount = BankAccount.money(a.getBalance());
        if (a.getAccountType().equals("Credit")) {
            amount = "owed " + amount;
        }
        return a.getAccountId() + " - " + a.getAccountType() + " (" + amount + ")";
    }

    // ------------------------------------------------------------------
    // Events
    // ------------------------------------------------------------------
    public void actionPerformed(ActionEvent e) {
        if (refreshing) {
            return;
        }
        Object src = e.getSource();
        if (src == cmbAccountType) {
            updateParamFields();
        } else if (src == cmbCustomer) {
            loadCustomerAccounts();
        } else if (src == cmbTxCustomer) {
            loadTxAccounts();
        } else if (src == btnOpenAccount) {
            openAccount();
        } else if (src == btnCloseAccount) {
            closeAccount();
        } else if (src == btnDeposit) {
            transaction(true);
        } else if (src == btnWithdraw) {
            transaction(false);
        } else if (src == btnAssignBanker) {
            assignBanker();
        }
    }

    // Savings: interest rate.  Checking: overdraft limit.  Credit: credit limit AND interest rate / APR.
    private void updateParamFields() {
        String type = (String) cmbAccountType.getSelectedItem();
        txtParam1.setText("");
        txtParam2.setText("");

        if (type.equals("Savings")) {
            lblInitialBalance.setText("Initial Balance ($):");
            lblParam1.setText("Interest Rate (e.g. 0.025):");
            setParam2Visible(false);
        } else if (type.equals("Checking")) {
            lblInitialBalance.setText("Initial Balance ($):");
            lblParam1.setText("Overdraft Limit ($):");
            setParam2Visible(false);
        } else {
            lblInitialBalance.setText("Amount Owed ($):");
            lblParam1.setText("Credit Limit ($):");
            lblParam2.setText("Interest Rate / APR (e.g. 0.18):");
            setParam2Visible(true);
        }
    }

    private void setParam2Visible(boolean visible) {
        lblParam2.setVisible(visible);
        txtParam2.setVisible(visible);
    }

    private void openAccount() {
        Customer customer = (Customer) cmbCustomer.getSelectedItem();
        if (customer == null) {
            showError("Select a customer first. Add one on the HR & Personnel tab if the list is empty.");
            return;
        }
        String type = (String) cmbAccountType.getSelectedItem();
        boolean credit = type.equals("Credit");

        int accountId;
        try {
            accountId = Integer.parseInt(txtAccountId.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Account ID must be a whole number.");
            return;
        }
        if (accountId <= 0) {
            showError("Account ID must be greater than zero.");
            return;
        }

        Double balance = readNumber(txtInitialBalance.getText(), credit ? "Amount owed" : "Initial balance");
        if (balance == null) {
            return;
        }
        if (balance < 0) {
            showError((credit ? "Amount owed" : "Initial balance") + " cannot be negative.");
            return;
        }

        Double param1;
        double param2 = 0;
        if (type.equals("Savings")) {
            param1 = readNumber(txtParam1.getText(), "Interest rate");
            if (param1 == null) {
                return;
            }
            if (param1 < 0 || param1 > 1) {
                showError("Interest rate must be between 0 and 1 (for example 0.025 for 2.5%).");
                return;
            }
        } else if (type.equals("Checking")) {
            param1 = readNumber(txtParam1.getText(), "Overdraft limit");
            if (param1 == null) {
                return;
            }
            if (param1 < 0) {
                showError("Overdraft limit cannot be negative.");
                return;
            }
        } else {
            param1 = readNumber(txtParam1.getText(), "Credit limit");
            if (param1 == null) {
                return;
            }
            if (param1 <= 0) {
                showError("Credit limit must be greater than zero.");
                return;
            }
            Double apr = readNumber(txtParam2.getText(), "Interest rate / APR");
            if (apr == null) {
                return;
            }
            if (apr < 0 || apr > 1) {
                showError("APR must be between 0 and 1 (for example 0.18 for 18%).");
                return;
            }
            if (balance > param1) {
                showError("Amount owed cannot be more than the credit limit.");
                return;
            }
            param2 = apr;
        }

        try {
            bank.openAccount(customer.getId(), type, accountId, balance, param1, param2);
        } catch (BankException ex) {
            showError(ex.getMessage());
            return;
        }

        txtAccountId.setText("");
        txtInitialBalance.setText("");
        txtParam1.setText("");
        txtParam2.setText("");
        refreshAll();
        JOptionPane.showMessageDialog(this, type + " account " + accountId + " opened for " + customer.getName() + ".");
    }

    private void closeAccount() {
        Customer customer = (Customer) cmbCustomer.getSelectedItem();
        BankAccount account = (BankAccount) cmbCustomerAccounts.getSelectedItem();
        if (customer == null) {
            showError("Select a customer first.");
            return;
        }
        if (account == null) {
            showError(customer.getName() + " has no accounts to close.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Close account " + accountText(account) + " for " + customer.getName() + "?",
                "Confirm Close Account", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            bank.closeAccount(customer.getId(), account.getAccountId());
        } catch (BankException ex) {
            showError(ex.getMessage());
            return;
        }
        refreshAll();
        JOptionPane.showMessageDialog(this, "Account " + account.getAccountId() + " has been closed.");
    }

    // Deposit (true) or withdraw (false) on the account chosen in cmbTxAccount
    private void transaction(boolean deposit) {
        BankAccount account = (BankAccount) cmbTxAccount.getSelectedItem();
        if (account == null) {
            showError("Select a customer who has an account first.");
            return;
        }
        Double amount = readNumber(txtAmount.getText(), "Amount");
        if (amount == null) {
            return;
        }
        if (amount <= 0) {
            showError("Amount must be greater than zero.");
            return;
        }

        try {
            if (deposit) {
                bank.deposit(account.getAccountId(), amount);
            } else {
                bank.withdraw(account.getAccountId(), amount);
            }
        } catch (BankException ex) {
            showError(ex.getMessage());
            return;
        }

        txtAmount.setText("");
        refreshAll();
        boolean credit = account.getAccountType().equals("Credit");
        String result;
        if (credit) {
            result = (deposit ? "Payment applied." : "Charge applied.")
                    + " Amount owed is now " + BankAccount.money(account.getBalance()) + ".";
        } else {
            result = (deposit ? "Deposit complete." : "Withdrawal complete.")
                    + " New balance: " + BankAccount.money(account.getBalance()) + ".";
        }
        JOptionPane.showMessageDialog(this, result);
    }

    private void assignBanker() {
        Customer customer = (Customer) cmbClientCustomer.getSelectedItem();
        Banker banker = (Banker) cmbDedicatedBanker.getSelectedItem();
        if (customer == null || banker == null) {
            showError("Select a customer and a banker first. Add them on the HR & Personnel tab if the lists are empty.");
            return;
        }

        Banker oldBanker = customer.getDedicatedBanker();
        if (oldBanker == banker) {
            JOptionPane.showMessageDialog(this, banker.getName() + " is already " + customer.getName() + "'s dedicated banker.");
            return;
        }

        try {
            // BankService removes the customer from the old banker's client list before adding to the new one
            bank.assignBankerToCustomer(customer.getId(), banker.getId());
        } catch (BankException ex) {
            showError(ex.getMessage());
            return;
        }
        refreshAll();
        if (oldBanker == null) {
            JOptionPane.showMessageDialog(this, banker.getName() + " is now " + customer.getName() + "'s dedicated banker.");
        } else {
            JOptionPane.showMessageDialog(this, customer.getName() + "'s dedicated banker changed from "
                    + oldBanker.getName() + " to " + banker.getName() + ".");
        }
    }

    // Parses a decimal number; shows an error and returns null if it is not one
    private Double readNumber(String text, String fieldName) {
        try {
            double value = Double.parseDouble(text.trim());
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                throw new NumberFormatException();
            }
            return value;
        } catch (NumberFormatException ex) {
            showError(fieldName + " must be a number.");
            return null;
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ------------------------------------------------------------------
    // Dropdown handling
    // ------------------------------------------------------------------

    // Refills every dropdown and the Dashboard tables
    public void refreshAll() {
        if (reports != null) {
            reports.stampNew();
        }
        refreshDropdowns();
        dashboard.refresh();
    }

    // Refills the dropdowns from the bank (keeps the current selection when it still exists).
    // Only Customer objects go into the customer dropdowns, so employees can never own an account.
    public void refreshDropdowns() {
        refreshing = true;

        ArrayList<Customer> customers = new ArrayList<Customer>();
        ArrayList<Banker> bankers = new ArrayList<Banker>();
        for (Person p : bank.getPeople()) {
            if (p instanceof Customer) {
                customers.add((Customer) p);
            } else if (p instanceof Banker) {
                bankers.add((Banker) p);
            }
        }
        fill(cmbCustomer, customers);
        fill(cmbTxCustomer, customers);
        fill(cmbClientCustomer, customers);
        fill(cmbDedicatedBanker, bankers);
        loadCustomerAccounts();
        loadTxAccounts();

        refreshing = false;
    }

    // cmbCustomerAccounts holds only the accounts owned by the customer selected in cmbCustomer
    private void loadCustomerAccounts() {
        fill(cmbCustomerAccounts, accountsOf((Customer) cmbCustomer.getSelectedItem()));
    }

    // cmbTxAccount holds only the accounts owned by the customer selected in cmbTxCustomer
    private void loadTxAccounts() {
        fill(cmbTxAccount, accountsOf((Customer) cmbTxCustomer.getSelectedItem()));
    }

    // The accounts a customer owns (same result a findAccountsByCustomer(customer) would give)
    private ArrayList<BankAccount> accountsOf(Customer customer) {
        if (customer == null) {
            return new ArrayList<BankAccount>();
        }
        return customer.getAccounts();
    }

    private <T> void fill(JComboBox<T> combo, ArrayList<T> items) {
        Object previous = combo.getSelectedItem();
        combo.removeAllItems();
        for (T item : items) {
            combo.addItem(item);
        }
        if (previous != null && items.contains(previous)) {
            combo.setSelectedItem(previous);
        }
    }
}