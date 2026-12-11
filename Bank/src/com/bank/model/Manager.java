package com.bank.model;
import java.util.ArrayList;

public class Manager extends Employee {
    private ArrayList<Banker> bankers;

    public Manager(int id, String name, double salary) {
        super(id, name, salary);
        bankers = new ArrayList<Banker>();
    }

    public ArrayList<Banker> getBankers() {
        ArrayList<Banker> copy = new ArrayList<Banker>();
        for (Banker banker : bankers) {
            copy.add(banker);
        }
        return copy;
    }

    public void addBanker(Banker banker) {
        if (banker == null) {
            return;
        }
        for (Banker existingBanker : bankers) {
            if (existingBanker == banker) {
                return;
            }
        }
        bankers.add(banker);
    }

    public void removeBanker(Banker banker) {
        for (int i = 0; i < bankers.size(); i++) {
            if (bankers.get(i) == banker) {
                bankers.remove(i);
                return;
            }
        }
    }

    @Override
    public void display() {
        System.out.println("Manager ID: " + getId() + " | Name: " + getName() + " | Salary: " + getSalary());
        System.out.println("Number of Bankers Supervised: " + bankers.size());
    }
}