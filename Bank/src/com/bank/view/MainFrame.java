package com.bank.view;
 
import javax.swing.JFrame;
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
 
        final DashboardPanel dashboard = new DashboardPanel(bank);
        final PersonnelPanel personnel = new PersonnelPanel(bank, dashboard);
        final AccountOperationsPanel accounts = new AccountOperationsPanel(bank, dashboard);
        final ReportsPanel reports = new ReportsPanel(bank);
 
        final JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("System DashBoard", dashboard);
        tabbedPane.addTab("HR & Personnel", personnel);
        tabbedPane.addTab("Customer & Accounts", accounts);
        tabbedPane.addTab("Analytics & Reports", reports);
 
        // Refresh a tab's data whenever it is selected
        tabbedPane.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent e) {
                reports.stampNew();
                int tab = tabbedPane.getSelectedIndex();
                if (tab == 0) {
                    dashboard.refresh();
                } else if (tab == 1) {
                    personnel.refreshDropdowns();
                } else if (tab == 2) {
                    accounts.refreshDropdowns();
                } else if (tab == 3) {
                    reports.refreshDropdowns();
                }
            }
        });
 
        add(tabbedPane);
        setVisible(true);
    }
}
