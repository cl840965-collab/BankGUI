package com.bank.app;
import javax.swing.*;
import com.bank.view.*;

public class Main {
    // COMPILE: javac -d bin src/com/bank/exception/*.java src/com/bank/model/*.java src/com/bank/app/*.java src/com/bank/service/*.java
    // RUN: java -cp bin com.bank.app.Main
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                MainFrame frame = new MainFrame();
                frame.setVisible(true);
            }
        });
    }
}