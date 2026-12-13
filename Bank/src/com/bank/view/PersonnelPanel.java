package com.bank.view;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;

import com.bank.exception.BankException;
import com.bank.model.*;
import com.bank.service.BankService;

public class PersonnelPanel extends JPanel implements ActionListener {
    private BankService bank;
    private DashboardPanel dashboard;   // refreshed after every change
    private boolean refreshing = false; // ignore combo events while the dropdowns are being refilled

    // Form A: Add Person
    private JLabel lblRole;
    private JComboBox<String> cmbRole;
    private JLabel lblPersonId;
    private JTextField txtPersonId;
    private JLabel lblName;
    private JTextField txtName;
    private JLabel lblSalary;
    private JTextField txtSalary;
    private JButton btnAddPerson;

    // Form B: Assign Supervision
    private JLabel lblAssignBanker;
    private JComboBox<Banker> cmbAllBankers;
    private JLabel lblAssignManager;
    private JComboBox<Manager> cmbAllManagers;
    private JButton btnAssignManager;

    // Form B: Fire Banker
    private JLabel lblFireManager;
    private JComboBox<Manager> cmbFireManager;
    private JLabel lblSupervisedBanker;
    private JComboBox<Banker> cmbSupervisedBanker;
    private JButton btnFireBanker;

