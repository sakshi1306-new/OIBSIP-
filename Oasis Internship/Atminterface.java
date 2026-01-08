import java.util.ArrayList;
import java.util.Scanner;

// Class 1: Transaction
class Transaction {
    String type;
    double amount;
    String details;

    public Transaction(String type, double amount, String details) {
        this.type = type;
        this.amount = amount;
        this.details = details;
    }

    @Override
    public String toString() {
        return type + " | Amount: " + amount + " | " + details;
    }
}

// Class 2: User
class User {
    private String userId;
    private String pin;
    private double balance;
    private ArrayList<Transaction> transactions;

    public User(String userId, String pin, double balance) {
        this.userId = userId;
        this.pin = pin;
        this.balance = balance;
        this.transactions = new ArrayList<>();
    }

    public String getUserId() { return userId; }
    public boolean checkPIN(String inputPin) { return this.pin.equals(inputPin); }
    public void setPIN(String newPIN) { this.pin = newPIN; }
    public double getBalance() { return balance; }

    public void deposit(double amount) {
        balance += amount;
        transactions.add(new Transaction("Deposit", amount, "Self Deposit"));
    }

    public boolean withdraw(double amount) {
        if (amount > balance) {
            return false;
        }
        balance -= amount;
        transactions.add(new Transaction("Withdrawal", amount, "Self Withdrawal"));
        return true;
    }

    public boolean transfer(User recipient, double amount) {
        if (amount > balance) return false;
        balance -= amount;
        recipient.balance += amount;
        transactions.add(new Transaction("Transfer", amount, "To " + recipient.getUserId()));
        recipient.transactions.add(new Transaction("Transfer", amount, "From " + this.userId));
        return true;
    }

    public void printTransactions() {
        System.out.println("\n--- Transaction History for " + userId + " ---");
        if (transactions.isEmpty()) {
            System.out.println("No transactions yet.");
        } else {
            for (Transaction t : transactions) {
                System.out.println(t);
            }
        }
        System.out.println("-----------------------------------\n");
    }
}

// Class 3: ATM
class ATM {
    private User currentUser;
    private Bank bank;

    public ATM(Bank bank) {
        this.bank = bank;
    }

    public boolean login(String userId, String pin) {
        User user = bank.getUser(userId);
        if (user != null && user.checkPIN(pin)) {
            currentUser = user;
            return true;
        }
        return false;
    }

    public void logout() {
        currentUser = null;
    }

    public void deposit(double amount) {
        currentUser.deposit(amount);
        System.out.println("Deposit successful. Current balance: " + currentUser.getBalance());
    }

    public void withdraw(double amount) {
        if (currentUser.withdraw(amount)) {
            System.out.println("Withdrawal successful. Current balance: " + currentUser.getBalance());
        } else {
            System.out.println("Insufficient balance!");
        }
    }

    public void transfer(String recipientId, double amount) {
        User recipient = bank.getUser(recipientId);
        if (recipient == null) {
            System.out.println("Recipient not found!");
            return;
        }
        if (currentUser.transfer(recipient, amount)) {
            System.out.println("Transfer successful. Current balance: " + currentUser.getBalance());
        } else {
            System.out.println("Insufficient balance!");
        }
    }

    public void printTransactions() {
        currentUser.printTransactions();
    }

    public void changePIN(String newPIN) {
        currentUser.setPIN(newPIN);
        System.out.println("PIN changed successfully!");
    }
}

// Class 4: Bank
class Bank {
    private ArrayList<User> users;

    public Bank() {
        users = new ArrayList<>();
    }

    public void addUser(User user) {
        users.add(user);
    }

    public User getUser(String userId) {
        for (User u : users) {
            if (u.getUserId().equals(userId)) return u;
        }
        return null;
    }
}

// Class 5: Atminterface (Main)
public class Atminterface {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // Setup bank with some users
        Bank bank = new Bank();
        bank.addUser(new User("user1", "1111", 5000));
        bank.addUser(new User("user2", "2222", 3000));

        ATM atm = new ATM(bank);

        System.out.println("=== Welcome to the ATM System ===");
        boolean authenticated = false;
        int attempts = 0;

        while (!authenticated && attempts < 3) {
            System.out.print("Enter User ID: ");
            String userId = sc.nextLine();
            System.out.print("Enter PIN: ");
            String pin = sc.nextLine();
            if (atm.login(userId, pin)) {
                authenticated = true;
                System.out.println("Login successful! Welcome, " + userId);
            } else {
                System.out.println("Invalid User ID or PIN.");
                attempts++;
            }
        }

        if (!authenticated) {
            System.out.println("Too many attempts. Exiting...");
            sc.close();
            return;
        }

        int choice;
        do {
            System.out.println("\nATM Menu:");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Transfer");
            System.out.println("4. Transaction History");
            System.out.println("5. Change PIN");
            System.out.println("6. Quit");
            System.out.print("Choose an option: ");
            choice = sc.nextInt();
            sc.nextLine(); // Consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter amount to deposit: ");
                    double depositAmount = sc.nextDouble();
                    atm.deposit(depositAmount);
                    break;
                case 2:
                    System.out.print("Enter amount to withdraw: ");
                    double withdrawAmount = sc.nextDouble();
                    atm.withdraw(withdrawAmount);
                    break;
                case 3:
                    System.out.print("Enter recipient User ID: ");
                    String recipientId = sc.nextLine();
                    System.out.print("Enter amount to transfer: ");
                    double transferAmount = sc.nextDouble();
                    atm.transfer(recipientId, transferAmount);
                    break;
                case 4:
                    atm.printTransactions();
                    break;
                case 5:
                    System.out.print("Enter new PIN: ");
                    String newPIN = sc.nextLine();
                    atm.changePIN(newPIN);
                    break;
                case 6:
                    atm.logout();
                    System.out.println("Thank you for using ATM. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        } while (choice != 6);

        sc.close();
    }
}
