package org.example;

import java.util.ArrayList;
import java.util.List;

public class Account {
    private String iban;
    private String accountName;
    private double balance;
    private String password;
    private String tckn;
    private List<String> history;

    public Account(String tckn, String iban, String accountName, double balance, String password) {
        this.tckn = tckn;
        this.iban = iban;
        this.accountName = accountName;
        this.balance = balance;
        this.password = password;

        this.history = new ArrayList<>();
        this.history.add("Account created. Balance: " + balance);
    }

    public boolean checkPassword(String password) {
        return this.password.equals(password);
    }
    public void deposit(double amount) {
        if (amount > 0) {
        balance += amount;
        history.add("Deposit Amount: " + amount + " | New Balance: " + balance);}
    }

    public void withdraw(double amount) {
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            history.add("Withdraw Amount: " + amount + " | New Balance: " + balance );
        } else
            System.out.println("Insufficient Balance");
    }

    public double getBalance() {
        return balance;
    }
    public String getIban() {
        return iban;
    }
    public String getAccountName() {
        return accountName;
    }
    public List<String> getHistory() {
        return history;
    }
    public String getPassword() { return password; }

    public String getTckn(){
        return tckn;
    }

}
