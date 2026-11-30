package service;
import static service.CustomerMenu.customerMenu;
import static service.EmployeeMenu.employeeMenu;

import java.util.Scanner;

import dao.BankingDAO;
import dao.TestBankingDao;
import models.Customer;
import models.Employee;
import models.UserAccountInterface;
import util.PasswordUtil;
public class BankingService {
    private static BankingDAO bDao = new TestBankingDao();
    private static boolean perm = false;
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        while(true){
            System.out.print("""
                1. Login
                2. Register new customer account
                3. Register new employee account
                4. Quit
                Press the one of the options above: """);
            String userInput = input.nextLine().trim();
            switch(userInput){
                case "1" ->{
                    UserAccountInterface userAccount = login(input);
                    if(userAccount != null){
                        System.out.println("Login Successful!");
                        if(!perm)
                            customerMenu(input, (Customer)userAccount);
                        else
                            employeeMenu(input, (Employee)userAccount);
                    }
                    else{
                        System.out.println("Login Fail");
                    }
                }
                case "2" ->{
                    if(registerCustomer(input))
                        System.out.println("We were able to successfully register your account!");
                    else
                        System.out.println("We were unable to register your account");
                }
                case "3" ->{
                    if(registerEmployee(input))
                        System.out.println("We were able to successfully register your account!");
                    else
                        System.out.println("We were unable to register your account");
                }
                case "4"->{
                    System.out.println("Goodbye!");
                    System.exit(0);;
                }
                default ->
                    System.out.println("Invalid option");
            }
        }
    }


    public static UserAccountInterface login(Scanner input){
        System.out.print("Enter your username: ");
        String username = input.nextLine().trim();
        UserAccountInterface userAccount = null;
        // if(bDao.selectCustomerByUsername(username) != null){ //logging in for as customer
        //     userAccount = bDao.selectCustomerByUsername(username);
        //     perm = false;
        // }
        if(bDao.selectEmployeeByUsername(username) != null){ //logging in as employee
            userAccount = bDao.selectEmployeeByUsername(username);
            perm = true;
        }
        else{ //failing to log in
            System.out.println("Can not find an account this the following username: " + username);
            return null;
        }
        
        System.out.print("Enter your password: ");
        String password = input.nextLine().trim();
        if(!PasswordUtil.verifyPassword(password, bDao.selectCustomerPwdById(userAccount.getId()))
        && !PasswordUtil.verifyPassword(password, bDao.selectEmployeePwdById(userAccount.getId()))){
            System.out.println("Your password is incorrect"); //incorrect password
            return null;
        }
        
        return userAccount;
    }

    public static boolean registerCustomer(Scanner input){
        System.out.print("Enter your First and Last name: ");
        String custName =  input.nextLine().trim();
        System.out.print("Create your username: ");
        String username = input.nextLine().trim();
        System.out.print("Create your password: ");
        String hashedPwd = PasswordUtil.hashPassword(input.nextLine().trim());
        Customer newCust = new Customer(custName, username);
        return bDao.insertIntoCustomers(newCust, hashedPwd);
    }

    public static boolean registerEmployee(Scanner input){
        System.out.print("Enter your First and Last name: ");
        String empName =  input.nextLine().trim();
        System.out.print("Create your username: ");
        String username = input.nextLine().trim();
        System.out.print("Create your password: ");
        String hashedPwd = PasswordUtil.hashPassword(input.nextLine().trim());
        Employee newEmp = new Employee(empName, username);
        return bDao.insertIntoEmployees(newEmp, hashedPwd);
    }

}
