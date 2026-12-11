package com.bank.app;
import java.util.ArrayList;
import com.bank.model.*;
import java.util.Scanner;
import com.bank.service.*;                
import com.bank.exception.BankException;            
import java.util.InputMismatchException;            
import java.io.FileNotFoundException;               


public class Main {
    // COMPILE: javac -d bin src/com/bank/exception/*.java src/com/bank/model/*.java src/com/bank/app/*.java src/com/bank/service/*.java
    // RUN: java -cp bin com.bank.app.Main
    public static void main(String[] args) {
        BankService bank = new BankService();
        Scanner scanner = new Scanner(System.in);

        try {
           bank.loadPeople("/workspaces/BankGUI/Bank/data/Bank_Employee.csv");
           bank.loadPeople("/workspaces/BankGUI/Bank/data/Bank_Customer.csv");
           bank.loadAccounts("/workspaces/BankGUI/Bank/data/Bank_Account.csv");
        } catch (FileNotFoundException e) {
            System.out.println("Could not find data file: " + e.getMessage());
        }

        int choice = 0;                             
        while (choice != 15) {
        System.out.println("-- HR & Personnel Management --");
        System.out.println("\t1.Add Customer");
        System.out.println("\t2.Add Banker");
        System.out.println("\t3.Add Manager");
        System.out.println("\t4.Assign Banker to Manager");
        System.out.println("\t5.Fire Banker");
        System.out.println("--Customer & Account Management --");
        System.out.println("\t6.Open Bank Account");
        System.out.println("\t7.Close Bank Account");
        System.out.println("\t8.Assign/Change Dedicated Banker");
        System.out.println("\t9.Deposit Funds");
        System.out.println("\t10.Withdraw Funds");
        System.out.println("--Analytics & Views --");
        System.out.println("\t11.Display All People");
        System.out.println("\t12.Display All Bank Accounts");
        System.out.println("\t13.Search Person by ID");
        System.out.println("\t14.Search Account by ID");
        System.out.println("\t15.Exit");
        System.out.print("Enter your choice: ");
        try {
        choice = scanner.nextInt();
        if (choice == 1) {
            System.out.print("Enter Customer Name: ");
            String name = scanner.next();
            System.out.print("Enter Customer ID: ");
            int id = scanner.nextInt();
            bank.addCustomer(id, name);
            System.out.println("Customer added successfully!");
        }
        if (choice == 2) {
            System.out.print("Enter Banker ID: ");
            int id = scanner.nextInt();
            System.out.print("Enter Banker Name: ");
            String name = scanner.next();
            System.out.print("Enter Banker Salary: ");
            double salary = scanner.nextDouble();
            bank.addBanker(id, name, salary);
            System.out.println("Banker added successfully!");
        }
        if (choice == 3) {
            System.out.print("Enter Manager ID: ");
            int id = scanner.nextInt();
            System.out.print("Enter Manager Name: ");
            String name = scanner.next();
            System.out.print("Enter Manager Salary: ");
            double salary = scanner.nextDouble();
            bank.addManager(id, name, salary);
            System.out.println("Manager added successfully!");
        }
        if (choice == 4) {
            System.out.print("Enter Banker ID: ");
            int bankerId = scanner.nextInt();
            System.out.print("Enter Manager ID: ");
            int managerId = scanner.nextInt();
            bank.assignBankerToManager(bankerId, managerId);
            System.out.println("Banker assigned to manager successfully!");
        }
        if (choice == 5) {
            System.out.print("Enter Banker ID to fire: ");
            int bankerId = scanner.nextInt();
            System.out.print("Enter Manager ID: ");
            int managerId = scanner.nextInt();
            bank.fireBanker(managerId, bankerId);
            System.out.println("Banker fired successfully!");
        }
        if (choice == 6) {
            System.out.print("Enter Customer ID: ");
            int customerId = scanner.nextInt();
            System.out.print("Enter Account Type (Savings/Checking/Credit): ");
            String type = scanner.next();
            System.out.print("Enter New Account ID: ");
            int accountId = scanner.nextInt();
            double balance = 0;
            double extra1 = 0;
            double extra2 = 0;
            if (type.equalsIgnoreCase("Savings")) {
                System.out.print("Enter Starting Balance: ");
                balance = scanner.nextDouble();
                System.out.print("Enter Interest Rate (example 0.025): ");
                extra1 = scanner.nextDouble();
            } else if (type.equalsIgnoreCase("Checking")) {
                System.out.print("Enter Starting Balance: ");
                balance = scanner.nextDouble();
                System.out.print("Enter Overdraft Limit: ");
                extra1 = scanner.nextDouble();
            } else if (type.equalsIgnoreCase("Credit")) {
                System.out.print("Enter Amount Owed (usually 0): ");
                balance = scanner.nextDouble();
                System.out.print("Enter Credit Limit: ");
                extra1 = scanner.nextDouble();
                System.out.print("Enter APR (example 0.18): ");
                extra2 = scanner.nextDouble();
            }
            BankAccount account = bank.openAccount(customerId, type, accountId, balance, extra1, extra2);
            System.out.println("Account opened successfully!");
            account.displayAccount();
            }
            if (choice == 7) {
                System.out.print("Enter Customer ID: ");
                int customerId = scanner.nextInt();
                System.out.print("Enter Account ID to close: ");
                int accountId = scanner.nextInt();
                bank.closeAccount(customerId, accountId);
                System.out.println("Account closed successfully!");
            }
            if (choice == 8) {
                System.out.print("Enter Customer ID: ");
                int customerId = scanner.nextInt();
                System.out.print("Enter Banker ID: ");
                int bankerId = scanner.nextInt();
                bank.assignBankerToCustomer(customerId, bankerId);
                System.out.println("Dedicated banker assigned successfully!");
            }
            if (choice == 9) {
                System.out.print("Enter Account ID: ");
                int accountId = scanner.nextInt();
                System.out.print("Enter Amount to Deposit: ");
                double amount = scanner.nextDouble();
                BankAccount account = bank.deposit(accountId, amount);
                System.out.println("Deposit successful!");
                account.displayAccount();
            }
            if (choice == 10) {
                System.out.print("Enter Account ID: ");
                int accountId = scanner.nextInt();
                System.out.print("Enter Amount to Withdraw: ");
                double amount = scanner.nextDouble();
                BankAccount account = bank.withdraw(accountId, amount);
                System.out.println("Withdrawal successful!");
                account.displayAccount();
            }
            if (choice == 11) {
                ArrayList<Person> people = bank.getPeople();
                for (Person p : people) {
                    p.display();
                    System.out.println();
                }
            }
            if (choice == 12) {
                ArrayList<BankAccount> accounts = bank.getAccounts();
                for (BankAccount c : accounts) {
                    c.displayAccount();
                    System.out.println();
                }
            }
            if (choice == 13) {
                System.out.print("Enter Person ID to search: ");
                int personId = scanner.nextInt();
                Person person = bank.findPerson(personId);
                if (person != null) {
                    person.display();
                } else {
                    System.out.println("Person not found.");
                }
            }
            if (choice == 14) {
                System.out.print("Enter Account ID to search: ");
                int accountId = scanner.nextInt();
                BankAccount account = bank.findAccount(accountId);
                if (account != null) {
                    account.displayAccount();
                } else {
                    System.out.println("Account not found.");
                }
            }
            if (choice == 15) {
                System.out.println("Exiting the application. Goodbye!");
            }
            } catch (BankException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (InputMismatchException e) {
                System.out.println("Error: please enter a number.");
                scanner.nextLine();
            }
            System.out.println();
            }
    }
}