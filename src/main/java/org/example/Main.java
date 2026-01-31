package org.example;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Bank bank = new Bank();
        Scanner scanner = new Scanner(System.in);

        Account currentUser = null;

        System.out.println("=== WELCOME TO JAVA BANK ATM SYSTEM ===");

        while (true) {
            if (currentUser == null) {
                System.out.println("\n--- LOGIN SCREEN ---");
                System.out.println("1. Login");
                System.out.println("2. Create New Account");
                System.out.println("0. Exit");
                System.out.print("Your Choice: ");

                int choice = scanner.nextInt();
                scanner.nextLine(); // Clear buffer

                if (choice == 0) {
                    System.out.println("Have a nice day...");
                    break;
                } else if (choice == 1) {
                    System.out.print("TC No: ");
                    String id = scanner.nextLine();
                    System.out.print("Password: ");
                    String pass = scanner.nextLine();

                    currentUser = bank.login(id, pass);

                    if (currentUser != null) {
                        System.out.println("Login Successful! Welcome " + currentUser.getAccountName());
                    } else {
                        System.out.println("ERROR: TC Number or Password!");
                    }
                } else if (choice == 2) {
                    System.out.print("Full Name: ");
                    String name = scanner.nextLine();
                    System.out.print("TC Number: ");

                    while (true) {
                        String id = scanner.nextLine();
                        if (Validator.isTcValid(id)) {
                            System.out.print("Set Password: ");
                            String pass = scanner.nextLine();
                            Account newAcc = new Account(id, null, name, 0.0, pass);

                            bank.addAccount(newAcc);
                            break;
                        } else {
                            System.out.println("ERROR: Please enter a valid TC Number!");
                            System.out.print("Tc: ");
                        }
                    }

                    System.out.println("Account created successfully! You can login now.");
                }

            } else {
                System.out.println("\n--- USER DASHBOARD (" + currentUser.getAccountName() + ") ---");
                System.out.println("1. Check Balance");
                System.out.println("2. Deposit Money");
                System.out.println("3. Withdraw Money");
                System.out.println("4. Transaction History");
                System.out.println("5. Transfer Money");
                System.out.println("6. Account Information");
                System.out.println("9. Logout");
                System.out.print("Select Operation: ");

                int choice = scanner.nextInt();
                scanner.nextLine(); // Clear buffer

                switch (choice) {
                    case 1:
                        System.out.println("Current Balance: " + currentUser.getBalance() + " $");
                        break;
                    case 2:
                        System.out.print("Amount to Deposit: ");
                        double depAmount = scanner.nextDouble();

                        if (!Validator.isAmountValid(depAmount)) {
                            System.out.println("Error: Amount can't be lower than 0.");
                            break;
                        }

                        currentUser.deposit(depAmount);
                        bank.updateBalance(currentUser.getIban(), currentUser.getBalance());
                        bank.addTransactionToDB(currentUser.getIban(), depAmount, "DEPOSIT");

                        System.out.println("Transaction Completed & Saved.");
                        break;
                    case 3:
                        System.out.print("Amount to Withdraw: ");
                        double withAmount = scanner.nextDouble();

                        if (!Validator.isAmountValid(withAmount)) {
                            System.out.println("Error: Amount can't be lower than 0.");
                            break;
                        }
                        if (withAmount > currentUser.getBalance()) {
                            System.out.println("Error: Insufficient balance.");
                            break;
                        }
                        currentUser.withdraw(withAmount);
                        bank.updateBalance(currentUser.getIban(), currentUser.getBalance());
                        bank.addTransactionToDB(currentUser.getIban(), withAmount, "WITHDRAW");

                        break;
                    case 4:
                        System.out.println("--- Transaction History (DB) ---");
                        List<String> dbHistory = bank.getTransactionsFromDB(currentUser.getIban());

                        for (String log : dbHistory) {
                            System.out.println(log);
                        }
                        break;
                    case 5:
                        System.out.println("Transfer Yapılacak IBAN'ı Girin:");
                        String targetIban = scanner.next();

                        Account targetAccount = bank.getAccount(targetIban);

                        if (targetAccount == null) {
                            System.out.println("Error: There is no account with the IBAN " + targetIban);
                        } else if (targetAccount.getIban().equals(currentUser.getIban())) {
                            System.out.println("Error: Account number is the same as current account");
                        } else {
                            System.out.print("Amount to send: ");
                            double transferAmount = scanner.nextDouble();

                            if (!Validator.isAmountValid(transferAmount)) {
                                System.out.println("Error: Amount can't be lower than 0.");
                                break;
                            }
                            boolean result = bank.transferMoney(currentUser.getIban(), targetIban, transferAmount);

                            if (result) {
                                currentUser.withdraw(transferAmount);
                                System.out.println("Transfer successful!");
                            } else {
                                System.out.println("Transfer unsuccessful!");
                            }
                        }
                        break;
                    case 6:
                        System.out.println("IBAN: " + currentUser.getIban());
                        break;
                    case 9:
                        currentUser = null;
                        System.out.println("Logged out. Returning to main menu...");
                        break;
                    default:
                        System.out.println("Invalid Operation.");
                }
            }
        }
    }
}