package service;
import static service.CustomerMenu.customerMenu;
import static service.EmployeeMenu.employeeMenu;

import java.util.Scanner;

import dao.BankingDAO;
import dao.BankingDAOImplementation;
import models.Customer;
import models.Employee;
import models.UserAccountInterface;
import util.PasswordUtil;
public class BankingService {
    private static BankingDAO bDao = new BankingDAOImplementation();
    private static boolean perm = false;
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        while(true){
            System.out.print("""
                1. Customer Login
                2. Employee Login
                3. Register new customer account
                4. Register new employee account
                5. Quit
                Press the one of the options above: """);
            String userInput = input.nextLine().trim();
            switch(userInput){
                case "1" ->{
                    UserAccountInterface userAccount = login(input, false);
                    if(userAccount == null){
                        System.out.println("Login Fail");
                        continue;
                    }
      
                    System.out.println("Login Successful!");
                    customerMenu(input, (Customer)userAccount);
                }
                case "2" ->{
                    UserAccountInterface userAccount = login(input, true);
                    if(userAccount == null){
                        System.out.println("Login Fail");
                        continue;
                    }
      
                    System.out.println("Login Successful!");
                    employeeMenu(input, (Employee)userAccount);
                }
                case "3" ->{
                    if(registerCustomer(input))
                        System.out.println("We were able to successfully register your account!");
                    else
                        System.out.println("We were unable to register your account");
                }
                case "4" ->{
                    if(registerEmployee(input))
                        System.out.println("We were able to successfully register your account!");
                    else
                        System.out.println("We were unable to register your account");
                }
                case "5"->{
                    System.out.println("Goodbye!");
                    System.exit(0);;
                }
                default ->
                    System.out.println("Invalid option");
            }
        }
    }


    public static UserAccountInterface login(Scanner input, boolean isEmp){
        System.out.print("Enter your username: ");
        String username = input.nextLine().trim();
        UserAccountInterface userAccount = null;
        if(!isEmp)
            userAccount = bDao.selectCustomerByUsername(username);
        else
            userAccount = bDao.selectEmployeeByUsername(username);
        
        if(userAccount == null){
            System.out.println("Username does not exist");
            return null;
        }
        perm = isEmp;
        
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
