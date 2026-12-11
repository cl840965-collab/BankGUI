package com.bank.model;
public class SavingsAccount extends BankAccount{
    private double interestRate;

    public SavingsAccount(int accountId, double balance, double interestRate) {
        super(accountId, balance);
        this.interestRate = interestRate;
    }

    public double getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(double interestRate) {
        this.interestRate = interestRate;
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }

    @Override
    public void displayAccount() {
        System.out.printf("[Savings]  Account #%d | Owner: %s | Balance: $%,.2f | Interest Rate: %.2f%%%n",
                getAccountId(), ownerText(), getBalance(), interestRate * 100);
    }
}