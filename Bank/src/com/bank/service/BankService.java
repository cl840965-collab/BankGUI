package com.bank.service;
import com.bank.exception.*;
import com.bank.model.*;
import java.util.*;
import java.util.Scanner;
import java.util.StringTokenizer;
import java.io.*;
import java.io.FileNotFoundException;
import java.io.BufferedReader;

public class BankService {
    private ArrayList<Person> people;
    private ArrayList<BankAccount> accounts;

    public BankService() {
        people = new ArrayList<Person>();
        accounts = new ArrayList<BankAccount>();
    }

    public ArrayList<Person> getPeople() {
        ArrayList<Person> copy = new ArrayList<Person>();
        for (Person person : people) {
            copy.add(person);
        }
        return copy;
    }

    public ArrayList<BankAccount> getAccounts() {
        ArrayList<BankAccount> copy = new ArrayList<BankAccount>();
        for (BankAccount account : accounts) {
            copy.add(account);
        }
        return copy;
    }

    public Person findPerson(int id) {
        for (Person person : people) {
            if (person.getId() == id) {
                return person;
            }
        }
        return null;
    }

    public Customer findCustomer(int id) {
        Person person = findPerson(id);
        if (person instanceof Customer) {
            return (Customer) person;
        }
        return null;
    }

    public Banker findBanker(int id) {
        Person person = findPerson(id);
        if (person instanceof Banker) {
            return (Banker) person;
        }
        return null;
    }

    public Manager findManager(int id) {
        Person person = findPerson(id);
        if (person instanceof Manager) {
            return (Manager) person;
        }
        return null;
    }

    public BankAccount findAccount(int accountId) {
        for (BankAccount account : accounts) {
            if (account.getAccountId() == accountId) {
                return account;
            }
        }
        return null;
    }

    private void addPerson(Person person) throws BankException {
        if (findPerson(person.getId()) != null) {
            throw new BankException("Person ID already exists: " + person.getId());
        }
        people.add(person);
    }

    public void addCustomer(int id, String name) throws BankException {
        addPerson(new Customer(id, name));
    }

    public void addBanker(int id, String name, double salary) throws BankException {
        addPerson(new Banker(id, name, salary));
    }
    
    public void closeAccount(int customerId, int accountId) throws BankException {
        Customer customer = findCustomer(customerId);
        if (customer == null) {
            throw new BankException("Customer not found: " + customerId);
        }
        BankAccount account = findAccount(accountId);
        if (account == null) {
            throw new BankException("Account not found: " + accountId);
        }
        if (account.getOwner() != customer) {
            throw new BankException("Account " + accountId + " does not belong to customer " + customerId);
        }

        customer.removeAccount(account);   // also clears the account's owner
        accounts.remove(account);          // removes it from the bank's master list
}
    public void addManager(int id, String name, double salary) throws BankException {
        addPerson(new Manager(id, name, salary));
    }
    public Banker fireBanker(int managerId, int bankerId) throws BankException {
        Manager manager = findManager(managerId);
        if (manager == null) {
            throw new BankException("Manager not found: " + managerId);
        }
        Banker banker = findBanker(bankerId);
        if (banker == null) {
            throw new BankException("Banker not found: " + bankerId);
        }
        if (banker.getSupervisor() != manager) {
            throw new BankException("Banker " + bankerId + " does not report to manager " + managerId);
        }

        // Customers lose their dedicated banker
        for (Customer customer : banker.getClients()) {
            customer.setDedicatedBanker(null);
            banker.removeClient(customer);
        }

        // Break the manager/banker link on both sides
        manager.removeBanker(banker);
        banker.setSupervisor(null);

        // Remove the banker from the bank's list of people
        people.remove(banker);

        return banker;
}
    public void assignBankerToCustomer(int customerId, int bankerId) throws BankException {
    Customer customer = findCustomer(customerId);
    if (customer == null) {
        throw new BankException("Customer not found: " + customerId);
    }
    Banker banker = findBanker(bankerId);
    if (banker == null) {
        throw new BankException("Banker not found: " + bankerId);
    }

    // If the customer already has a dedicated banker, remove them from that banker's client list
    Banker oldBanker = customer.getDedicatedBanker();
    if (oldBanker != null) {
        oldBanker.removeClient(customer);
    }

    customer.setDedicatedBanker(banker);
    banker.addClient(customer);
}
    public void assignBankerToManager(int bankerId, int managerId) throws BankException {
    Banker banker = findBanker(bankerId);
    if (banker == null) {
        throw new BankException("Banker not found: " + bankerId);
    }
    Manager manager = findManager(managerId);
    if (manager == null) {
        throw new BankException("Manager not found: " + managerId);
    }

    // If the banker already has a supervisor, remove them from that manager's team
    Manager oldManager = banker.getSupervisor();
    if (oldManager != null) {
        throw new BankException("Banker already has a supervisor: " + oldManager.getId());
    }

    banker.setSupervisor(manager);
    manager.addBanker(banker);
}
    public BankAccount openAccount(int customerId, String type, int accountId, double balance, double extra1, double extra2) throws BankException {
        Customer customer = findCustomer(customerId);
        if (customer == null) {
            throw new BankException("Customer not found: " + customerId);
        }
        if (findAccount(accountId) != null) {
            throw new BankException("Account ID already exists: " + accountId);
        }

        BankAccount account;
        if (type.equalsIgnoreCase("Savings")) {
            account = new SavingsAccount(accountId, balance, extra1);
        } else if (type.equalsIgnoreCase("Checking")) {
            account = new CheckingAccount(accountId, balance, extra1);
        } else if (type.equalsIgnoreCase("Credit")) {
            account = new CreditAccount(accountId, balance, extra1, extra2);
        } else {
            throw new BankException("Unknown account type: " + type);
        }

        accounts.add(account);
        customer.addAccount(account); 
        return account;
    }
    public BankAccount deposit(int accountId, double amount) throws BankException {
    BankAccount account = findAccount(accountId);
    if (account == null) {
        throw new BankException("Account not found: " + accountId);
    }
    account.deposit(amount);
    return account;
}

