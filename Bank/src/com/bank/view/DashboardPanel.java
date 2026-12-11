package com.bank.view;
import javax.swing.*;
import java.awt.*;
import com.bank.model.*;
import com.bank.exception.*;
import com.bank.service.*;

public class DashboardPanel extends JPanel{
    JFrame f = new JFrame("");
    String[] colums = {"ID", "Name", "Role"};
    Object[][] data = {
        {1001,"James Smith","Customer"},
        {1002,"Mary Johnson","Customer"},
        {1003,"Robert Williams","Customer"},
        {1004,"Patricia Brown","Customer"}
    };
    JTable table = new JTable(data, colums);

    String[] columns2 = {"Account ID", "Customer ID", "Type", "Balance", "Rate/Limit"};
    Object[][] data2 = {
        {3001,1001,"Savings",5200.50,0.02,0},
        {3002,1001,"Checking",1500.00,500,0},
        {3003,1001,"Credit",350.00,10000,0.18}
    };
    JTable table2 = new JTable(data2, columns2);

    public DashboardPanel() {
        setLayout(null);
        JScrollPane scroll = new JScrollPane(table);
        JScrollPane scroll2 = new JScrollPane(table2);
        scroll.setBounds(10, 10, 450, 200);   // x, y, width, height
        scroll2.setBounds(480, 10, 450, 200);   // x, y, width, height
        add(scroll);
        add(scroll2);
    }
}
