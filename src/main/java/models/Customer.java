package models;

public class Customer implements UserAccountInterface{
    private static int idGenerator = 1;
    private int custId;
    private String name;
    private String userName; //password hash should be stored in db
    private boolean freeze;
    
    public Customer(int custId, String name, String userName){
        this.custId = custId;
        this.name = name;
        this.userName = userName;
        this.freeze = false;
    }

    public Customer(String name, String userName){
        this.custId = idGenerator++;
        this.name = name;
        this.userName = userName;
        this.freeze = false;
    }
    //Getters and Setters
    public void setName(String name){this.name = name;}
    public void setUserName(String userName){this.userName = userName;}
    public void setFreeze(boolean freeze){this.freeze = freeze;}
    public int getId(){return custId;}
    public String getName(){return name;}
    public String getUserName(){return userName;}
    public boolean isFreeze(){return freeze;}

}
