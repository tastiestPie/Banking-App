package models;

public class Customer implements UserAccountInterface{
    private static int idGenerator = 1;
    private int custId;
    private String name;
    private String userName; //password hash should be stored in db
    
    public Customer(int custId, String name, String userName){
        this.custId = custId;
        this.name = name;
        this.userName = userName;
    }

    public Customer(String name, String userName){
        this.custId = idGenerator++;
        this.name = name;
        this.userName = userName;
    }
    //Getters and Setters
    public void setName(String name){this.name = name;}
    public void setUserName(String userName){this.userName = userName;}
    public int getId(){return custId;}
    public String getName(){return name;}
    public String getUserName(){return userName;}

}
