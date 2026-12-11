package com.bank.view;
import javax.swing.*;
import com.bank.model.*;
import com.bank.exception.*;
import com.bank.service.*;

public class DashboardPanel {
    JFrame f = new JFrame("");
    String[] colums = {"ID", "Name", "Role"};
    Object[][] data = {
            {101, "Alice", "Developer"},
            {102, "Bob", "Designer"},
            {103, "Charlie", "Manager"}
    };
    JTable table = new JTable(data, colums);

}
