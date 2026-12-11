package com.bank.model;
import java.util.ArrayList;

public class Customer extends Person implements AccountHolder {
    private ArrayList<BankAccount> accounts;
    private Banker dedicatedBanker;

    public Customer(int id, String name) {
        super(id, name);
        accounts = new ArrayList<BankAccount>();
        dedicatedBanker = null;
    }

    public ArrayList<BankAccount> getAccounts() {
        ArrayList<BankAccount> copy = new ArrayList<BankAccount>();
        for (BankAccount account : accounts) {
            copy.add(account);
        }
        return copy;
    }

    public Banker getDedicatedBanker() {
        return dedicatedBanker;
    }

    public void setDedicatedBanker(Banker banker) {
        dedicatedBanker = banker;
    }

    @Override
    public void addAccount(BankAccount account) {
        if (account == null) {
            return;
        }
        if (account.getOwner() != null && account.getOwner() != this) {
            return;
        }
        for (BankAccount existingAccount : accounts) {
            if (existingAccount == account) {
                return;
            }
        }
        accounts.add(account);
        account.setOwner(this);
    }

    @Override
    public void removeAccount(BankAccount account) {
        for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i) == account) {
                accounts.remove(i);
                if (account.getOwner() == this) {
                    account.setOwner(null);
                }
                return;
            }
        }
    }

    @Override
    public void display() {
        System.out.println("Customer ID: " + getId() + " | Name: " + getName());
        if (dedicatedBanker == null) {
            System.out.println("Dedicated Banker: none");
        } else {
            System.out.println("Dedicated Banker: " + dedicatedBanker.getName());
        }
        System.out.println("Number of Accounts: " + accounts.size());
    }
}
