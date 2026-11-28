package models;

public class Employee implements UserAccountInterface{
    private static int idGenerator = 1;
    private int empId;
    private String empName;
    private String empUserName; //password hash should be stored in db

    public Employee(int empId, String empName, String empUserName){
        this.empId = empId;
        this.empName = empName;
        this.empUserName = empUserName;
    }
    public Employee(String empName, String empUserName){
        this.empId = idGenerator++;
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
