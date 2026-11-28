package service;

import java.util.Scanner;

import dao.BankingDAO;
import models.BankAccount;
import models.Customer;
import util.PasswordUtil;

public class CustomerMenu {
    public static void customerMenu(Scanner input, Customer custAcc, BankingDAO bDao){
        menuLoop:
        while(true){
            System.out.print("""
                1. Update your profile
                2. Open a new banking account
                3. View your banking accounts
                4. Close an account
                5. Deposit
                6. Withdraw
                7. Transfer
                8. Logout
                Press the one of the options above: """);
            String userInput = input.nextLine().trim();
            switch(userInput){
                case "1" ->{
                    if(updateProfile(input, custAcc, bDao))
                        System.out.println("Your profile was successfully updated");
                    else
                        System.out.println("We were unable to update your profile");
                }
                case "2" ->{
                    if(createBankAccount(input, custAcc, bDao))
                        System.out.println("Your account was successfully created!");
                    else
                        System.out.println("We were unable to create an account");
                }
                case "8" -> {
                    System.out.println("Logging out");
                    break menuLoop;
                }
            }
        }
    }

    public static boolean updateProfile(Scanner input, Customer custAcc, BankingDAO bDao){
        System.out.print("""
            1. Name
            2. Username
            3. Password
            Choose to update one of the options above: """);
        String userInput = input.nextLine().trim();
        switch(userInput){
            case "1" ->{
                System.out.print("Enter your new name: ");
                return bDao.updateCustomerName(custAcc.getId(), input.nextLine());
            }
            case "2" ->{
                System.out.print("Enter your new username: ");
                return bDao.updateCustomerUsername(custAcc.getId(), input.nextLine());
            }
            case "3" ->{
                System.out.print("Enter your new password: ");
                String hashedPwd = PasswordUtil.hashPassword(input.nextLine());
                return bDao.updateEmployeePwd(custAcc.getId(), hashedPwd);
            }
            default ->{
                System.out.println("Invalid option");
                return false;
            }
        }
    }

    public static boolean createBankAccount(Scanner input, Customer custAcc, BankingDAO bDao){
        double balance = 0;
        System.out.print("Enter your initial balance: ");
        if(input.hasNextDouble()){
            balance = input.nextDouble();
            input.nextLine();
        }
        else{
            System.out.println("Invalid balance value");
            return false;
        }

        System.out.print("""
            1. Create Checking Account
            2. Create Saving Account
            Choose an account type: """);
        String userInput = input.nextLine();
        switch(userInput){
            case "1" -> {
                bDao.insertIntoBankAccounts(new BankAccount(custAcc.getId(), balance, BankAccount.AccountType.CHECKING));
            }
            case "2" -> {
                bDao.insertIntoBankAccounts(new BankAccount(custAcc.getId(), balance, BankAccount.AccountType.SAVING));
            }
            default ->{
                System.out.println("Invalid option");
                return false;
            }
        }   
        return true;
    }
}