    public BankAccount withdraw(int accountId, double amount) throws BankException {
        BankAccount account = findAccount(accountId);
        if (account == null) {
            throw new BankException("Account not found: " + accountId);
        }
        account.withdraw(amount);
        return account;
    }
    public void loadPeople(String filename) throws FileNotFoundException {
    Scanner file = new Scanner(new File(filename));

    while (file.hasNextLine()) {
        String line = file.nextLine().trim();
        if (line.isEmpty()) {
            continue;
        }

        StringTokenizer st = new StringTokenizer(line, ",");
        try {
            int id = Integer.parseInt(st.nextToken().trim());
            String name = st.nextToken().trim();
            String role = st.nextToken().trim();

            if (role.equalsIgnoreCase("Customer")) {
                addCustomer(id, name);
            } else if (role.equalsIgnoreCase("Manager")) {
                double salary = Double.parseDouble(st.nextToken().trim());
                addManager(id, name, salary);
            } else if (role.equalsIgnoreCase("Banker")) {
                double salary = Double.parseDouble(st.nextToken().trim());
                addBanker(id, name, salary);
            } else {
                System.out.println("Skipped unknown role (" + role + "): " + line);
            }
        } catch (BankException e) {
            System.out.println("Skipped person line (" + line + "): " + e.getMessage());
        } catch (NumberFormatException | NoSuchElementException e) {
            System.out.println("Skipped bad line: " + line);
        }
    }
    file.close();
}

public void loadAccounts(String filename) throws FileNotFoundException {
    Scanner file = new Scanner(new File(filename));

    while (file.hasNextLine()) {
        String line = file.nextLine().trim();
        if (line.isEmpty()) {
            continue;
        }

        StringTokenizer st = new StringTokenizer(line, ",");
        try {
            int accountId = Integer.parseInt(st.nextToken().trim());
            int customerId = Integer.parseInt(st.nextToken().trim());
            String type = st.nextToken().trim();
            double balance = Double.parseDouble(st.nextToken().trim());
            double extra1 = Double.parseDouble(st.nextToken().trim());
            double extra2 = Double.parseDouble(st.nextToken().trim());

            openAccount(customerId, type, accountId, balance, extra1, extra2);
        } catch (BankException e) {
            System.out.println("Skipped account line (" + line + "): " + e.getMessage());
        } catch (NumberFormatException | NoSuchElementException e) {
            System.out.println("Skipped bad line: " + line);
        }
    }
    file.close();
}
}