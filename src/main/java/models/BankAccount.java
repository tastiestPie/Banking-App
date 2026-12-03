package models;

public class BankAccount {
    public static enum AccountType {CHECKING, SAVING};
    private int custId;
    private int accNum;
    private double balance;
    private AccountType type;
    private boolean frozen;

    public BankAccount(int accNum, int custId, double balance, AccountType type, boolean frozen){
        this.accNum = accNum;
        this.custId = custId;
        this.balance = balance;
        this.type = type;
        this.frozen = frozen;
    }
    //used for inserting into db
    public BankAccount(int custId, double balance, AccountType type){
        this.accNum = -1; //custId will be auto incremented in db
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

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof BankAccount otherAcc)) {
            return false;
        }
        return this.accNum == otherAcc.getAccountNumber();
    }

    public String toString(){
        return String.format("Account Number: %s | Account type: %s | Balance: %.2f | Frozen: %s", accNum, type, balance, frozen);
    }
}