    // Shows people in the dropdowns as "ID - Name" (for example "2006 - Fiona Miller")
    private ListCellRenderer<Object> personRenderer = new DefaultListCellRenderer() {
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Person) {
                Person p = (Person) value;
                setText(p.getId() + " - " + p.getName());
            }
            return this;
        }
    };

    public PersonnelPanel(BankService bank, DashboardPanel dashboard) {
        this.bank = bank;
        this.dashboard = dashboard;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // ---------- Form A: Add Person ----------
        JPanel formA = makeForm("Add Person", 5);
        lblRole = new JLabel("Role:");
        cmbRole = new JComboBox<String>(new String[]{"Customer", "Banker", "Manager"});
        cmbRole.addActionListener(this);
        lblPersonId = new JLabel("Person ID:");
        txtPersonId = new JTextField(15);
        lblName = new JLabel("Name:");
        txtName = new JTextField(15);
        lblSalary = new JLabel("Salary:");
        txtSalary = new JTextField(15);
        btnAddPerson = new JButton("Add Person");
        btnAddPerson.addActionListener(this);

        formA.add(lblRole);
        formA.add(cmbRole);
        formA.add(lblPersonId);
        formA.add(txtPersonId);
        formA.add(lblName);
        formA.add(txtName);
        formA.add(lblSalary);
        formA.add(txtSalary);
        formA.add(new JLabel());
        formA.add(btnAddPerson);

        // ---------- Form B: Assign Supervision ----------
        JPanel assignForm = makeForm("Assign Supervision", 3);
        lblAssignBanker = new JLabel("Banker:");
        cmbAllBankers = new JComboBox<Banker>();
        cmbAllBankers.setRenderer(personRenderer);
        lblAssignManager = new JLabel("Manager:");
        cmbAllManagers = new JComboBox<Manager>();
        cmbAllManagers.setRenderer(personRenderer);
        btnAssignManager = new JButton("Assign Supervisor");
        btnAssignManager.addActionListener(this);

        assignForm.add(lblAssignBanker);
        assignForm.add(cmbAllBankers);
        assignForm.add(lblAssignManager);
        assignForm.add(cmbAllManagers);
        assignForm.add(new JLabel());
        assignForm.add(btnAssignManager);

        // ---------- Form B: Fire Banker ----------
        JPanel fireForm = makeForm("Fire Banker", 3);
        lblFireManager = new JLabel("Manager:");
        cmbFireManager = new JComboBox<Manager>();
        cmbFireManager.setRenderer(personRenderer);
        cmbFireManager.addActionListener(this);
        lblSupervisedBanker = new JLabel("Supervised Banker:");
        cmbSupervisedBanker = new JComboBox<Banker>();
        cmbSupervisedBanker.setRenderer(personRenderer);
        btnFireBanker = new JButton("Fire Selected Banker");
        btnFireBanker.addActionListener(this);

        fireForm.add(lblFireManager);
        fireForm.add(cmbFireManager);
        fireForm.add(lblSupervisedBanker);
        fireForm.add(cmbSupervisedBanker);
        fireForm.add(new JLabel());
        fireForm.add(btnFireBanker);

        // ---------- Arrange: Form A on the left, the two Form B panels stacked on the right ----------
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
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(title),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        return form;
    }

    // ------------------------------------------------------------------
    // Events
    // ------------------------------------------------------------------
    public void actionPerformed(ActionEvent e) {
        if (refreshing) {
            return;
        }
        Object src = e.getSource();
        if (src == cmbRole) {
            updateSalaryState();
        } else if (src == btnAddPerson) {
            addPerson();
        } else if (src == btnAssignManager) {
            assignSupervisor();
        } else if (src == cmbFireManager) {
            loadSupervisedBankers();
        } else if (src == btnFireBanker) {
            fireBanker();
        }
    }

    // Customers have no salary: disable and clear the field. Bankers and Managers need one.
    private void updateSalaryState() {
        boolean needsSalary = !"Customer".equals(cmbRole.getSelectedItem());
        if (!needsSalary) {
            txtSalary.setText("");
        }
        txtSalary.setEnabled(needsSalary);
        lblSalary.setEnabled(needsSalary);
    }

    private void addPerson() {
        String role = (String) cmbRole.getSelectedItem();
        String idText = txtPersonId.getText().trim();
        String name = txtName.getText().trim();

        int id;
        try {
            id = Integer.parseInt(idText);
        } catch (NumberFormatException ex) {
            showError("Person ID must be a whole number.");
            return;
        }
        if (id <= 0) {
            showError("Person ID must be greater than zero.");
            return;
        }
        if (name.isEmpty()) {
            showError("Please enter a name.");
            return;
        }

        double salary = 0;
        if (!role.equals("Customer")) {
            try {
                salary = Double.parseDouble(txtSalary.getText().trim());
            } catch (NumberFormatException ex) {
                showError("A " + role + " needs a valid numeric salary.");
                return;
            }
            if (!(salary > 0) || Double.isInfinite(salary)) {
                showError("Salary must be a positive number.");
                return;
            }
        }

        try {
            if (role.equals("Customer")) {
                bank.addCustomer(id, name);
            } else if (role.equals("Banker")) {
                bank.addBanker(id, name, salary);
            } else {
                bank.addManager(id, name, salary);
            }
        } catch (BankException ex) {
            showError(ex.getMessage());
            return;
        }

        txtPersonId.setText("");
        txtName.setText("");
        txtSalary.setText("");
        refreshAll();
        JOptionPane.showMessageDialog(this, role + " added: " + id + " - " + name);
    }

    private void assignSupervisor() {
        Banker banker = (Banker) cmbAllBankers.getSelectedItem();
        Manager manager = (Manager) cmbAllManagers.getSelectedItem();
        if (banker == null || manager == null) {
            showError("Select a banker and a manager first. Add them above if the lists are empty.");
            return;
        }
        try {
            bank.assignBankerToManager(banker.getId(), manager.getId());
        } catch (BankException ex) {
            showError(ex.getMessage());
            return;
        }
        refreshAll();
        JOptionPane.showMessageDialog(this, banker.getName() + " now reports to " + manager.getName() + ".");
    }

    private void fireBanker() {
        Manager manager = (Manager) cmbFireManager.getSelectedItem();
        Banker banker = (Banker) cmbSupervisedBanker.getSelectedItem();
        if (manager == null) {
            showError("There is no manager to select.");
            return;
        }
        if (banker == null) {
            showError(manager.getName() + " does not supervise any bankers.");
            return;
        }

        int clients = banker.getClients().size();
        String warning = "Fire " + banker.getName() + " (ID " + banker.getId() + ")?";
        if (clients > 0) {
            warning += "\n" + clients + " customer(s) will lose their dedicated banker.";
        }
        int choice = JOptionPane.showConfirmDialog(this, warning, "Confirm Fire Banker",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            bank.fireBanker(manager.getId(), banker.getId());
        } catch (BankException ex) {
            showError(ex.getMessage());
            return;
        }
        refreshAll();
        JOptionPane.showMessageDialog(this, banker.getName() + " has been fired.");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    // ------------------------------------------------------------------
    // Dropdown handling
    // ------------------------------------------------------------------

    // Refills every dropdown and the Dashboard tables
    public void refreshAll() {
        refreshDropdowns();
        dashboard.refresh();
    }

    // Refills the four dropdowns from the bank (keeps the current selection when the person still exists)
    public void refreshDropdowns() {
        refreshing = true;

        ArrayList<Banker> bankers = new ArrayList<Banker>();
        ArrayList<Manager> managers = new ArrayList<Manager>();
        for (Person p : bank.getPeople()) {
            if (p instanceof Banker) {
                bankers.add((Banker) p);
            } else if (p instanceof Manager) {
                managers.add((Manager) p);
            }
        }
        fill(cmbAllBankers, bankers);
        fill(cmbAllManagers, managers);
        fill(cmbFireManager, managers);
        loadSupervisedBankers();

        refreshing = false;
    }

    // Repopulates cmbSupervisedBanker with only the bankers the selected manager supervises
    private void loadSupervisedBankers() {
        Manager manager = (Manager) cmbFireManager.getSelectedItem();
        ArrayList<Banker> supervised = new ArrayList<Banker>();
        if (manager != null) {
            supervised = manager.getBankers();
        }
        boolean wasRefreshing = refreshing;
        refreshing = true;
        fill(cmbSupervisedBanker, supervised);
        refreshing = wasRefreshing;
    }

    private <T extends Person> void fill(JComboBox<T> combo, ArrayList<T> items) {
        Person selected = (Person) combo.getSelectedItem();
        int selectedId = (selected == null) ? -1 : selected.getId();

        combo.removeAllItems();
        T toSelect = null;
        for (T item : items) {
            combo.addItem(item);
            if (item.getId() == selectedId) {
                toSelect = item;
            }
        }
        if (toSelect != null) {
            combo.setSelectedItem(toSelect);
        }
    }
}
