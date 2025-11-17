import java.io.*;
import java.util.*;

class Transaction implements Serializable {
    private String type;
    private String category;
    private String description;
    private double amount;

    public Transaction(String type, String category, String description, double amount) {
        this.type = type;
        this.category = category;
        this.description = description;
        this.amount = amount;
    }

    public String getType() { return type; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }

    @Override
    public String toString() {
        return type + " - " + category + " - " + description + " - $" + amount;
    }
}

class FinanceManager {
    private List<Transaction> transactions;
    private static final String FILE_NAME = "transactions.dat";

    public FinanceManager() {
        transactions = loadTransactions();
    }

    public void addTransaction(String type, String category, String description, double amount) {
        transactions.add(new Transaction(type, category, description, amount));
        saveTransactions();
        System.out.println(type + " added successfully.");
    }

    public void viewSummary() {
        double totalIncome = 0, totalExpenses = 0;
        for (Transaction t : transactions) {
            if (t.getType().equalsIgnoreCase("Income")) {
                totalIncome += t.getAmount();
            } else {
                totalExpenses += t.getAmount();
            }
        }
        System.out.printf("Total Income: $%.2f\nTotal Expenses: $%.2f\nBalance: $%.2f\n", 
                          totalIncome, totalExpenses, (totalIncome - totalExpenses));
    }

    public void viewCategoryReport() {
        Map<String, Double> categoryReport = new HashMap<>();
        for (Transaction t : transactions) {
            categoryReport.put(t.getCategory(), categoryReport.getOrDefault(t.getCategory(), 0.0) + t.getAmount());
        }
        System.out.println("Category Report:");
        categoryReport.forEach((category, amount) -> System.out.printf("%s: $%.2f\n", category, amount));
    }

    private void saveTransactions() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(transactions);
        } catch (IOException e) {
            System.out.println("Error saving transactions: " + e.getMessage());
        }
    }

    private List<Transaction> loadTransactions() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            return (List<Transaction>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return new ArrayList<>();
        }
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        FinanceManager manager = new FinanceManager();
        
        while (true) {
            System.out.println("\n1. Add Income\n2. Add Expense\n3. View Summary\n4. View Category Report\n5. Exit");
            System.out.print("Choose an option: ");
            
            int choice;
            try {
                choice = scanner.nextInt();
                scanner.nextLine();
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number between 1-5.");
                scanner.nextLine();
                continue;
            }
            
            switch (choice) {
                case 1:
                case 2:
                    System.out.print("Enter amount: ");
                    double amount;
                    try {
                        amount = scanner.nextDouble();
                        scanner.nextLine();
                    } catch (InputMismatchException e) {
                        System.out.println("Invalid amount. Please enter a valid number.");
                        scanner.nextLine();
                        continue;
                    }
                    System.out.print("Enter category: ");
                    String category = scanner.nextLine();
                    System.out.print("Enter description: ");
                    String description = scanner.nextLine();
                    manager.addTransaction(choice == 1 ? "Income" : "Expense", category, description, amount);
                    break;
                case 3:
                    manager.viewSummary();
                    break;
                case 4:
                    manager.viewCategoryReport();
                    break;
                case 5:
                    System.out.println("Exiting...");
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }
}
