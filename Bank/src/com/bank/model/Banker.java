package com.bank.model;
import java.util.ArrayList;

public class Banker extends Employee {
    private ArrayList<Customer> clients;
    private Manager supervisor;

    public Banker(int id, String name, double salary) {
        super(id, name, salary);
        clients = new ArrayList<Customer>();
        supervisor = null;
    }

    public ArrayList<Customer> getClients() {
        ArrayList<Customer> copy = new ArrayList<Customer>();
        for (Customer customer : clients) {
            copy.add(customer);
        }
        return copy;
    }

    public Manager getSupervisor() {
        return supervisor;
    }

    public void setSupervisor(Manager manager) {
        supervisor = manager;
    }

    public void addClient(Customer customer) {
        if (customer == null) {
            return;
        }
        for (Customer existingCustomer : clients) {
            if (existingCustomer == customer) {
                return;
            }
        }
        clients.add(customer);
    }

    public void removeClient(Customer customer) {
        for (int i = 0; i < clients.size(); i++) {
            if (clients.get(i) == customer) {
                clients.remove(i);
                return;
            }
        }
    }

    @Override
    public void display() {
        System.out.println("Banker ID: " + getId() + " | Name: " + getName() + " | Salary: " + getSalary());
        if (supervisor == null) {
            System.out.println("Supervisor: none");
        } else {
            System.out.println("Supervisor: " + supervisor.getName());
        }
        System.out.println("Number of Clients: " + clients.size());
    }
}
