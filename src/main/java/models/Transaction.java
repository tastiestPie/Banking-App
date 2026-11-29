package models;
import java.time.LocalDate;

public class Transaction {
    public static enum TransactionType {WITHDRAWAL, DEPOSIT, TRANSFER};
    private static int idGenerator = 1;
    private int transId;
    private int accNum;
    private TransactionType type;
    private LocalDate date;
    private double amount;
    private double resBalance;

    public Transaction(int transId, int accNum, TransactionType type, LocalDate date, double amount, double resBalance){
        this.transId = transId;
        this.accNum = accNum;
        this.type = type;
        this.date = date;
        this.amount = amount;
        this.resBalance = resBalance;
    }
    public Transaction(int accNum, TransactionType type, LocalDate date, double amount, double resBalance){
        this.transId = idGenerator++;
        this.accNum = accNum;
        this.type = type;
        this.date = date;
        this.amount = amount;
        this.resBalance = resBalance;
    }

    //Getters and Setters
    public int getTransactionId(){return transId;}    
    public TransactionType getTransactionType(){return type;}
    public LocalDate getTransactionDate(){return date;}
    public int getAccountNumber(){return accNum;}
    public double getTransactionAmount(){return amount ;}
    public double getRemainingBalance(){return resBalance;}

    public String toString(){return "Transaction ID: " + transId + ", Account Number: " + accNum + 
    ", Date: " + date + ", Type: " + type  + ", Amount: " + amount + ", Remaining Balance: " + resBalance;}
}
