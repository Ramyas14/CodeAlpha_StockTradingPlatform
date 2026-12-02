package com.codealpha.stocktradingplatform;

import java.util.*;

class Stock {
    String symbol;
    String name;
    double price;

    Stock(String symbol, String name, double price) {
        this.symbol = symbol;
        this.name = name;
        this.price = price;
    }
}

class Holding {
    int quantity;
    double totalCost;

    Holding(int quantity, double totalCost) {
        this.quantity = quantity;
        this.totalCost = totalCost;
    }
}

class Transaction {
    String type;
    String stock;
    int quantity;
    double price;
    Date date;

    Transaction(String type, String stock, int quantity, double price) {
        this.type = type;
        this.stock = stock;
        this.quantity = quantity;
        this.price = price;
        this.date = new Date();
    }

    void display() {
        System.out.println(type + " | " + stock
                + " | Quantity: " + quantity
                + " | Price: Rs." + String.format("%.2f", price)
                + " | " + date);
    }
}

class User {
    String name;
    double balance = 100000;
    double realizedProfit = 0;

    Map<String, Holding> portfolio = new HashMap<>();
    ArrayList<Transaction> transactions = new ArrayList<>();
    ArrayList<String> performanceHistory = new ArrayList<>();

    User(String name) {
        this.name = name;
    }
}

public class StockTradingPlatform {

    static Scanner sc = new Scanner(System.in);

    static ArrayList<Stock> market = new ArrayList<>();

    static User user = new User("Ramya");

    public static void main(String[] args) {

        market.add(new Stock("TCS", "Tata Consultancy Services", 3500));
        market.add(new Stock("INFY", "Infosys", 1800));
        market.add(new Stock("WIPRO", "Wipro", 550));
        market.add(new Stock("HDFC", "HDFC Bank", 1700));
        market.add(new Stock("RELI", "Reliance Industries", 1400));

        savePerformance();

        int choice;

        do {
            System.out.println("\n===== STOCK TRADING PLATFORM =====");
            System.out.println("Welcome, " + user.name);
            System.out.println("1. Display Market Stocks");
            System.out.println("2. Buy Stocks");
            System.out.println("3. Sell Stocks");
            System.out.println("4. View Portfolio");
            System.out.println("5. View Transaction History");
            System.out.println("6. Update Market Prices");
            System.out.println("7. View Performance History");
            System.out.println("8. Exit");
            System.out.print("Enter your choice: ");

            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    displayMarket();
                    break;

                case 2:
                    buyStock();
                    break;

                case 3:
                    sellStock();
                    break;

                case 4:
                    viewPortfolio();
                    break;

                case 5:
                    viewTransactions();
                    break;

                case 6:
                    updateMarket();
                    break;

                case 7:
                    viewPerformance();
                    break;

                case 8:
                    System.out.println("Thank you for using Stock Trading Platform!");
                    break;

                default:
                    System.out.println("Invalid choice! Try again.");
            }

        } while (choice != 8);

