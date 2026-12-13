package com.bank.view;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashMap;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import com.bank.model.*;
import com.bank.service.BankService;

public class ReportsPanel extends JPanel implements ActionListener {
    private BankService bank;
    private boolean refreshing = false;   // ignore combo events while the dropdowns are being refilled

    // The account classes log transactions as text with no time, so this panel remembers
    // when it first saw each one: account ID -> one time per transaction (in log order)
    private HashMap<Integer, ArrayList<String>> times = new HashMap<Integer, ArrayList<String>>();

    // Option 2: Transaction History per Account
    private JComboBox<BankAccount> cmbHistoryAccount;
    private DefaultTableModel historyModel;
    private JTable tblHistory;

    // Option 4: Customer Account Summary
    private JComboBox<Customer> cmbSummaryCustomer;
    private JTextArea txtSummary;

    // Shows "1001 - James Smith" for people and "3001 - Savings - James Smith" for accounts
    private ListCellRenderer<Object> renderer = new DefaultListCellRenderer() {
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Person) {
                Person p = (Person) value;
                setText(p.getId() + " - " + p.getName());
            } else if (value instanceof BankAccount) {
                BankAccount a = (BankAccount) value;
                Customer owner = a.getOwner();
                setText(a.getAccountId() + " - " + a.getAccountType() + " - "
                        + (owner == null ? "no owner" : owner.getName()));
            }
            return this;
        }
    };

    public ReportsPanel(BankService bank) {
        this.bank = bank;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ---------- Option 2: account dropdown + timestamped table ----------
        cmbHistoryAccount = new JComboBox<BankAccount>();
        cmbHistoryAccount.setRenderer(renderer);
        cmbHistoryAccount.setPreferredSize(new Dimension(300, 26));
        cmbHistoryAccount.addActionListener(this);

        String[] columns = {"#", "Time", "Type", "Amount", "Balance After"};
        historyModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        tblHistory = new JTable(historyModel);
        int[] widths = {30, 140, 80, 90, 120};
        for (int i = 0; i < widths.length; i++) {
            tblHistory.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JPanel historyTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        historyTop.add(new JLabel("Account:"));
        historyTop.add(cmbHistoryAccount);

        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBorder(BorderFactory.createTitledBorder("Transaction History"));
        historyPanel.add(historyTop, BorderLayout.NORTH);
        historyPanel.add(new JScrollPane(tblHistory), BorderLayout.CENTER);

        // ---------- Option 4: customer dropdown + summary panel ----------
        cmbSummaryCustomer = new JComboBox<Customer>();
        cmbSummaryCustomer.setRenderer(renderer);
        cmbSummaryCustomer.setPreferredSize(new Dimension(300, 26));
        cmbSummaryCustomer.addActionListener(this);

        txtSummary = new JTextArea();
        txtSummary.setEditable(false);
        txtSummary.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        txtSummary.setMargin(new Insets(8, 8, 8, 8));

        JPanel summaryTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        summaryTop.add(new JLabel("Customer:"));
        summaryTop.add(cmbSummaryCustomer);

        JPanel summaryPanel = new JPanel(new BorderLayout());
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Customer Account Summary"));
        summaryPanel.add(summaryTop, BorderLayout.NORTH);
        summaryPanel.add(new JScrollPane(txtSummary), BorderLayout.CENTER);

        // ---------- Two fixed panels side by side ----------
        JPanel center = new JPanel(new GridLayout(1, 2, 15, 0));
        center.add(historyPanel);
        center.add(summaryPanel);
        add(center, BorderLayout.CENTER);

        refreshDropdowns();
    }

    public void actionPerformed(ActionEvent e) {
        if (refreshing) {
            return;
        }
        if (e.getSource() == cmbHistoryAccount) {
            showHistory();
        } else if (e.getSource() == cmbSummaryCustomer) {
            showSummary();
        }
    }

    // ------------------------------------------------------------------
    // Option 2: Transaction History
    // ------------------------------------------------------------------
    private void showHistory() {
        historyModel.setRowCount(0);
        BankAccount account = (BankAccount) cmbHistoryAccount.getSelectedItem();
        if (account == null) {
            return;
        }

        ArrayList<String> log = account.getTransactions();   // each account type writes its own entries
        ArrayList<String> stamps = times.get(account.getAccountId());
        boolean credit = account.getAccountType().equals("Credit");

        for (int i = 0; i < log.size(); i++) {
            String time = (stamps != null && i < stamps.size()) ? stamps.get(i) : "";
            String text = log.get(i);

            // Entries look like "DEPOSIT   +$100.00  -> balance $5,300.00" or "OPEN      starting balance $5,200.50"
            String type = text.trim().split(" ")[0];
            String amount = "";
            String after;
            int arrow = text.indexOf("->");
            if (arrow >= 0) {
                amount = text.substring(type.length(), arrow).trim();
                after = text.substring(arrow + 2).trim();            // "balance $5,300.00" or "owed $200.00"
                if (after.startsWith("balance ")) {
                    after = after.substring("balance ".length());
                } else if (after.startsWith("owed ")) {
                    after = after.substring("owed ".length()) + " owed";
                }
            } else {
                after = text.substring(text.indexOf('$')) + (credit ? " owed" : "");
            }
            after = after.replace("$-", "-$");

            historyModel.addRow(new Object[]{i + 1, time, type, amount, after});
        }
    }

    // Gives the current time to every transaction that has no time yet.
    // Called after anything that can add a transaction, and whenever the user switches tabs.
    public void stampNew() {
        String now = String.format("%tF %<tT", System.currentTimeMillis());
        ArrayList<Integer> ids = new ArrayList<Integer>();

        for (BankAccount a : bank.getAccounts()) {
            ids.add(a.getAccountId());
            ArrayList<String> stamps = times.get(a.getAccountId());
            if (stamps == null) {
                stamps = new ArrayList<String>();
                times.put(a.getAccountId(), stamps);
            }
            while (stamps.size() < a.getTransactions().size()) {
                stamps.add(now);
            }
        }
        times.keySet().retainAll(ids);   // forget accounts that were closed
    }

    // ------------------------------------------------------------------
    // Option 4: Customer Account Summary
    // ------------------------------------------------------------------
    private void showSummary() {
        Customer customer = (Customer) cmbSummaryCustomer.getSelectedItem();
        if (customer == null) {
            txtSummary.setText("No customers yet.\nAdd one on the HR & Personnel tab.");
            return;
        }

        Banker banker = customer.getDedicatedBanker();
        ArrayList<BankAccount> accounts = customer.getAccounts();

        int savings = 0;
        int checking = 0;
        int credit = 0;
        double deposits = 0;
        double owed = 0;
        double net = 0;
        String lines = "";
        for (BankAccount a : accounts) {
            String type = a.getAccountType();
            String amount = BankAccount.money(a.getBalance());
            if (type.equals("Savings")) {
                savings++;
                deposits += a.getBalance();
            } else if (type.equals("Checking")) {
                checking++;
                deposits += a.getBalance();
            } else {
                credit++;
                owed += a.getBalance();
                amount += " owed";
            }
            net += a.getNetValue();   // a credit account counts as negative
            lines += String.format("  %-6d %-9s %s%n", a.getAccountId(), type, amount);
        }

        String text = "";
        text += String.format("%-22s%d - %s%n", "Customer:", customer.getId(), customer.getName());
        text += String.format("%-22s%s%n", "Dedicated Banker:",
                banker == null ? "none" : banker.getId() + " - " + banker.getName());
        text += String.format("%-22s%d%n", "Number of Accounts:", accounts.size());
        text += String.format("%-22sSavings: %d  Checking: %d  Credit: %d%n", "Account Types:", savings, checking, credit);
        text += String.format("%nAccounts%n");
        text += accounts.isEmpty() ? "  none\n" : lines;
        text += String.format("%n%-22s%s%n", "Total Deposits:", BankAccount.money(deposits));
        text += String.format("%-22s%s%n", "Total Owed (Credit):", BankAccount.money(owed));
        text += String.format("%-22s%s%n", "Net Balance:", BankAccount.money(net));

        txtSummary.setText(text);
        txtSummary.setCaretPosition(0);
    }

    // ------------------------------------------------------------------
    // Dropdown handling
    // ------------------------------------------------------------------

    // Refills both dropdowns from the bank (keeps the current selection when it still exists) and redraws both views
    public void refreshDropdowns() {
        stampNew();
        refreshing = true;

        ArrayList<Customer> customers = new ArrayList<Customer>();
        for (Person p : bank.getPeople()) {
            if (p instanceof Customer) {
                customers.add((Customer) p);
            }
        }
        fill(cmbHistoryAccount, bank.getAccounts());
        fill(cmbSummaryCustomer, customers);

        refreshing = false;
        showHistory();
        showSummary();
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
