package models;

public class BankAccount {
    public static enum AccountType {CHECKING, SAVING};
    private static int idGenerator = 1;
    private int custId;
    private int accNum;
    private double balance;
    private AccountType type;
    private boolean frozen;

    public BankAccount(int accNum, int custId, double balance, AccountType type){
        this.accNum = accNum;
        this.custId = custId;
        this.balance = balance;
        this.type = type;
        this.frozen = false;
    }
    public BankAccount(int custId, double balance, AccountType type){
        this.accNum = idGenerator++;
        this.custId = custId;
        this.balance = balance;
        this.type = type;
        this.frozen = false;
    }

    //Getters and Setters
    public int getAccountNumber(){return accNum;}
    public double getBalance(){return balance;}
    public void setBalance(double balance){this.balance = balance;}
    public void setFrozen(boolean frozen){this.frozen = frozen;}
    public AccountType getType(){return type;}
    public int getCustId(){return custId;}
    public boolean isFrozen(){return frozen;}

    public boolean equals(BankAccount otherAcc){
        return this.accNum == otherAcc.getAccountNumber();
    }
}
