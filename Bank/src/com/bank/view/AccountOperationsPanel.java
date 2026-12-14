package com.bank.view;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

import com.bank.exception.BankException;
import com.bank.model.*;
import com.bank.service.BankService;

public class AccountOperationsPanel extends JPanel implements ActionListener {

    private BankService bank;
    private DashboardPanel dashboard;

    // Add Person
    private JComboBox<String> cmbRole;
    private JTextField txtPersonId;
    private JTextField txtName;
    private JTextField txtSalary;
    private JLabel lblSalary;
    private JButton btnAddPerson;

    // Assign Supervisor
    private JComboBox<Banker> cmbAllBankers;
    private JComboBox<Manager> cmbAllManagers;
    private JButton btnAssignManager;

    // Fire Banker
    private JComboBox<Manager> cmbFireManager;
    private JComboBox<Banker> cmbSupervisedBanker;
    private JButton btnFireBanker;

    private ListCellRenderer<Object> personRenderer =
            new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(
                        JList<?> list,
                        Object value,
                        int index,
                        boolean isSelected,
                        boolean cellHasFocus) {

                    super.getListCellRendererComponent(
                            list,
                            value,
                            index,
                            isSelected,
                            cellHasFocus);

                    if (value instanceof Person) {
                        Person p = (Person) value;
                        setText(p.getId() + " - " + p.getName());
                    }

                    return this;
                }
            };

    public AccountOperationsPanel(BankService bank,
                                  DashboardPanel dashboard) {

        this.bank = bank;
        this.dashboard = dashboard;

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ---------------- Add Person ----------------

        JPanel formA = makeForm("Add Person", 5);

        cmbRole = new JComboBox<>(
                new String[]{"Customer", "Banker", "Manager"});
        cmbRole.addActionListener(this);

        txtPersonId = new JTextField(15);
        txtName = new JTextField(15);

        lblSalary = new JLabel("Salary:");
        txtSalary = new JTextField(15);

        btnAddPerson = new JButton("Add Person");
        btnAddPerson.addActionListener(this);

        formA.add(new JLabel("Role:"));
        formA.add(cmbRole);

        formA.add(new JLabel("Person ID:"));
        formA.add(txtPersonId);

        formA.add(new JLabel("Name:"));
        formA.add(txtName);

        formA.add(lblSalary);
        formA.add(txtSalary);

        formA.add(new JLabel());
        formA.add(btnAddPerson);

        // ---------------- Assign Supervisor ----------------

        JPanel assignForm = makeForm("Assign Supervision", 3);

        cmbAllBankers = new JComboBox<>();
        cmbAllBankers.setRenderer(personRenderer);

        cmbAllManagers = new JComboBox<>();
        cmbAllManagers.setRenderer(personRenderer);

        btnAssignManager = new JButton("Assign Supervisor");
        btnAssignManager.addActionListener(this);

        assignForm.add(new JLabel("Banker:"));
        assignForm.add(cmbAllBankers);

        assignForm.add(new JLabel("Manager:"));
        assignForm.add(cmbAllManagers);

        assignForm.add(new JLabel());
        assignForm.add(btnAssignManager);

        // ---------------- Fire Banker ----------------

        JPanel fireForm = makeForm("Fire Banker", 3);

        cmbFireManager = new JComboBox<>();
        cmbFireManager.setRenderer(personRenderer);
        cmbFireManager.addActionListener(this);

        cmbSupervisedBanker = new JComboBox<>();
        cmbSupervisedBanker.setRenderer(personRenderer);

        btnFireBanker = new JButton("Fire Selected Banker");
        btnFireBanker.addActionListener(this);

        fireForm.add(new JLabel("Manager:"));
        fireForm.add(cmbFireManager);

        fireForm.add(new JLabel("Supervised Banker:"));
        fireForm.add(cmbSupervisedBanker);

        fireForm.add(new JLabel());
        fireForm.add(btnFireBanker);

        JPanel leftSide = new JPanel(new BorderLayout());
        leftSide.add(formA, BorderLayout.NORTH);

        JPanel rightStack = new JPanel(new GridLayout(2, 1, 0, 15));
        rightStack.add(assignForm);
        rightStack.add(fireForm);

        JPanel rightSide = new JPanel(new BorderLayout());
        rightSide.add(rightStack, BorderLayout.NORTH);

        JPanel forms = new JPanel(new GridLayout(1, 2, 15, 0));
        forms.add(leftSide);
        forms.add(rightSide);

        add(forms, BorderLayout.NORTH);

        updateSalaryState();
        refreshDropdowns();
    }

    private JPanel makeForm(String title, int rows) {

        JPanel form = new JPanel(new GridLayout(rows, 2, 8, 8));

        form.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder(title),
                        BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        return form;
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        Object src = e.getSource();

        if (src == cmbRole) {
            updateSalaryState();
            return;
        }

        if (src == btnAddPerson) {
            addPerson();
            return;
        }

        if (src == btnAssignManager) {
            assignSupervisor();
            return;
        }

        if (src == cmbFireManager) {
            updateSupervisedBankers();
            return;
        }

        if (src == btnFireBanker) {
            fireBanker();
        }
    }

    private void updateSalaryState() {

        boolean needsSalary =
                !"Customer".equals(cmbRole.getSelectedItem());

        txtSalary.setEnabled(needsSalary);
        lblSalary.setEnabled(needsSalary);

        if (!needsSalary) {
            txtSalary.setText("");
        }
    }

    private void addPerson() {

        String role = (String) cmbRole.getSelectedItem();

        try {

            int id = Integer.parseInt(
                    txtPersonId.getText().trim());

            String name = txtName.getText().trim();

            if (name.isEmpty()) {
                showError("Please enter a name.");
                return;
            }

            if (role.equals("Customer")) {

                bank.addCustomer(id, name);

            } else {

                double salary = Double.parseDouble(
                        txtSalary.getText().trim());

                if (role.equals("Banker")) {
                    bank.addBanker(id, name, salary);
                } else {
                    bank.addManager(id, name, salary);
                }
            }

            txtPersonId.setText("");
            txtName.setText("");
            txtSalary.setText("");

            refreshUI();

            JOptionPane.showMessageDialog(
                    this,
                    role + " added successfully.");

        } catch (NumberFormatException e) {

            showError("Please enter valid numeric values.");

        } catch (BankException e) {

            showError(e.getMessage());
        }
    }

    private void assignSupervisor() {

        Banker banker =
                (Banker) cmbAllBankers.getSelectedItem();

        Manager manager =
                (Manager) cmbAllManagers.getSelectedItem();

        if (banker == null || manager == null) {
            showError("Select both a banker and a manager.");
            return;
        }

        try {

            bank.assignBankerToManager(
                    banker.getId(),
                    manager.getId());

            refreshUI();

            JOptionPane.showMessageDialog(
                    this,
                    banker.getName()
                            + " assigned to "
                            + manager.getName());

        } catch (BankException e) {

            showError(e.getMessage());
        }
    }

    private void fireBanker() {

        Manager manager =
                (Manager) cmbFireManager.getSelectedItem();

        Banker banker =
                (Banker) cmbSupervisedBanker.getSelectedItem();

        if (manager == null || banker == null) {
            showError("Select a banker to fire.");
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Fire " + banker.getName() + "?",
                "Confirm",
                JOptionPane.YES_NO_OPTION);

        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            bank.fireBanker(
                    manager.getId(),
                    banker.getId());

            refreshUI();

            JOptionPane.showMessageDialog(
                    this,
                    banker.getName() + " has been fired.");

        } catch (BankException e) {

            showError(e.getMessage());
        }
    }

    private void refreshUI() {

        refreshDropdowns();
        dashboard.refresh();
    }

    public void refreshDropdowns() {

        cmbAllBankers.removeAllItems();
        cmbAllManagers.removeAllItems();
        cmbFireManager.removeAllItems();

        for (Person p : bank.getPeople()) {

            if (p instanceof Banker) {
                cmbAllBankers.addItem((Banker) p);
            }

            if (p instanceof Manager) {
                Manager m = (Manager) p;
                cmbAllManagers.addItem(m);
                cmbFireManager.addItem(m);
            }
        }

        updateSupervisedBankers();
    }

    private void updateSupervisedBankers() {

        cmbSupervisedBanker.removeAllItems();

        Manager manager =
                (Manager) cmbFireManager.getSelectedItem();

        if (manager == null) {
            return;
        }

        for (Banker banker : manager.getBankers()) {
            cmbSupervisedBanker.addItem(banker);
        }
    }

    private void showError(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Error",
                JOptionPane.ERROR_MESSAGE);
    }
}