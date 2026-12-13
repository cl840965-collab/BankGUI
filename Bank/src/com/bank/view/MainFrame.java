package com.bank.view;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import com.bank.service.BankService;

public class MainFrame extends JFrame {

    public MainFrame() {
        this(new BankService());
    }

    public MainFrame(BankService bank) {
        setTitle("Bank Management System");
        setSize(1000, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Created first so the Accounts tab can tell it about every change
        final ReportsPanel reports = new ReportsPanel(bank);
        reports.stampNew();

        // 1. Create the JTabbedPane
        final JTabbedPane tabbedPane = new JTabbedPane();

        // 2. Create panels for each tab
        JPanel systemP = new JPanel();
        systemP.setLayout(null);
        final DashboardPanel dashboard = new DashboardPanel(bank);
        dashboard.setBounds(0, 0, 1000, 600);   // x, y, width, height
        systemP.add(dashboard);


        JPanel hrpP = new JPanel();
        hrpP.setLayout(null);
        final PersonnelPanel personnel = new PersonnelPanel(bank, dashboard);
        personnel.setBounds(0, 0, 1000, 600);   // x, y, width, height
        hrpP.add(personnel);

        JPanel caP = new JPanel();
        caP.setLayout(null);
        final AccountOperationsPanel accounts = new AccountOperationsPanel(bank, dashboard, reports);
        accounts.setBounds(0, 0, 1000, 600);   // x, y, width, height
        caP.add(accounts);

        JPanel analP = new JPanel();
        analP.setLayout(null);
        reports.setBounds(0, 0, 1000, 600);   // x, y, width, height
        analP.add(reports);

        // 3. Add panels to the tabbedPane
        tabbedPane.addTab("System DashBoard", systemP);
        tabbedPane.addTab("HR & Personnel", hrpP);
        tabbedPane.addTab("Customer & Accounts", caP);
        tabbedPane.addTab("Analytics & Reports", analP);

        // Keep the tabs live: refresh a tab's data whenever it is selected
        tabbedPane.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent e) {
                reports.stampNew();
                if (tabbedPane.getSelectedIndex() == 0) {
                    dashboard.refresh();
                } else if (tabbedPane.getSelectedIndex() == 1) {
                    personnel.refreshDropdowns();
                } else if (tabbedPane.getSelectedIndex() == 2) {
                    accounts.refreshDropdowns();
                } else if (tabbedPane.getSelectedIndex() == 3) {
                    reports.refreshDropdowns();
                }
            }
        });

        // 4. Add the tabbedPane to the MainFrame
        add(tabbedPane);

        setVisible(true);
    }
}
