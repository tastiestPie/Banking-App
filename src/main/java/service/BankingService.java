package service;
import java.util.*;

import models.*;
import util.PasswordUtil;
import dao.BankingDAO;
import dao.TestBankingDao;

import static service.CustomerMenu.*;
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
                            customerMenu(input, (Customer)userAccount, bDao);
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
        if(bDao.selectCustomerByUsername(username) != null){
            userAccount = bDao.selectCustomerByUsername(username);
            perm = false;
        }
        else if(bDao.selectEmployeeByUsername(username) != null){
            perm = true;
            userAccount = bDao.selectEmployeeByUsername(username);
        }
        else{
            System.out.println("Can not find an account this the following username: " + username);
            return null;
        }
        
        System.out.print("Enter your password: ");
        String password = input.nextLine().trim();
        if(!PasswordUtil.verifyPassword(password, bDao.selectCustomerPwdById(userAccount.getId()))
        && !PasswordUtil.verifyPassword(password, bDao.selectEmployeePwdById(userAccount.getId()))){
            System.out.println("Your password is incorrect");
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
