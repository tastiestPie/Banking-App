package models;

public class BankAccount {
    public static enum AccountType {CHECKING, SAVING};
    private static int idGenerator = 1;
    private int custId;
    private int accNum;
    private double balance;
    private AccountType type;

    public BankAccount(int accNum, int custId, double balance, AccountType type){
        this.accNum = accNum;
        this.custId = custId;
        this.balance = balance;
        this.type = type;
    }
    public BankAccount(int custId, double balance, AccountType type){
        this.accNum = idGenerator++;
        this.custId = custId;
        this.balance = balance;
        this.type = type;
    }

    //Getters and Setters
    public int getAccountNumber(){return accNum;}
    public double getBalance(){return balance;}
    public void setBalance(double balance){this.balance = balance;}
    public AccountType getType(){return type;}
    public int getCustId(){return custId;}

    public boolean equals(BankAccount otherAcc){
        return this.accNum == otherAcc.getAccountNumber();
    }
}
