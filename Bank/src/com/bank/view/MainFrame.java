package com.bank.view;

import java.awt.BorderLayout;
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

        // 1. Create the JTabbedPane
        final JTabbedPane tabbedPane = new JTabbedPane();

        // 2. Create panels for each tab
        JPanel systemP = new JPanel();
        systemP.setLayout(null);
        final DashboardPanel dashboard = new DashboardPanel(bank);
        dashboard.setBounds(0, 0, 1000, 600);   // x, y, width, height
        systemP.add(dashboard);


        JPanel hrpP = new JPanel();

        JPanel caP = new JPanel();

        JPanel analP = new JPanel();

        // 3. Add panels to the tabbedPane
        tabbedPane.addTab("System DashBoard", systemP);
        tabbedPane.addTab("HR & Personnel", hrpP);
        tabbedPane.addTab("Customer & Accounts", caP);
        tabbedPane.addTab("Analytics & Reports", analP);

        // Keep the dashboard live: refresh it whenever its tab is selected
        tabbedPane.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent e) {
                if (tabbedPane.getSelectedIndex() == 0) {
                    dashboard.refresh();
                }
            }
        });

        // 4. Add the tabbedPane to the MainFrame
        add(tabbedPane);

        setVisible(true);
    }
}
