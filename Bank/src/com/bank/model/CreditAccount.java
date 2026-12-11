package com.bank.model;
import com.bank.exception.*;

public class CreditAccount extends BankAccount {
    private double creditLimit;
    private double interestRate;

    public CreditAccount(int accountId, double balance, double creditLimit, double interestRate) {
        super(accountId, balance);
        this.creditLimit = creditLimit;
        this.interestRate = interestRate;
    }

    public double getCreditLimit() {
        return creditLimit;
    }

    public double getInterestRate() {
        return interestRate;
    }

    @Override
    public double getAvailableFunds() {
        return creditLimit - getBalance();
    }

    @Override
    public double getNetValue() {
        return -getBalance();
    }

    @Override
    public void deposit(double amount) throws BankException {
        if (amount <= 0) {
            throw new BankException("Payment amount must be greater than zero.");
        }
        if (amount > getBalance()) {
            throw new BankException(String.format(
                    "Payment of $%,.2f is more than the amount owed ($%,.2f).", amount, getBalance()));
        }
        setBalance(getBalance() - amount);
        addTransaction(String.format("PAYMENT   -$%,.2f  -> owed $%,.2f", amount, getBalance()));
    }

    @Override
    public void withdraw(double amount) throws BankException {
        if (amount <= 0) {
            throw new BankException("Charge amount must be greater than zero.");
        }
        if (amount > getAvailableFunds()) {
            throw new BankException(String.format(
                    "Credit limit exceeded. Available credit: $%,.2f, requested: $%,.2f",
                    getAvailableFunds(), amount));
        }
        setBalance(getBalance() + amount);
        addTransaction(String.format("CHARGE    +$%,.2f  -> owed $%,.2f", amount, getBalance()));
    }

    @Override
    public String getAccountType() {
        return "Credit";
    }

    @Override
    public void displayAccount() {
        System.out.printf("[Credit]   Account #%d | Owner: %s | Owed: $%,.2f | Credit Limit: $%,.2f | Available Credit: $%,.2f | APR: %.2f%%%n",
                getAccountId(), ownerText(), getBalance(), creditLimit, getAvailableFunds(), interestRate * 100);
    }
}