        sc.close();
    }

    static void displayMarket() {

        System.out.println("\n===== MARKET STOCKS =====");

        System.out.printf("%-10s %-30s %-15s%n",
                "Symbol", "Company", "Price");

        for (Stock s : market) {
            System.out.printf("%-10s %-30s Rs.%-12.2f%n",
                    s.symbol, s.name, s.price);
        }

        System.out.printf("\nAvailable Balance: Rs.%.2f%n", user.balance);
    }

    static Stock findStock(String symbol) {

        for (Stock s : market) {
            if (s.symbol.equalsIgnoreCase(symbol)) {
                return s;
            }
        }

        return null;
    }

    static void buyStock() {

        displayMarket();

        System.out.print("\nEnter stock symbol to buy: ");
        String symbol = sc.next();

        Stock stock = findStock(symbol);

        if (stock == null) {
            System.out.println("Stock not found!");
            return;
        }

        System.out.print("Enter quantity: ");
        int quantity = sc.nextInt();

        if (quantity <= 0) {
            System.out.println("Invalid quantity!");
            return;
        }

        double total = stock.price * quantity;

        if (total > user.balance) {
            System.out.println("Insufficient balance!");
            return;
        }

        user.balance -= total;

        Holding holding = user.portfolio.get(stock.symbol);

        if (holding == null) {
            user.portfolio.put(stock.symbol,
                    new Holding(quantity, total));
        } else {
            holding.quantity += quantity;
            holding.totalCost += total;
        }

        user.transactions.add(
                new Transaction("BUY", stock.symbol, quantity, stock.price));

        savePerformance();

        System.out.println("Stock purchased successfully!");
        System.out.printf("Total Amount: Rs.%.2f%n", total);
    }

    static void sellStock() {

        System.out.print("\nEnter stock symbol to sell: ");
        String symbol = sc.next();

        Stock stock = findStock(symbol);

        if (stock == null) {
            System.out.println("Stock not found!");
            return;
        }

        Holding holding = user.portfolio.get(stock.symbol);

        if (holding == null || holding.quantity == 0) {
            System.out.println("You do not own this stock!");
            return;
        }

        System.out.print("Enter quantity to sell: ");
        int quantity = sc.nextInt();

        if (quantity <= 0 || quantity > holding.quantity) {
            System.out.println("Invalid quantity!");
            return;
        }

        double averageCost = holding.totalCost / holding.quantity;

        double sellingAmount = stock.price * quantity;

        double costAmount = averageCost * quantity;

        double profit = sellingAmount - costAmount;

        user.balance += sellingAmount;
        user.realizedProfit += profit;

        holding.quantity -= quantity;
        holding.totalCost -= costAmount;

        if (holding.quantity == 0) {
            user.portfolio.remove(stock.symbol);
        }

        user.transactions.add(
                new Transaction("SELL", stock.symbol, quantity, stock.price));

        savePerformance();

        System.out.println("Stock sold successfully!");
        System.out.printf("Selling Amount: Rs.%.2f%n", sellingAmount);
        System.out.printf("Profit/Loss: Rs.%.2f%n", profit);
    }

    static void viewPortfolio() {

        System.out.println("\n===== MY PORTFOLIO =====");

        double invested = 0;
        double currentValue = 0;

        System.out.printf("%-10s %-12s %-15s %-15s%n",
                "Stock", "Quantity", "Invested", "Current Value");

        for (String symbol : user.portfolio.keySet()) {

            Holding h = user.portfolio.get(symbol);
            Stock s = findStock(symbol);

            double value = s.price * h.quantity;

            invested += h.totalCost;
            currentValue += value;

            System.out.printf("%-10s %-12d Rs.%-12.2f Rs.%-12.2f%n",
                    symbol, h.quantity, h.totalCost, value);
        }

        System.out.printf("\nAvailable Balance: Rs.%.2f%n", user.balance);
        System.out.printf("Total Invested: Rs.%.2f%n", invested);
        System.out.printf("Current Stock Value: Rs.%.2f%n", currentValue);
        System.out.printf("Unrealized Profit/Loss: Rs.%.2f%n",
                currentValue - invested);
        System.out.printf("Realized Profit/Loss: Rs.%.2f%n",
                user.realizedProfit);
        System.out.printf("Total Portfolio Value: Rs.%.2f%n",
                user.balance + currentValue);
    }

    static void viewTransactions() {

        System.out.println("\n===== TRANSACTION HISTORY =====");

        if (user.transactions.isEmpty()) {
            System.out.println("No transactions available.");
            return;
        }

        for (Transaction t : user.transactions) {
            t.display();
        }
    }

    static void updateMarket() {

        Random random = new Random();

        System.out.println("\n===== UPDATED MARKET PRICES =====");

        for (Stock s : market) {

            double change = (random.nextDouble() * 0.10) - 0.05;

            s.price = s.price * (1 + change);

            System.out.printf("%s : Rs.%.2f%n", s.symbol, s.price);
        }

        savePerformance();

        System.out.println("Market prices updated successfully!");
    }

    static void savePerformance() {

        double totalValue = user.balance;

        for (String symbol : user.portfolio.keySet()) {

            Holding h = user.portfolio.get(symbol);
            Stock s = findStock(symbol);

            totalValue += h.quantity * s.price;
        }

        user.performanceHistory.add(
                new Date() + " | Portfolio Value: Rs."
                + String.format("%.2f", totalValue));
    }

    static void viewPerformance() {

        System.out.println("\n===== PORTFOLIO PERFORMANCE HISTORY =====");

        for (String record : user.performanceHistory) {
            System.out.println(record);
        }
    }
}
