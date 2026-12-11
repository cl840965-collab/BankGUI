package com.bank.model;
import java.util.ArrayList;
import com.bank.exception.*;

public abstract class BankAccount{
    private int accountId;
    private double balance;
    private Customer owner;
    private ArrayList<String> transactions;

    public BankAccount(int accountId, double balance) {
        this.accountId = accountId;
        this.balance = balance;
        this.owner = null;
        this.transactions = new ArrayList<>();
        this.transactions.add(String.format("OPEN      starting balance $%,.2f", balance));
    }

    public int getAccountId() {
        return accountId;
    }

    public double getBalance() {
        return balance;
    }

    protected void setBalance(double balance) {
        this.balance = balance;
    }

    public Customer getOwner() {
        return owner;
    }

    public void setOwner(Customer owner) {
        this.owner = owner;
    }

    protected void addTransaction(String text) {
        transactions.add(text);
    }

    public ArrayList<String> getTransactions() {
        return new ArrayList<>(transactions);
    }

    public void deposit(double amount) throws BankException {
        if (amount <= 0) {
            throw new BankException("Deposit amount must be greater than zero.");
        }
        balance += amount;
        addTransaction(String.format("DEPOSIT   +$%,.2f  -> balance $%,.2f", amount, balance));
    }

    public void withdraw(double amount) throws BankException {
        if (amount <= 0) {
            throw new BankException("Withdrawal amount must be greater than zero.");
        }
        if (amount > getAvailableFunds()) {
            throw new BankException(String.format(
                    "Insufficient funds. Available: $%,.2f, requested: $%,.2f",
                    getAvailableFunds(), amount));
        }
        balance -= amount;
        addTransaction(String.format("WITHDRAW  -$%,.2f  -> balance $%,.2f", amount, balance));
    }

    public double getAvailableFunds() {
        return balance;
    }

    public double getNetValue() {
        return balance;
    }

    public static String money(double amount) {
        return (amount < 0 ? "-" : "") + String.format("$%,.2f", Math.abs(amount));
    }

    protected String ownerText() {
        return (owner == null) ? "none" : owner.toString();
    }

    public abstract String getAccountType();

    public abstract void displayAccount();
}
