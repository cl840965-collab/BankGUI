package com.bank.model;
public class CheckingAccount extends BankAccount{
    private double overdraftLimit;

    public CheckingAccount(int accountId, double balance, double overdraftLimit) {
        super(accountId, balance);
        this.overdraftLimit = overdraftLimit;
    }

    public double getOverdraftLimit() {
        return overdraftLimit;
    }

    public void setOverdraftLimit(double overdraftLimit) {
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public double getAvailableFunds() {
        return getBalance() + overdraftLimit;
    }

    @Override
    public String getAccountType() {
        return "Checking";
    }

    @Override
    public void displayAccount() {
        System.out.printf("[Checking] Account #%d | Owner: %s | Balance: %s | Overdraft Limit: %s | Available: %s%n",
                getAccountId(), ownerText(), money(getBalance()), money(overdraftLimit), money(getAvailableFunds()));
    }
}