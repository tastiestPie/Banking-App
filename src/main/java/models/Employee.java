package models;

public class Employee implements UserAccountInterface{
    private int empId;
    private String empName;
    private String empUserName; //password hash should be stored in db

    public Employee(int empId, String empName, String empUserName){
        this.empId = empId;
        this.empName = empName;
        this.empUserName = empUserName;
    }
    //used for inserting into db
    public Employee(String empName, String empUserName){
        this.empId = -1; //custId will be auto incremented in db
        this.empName = empName;
        this.empUserName = empUserName;
    }

    //Getters and Setters
    public void setName(String empName){this.empName = empName;} 
    public void setUserName(String empUserName){this.empUserName = empUserName;}
    public int getId(){return empId;}
    public String getName(){return empName;}
    public String getUserName(){return empUserName;}

}
