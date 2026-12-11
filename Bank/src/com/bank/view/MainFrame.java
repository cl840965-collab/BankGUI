package com.bank.view;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Bank Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setVisible(true);

        // 1. Create the JTabbedPane
        JTabbedPane tabbedPane = new JTabbedPane();

        // 2. Create panels for each tab
        JPanel systemP = new JPanel();
        systemP.add(new JLabel("Welcome to the Home Tab!"));

        JPanel hrpP = new JPanel();
        hrpP.add(new JLabel("Adjust your settings here."));

        JPanel caP = new JPanel();
        caP.add(new JLabel("System"));

        JPanel analP = new JPanel();
        analP.add(new JLabel("System"));

        // 3. Add panels to the tabbedPane
        tabbedPane.addTab("System DashBoard", systemP);
        tabbedPane.addTab("HR & Personnel", hrpP);
        tabbedPane.addTab("Customer & Accounts", caP);
        tabbedPane.addTab("Analytics & Reports", analP);


        // 4. Add the tabbedPane to the MainFrame
        add(tabbedPane);
    }
}