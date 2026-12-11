package com.bank.view;

import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Bank Management System");
        setSize(1000, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);

        // 1. Create the JTabbedPane
        JTabbedPane tabbedPane = new JTabbedPane();

        // 2. Create panels for each tab
        JPanel systemP = new JPanel();
        systemP.setLayout(null);
        DashboardPanel dashboard = new DashboardPanel();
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


        // 4. Add the tabbedPane to the MainFrame
        add(tabbedPane);
    }
}