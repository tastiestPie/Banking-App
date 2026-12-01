package service;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

import dao.BankingDAO;
import dao.TestBankingDao;
import models.AccountNote;
import models.ActivityLog;
import models.ActivityLog.ActionType;
import models.BankAccount;
import models.Employee;
import models.UserAccountInterface;
import util.InputValidationUtil;
import util.PasswordUtil;

public class EmployeeMenu {
    private static BankingDAO bDao = new TestBankingDao();
    private static Employee e = null;
    public static void employeeMenu(Scanner input, Employee empAcc){
        e = empAcc;
        menuLoop:
        while(true){
            System.out.print("""

                1. Update your profile
                2. View Customer Accounts
                3. Perform Wire Transfer
                4. Freeze an account
                5. Unfreeze an account
                6. View suspicious accounts
                7. Search All Notes  
                8. Logout
                Press the one of the options above: """);
            String userInput = input.nextLine().trim();
            switch(userInput){
                case "1" ->{
                    if(updateProfile(input, empAcc))
                        System.out.println("Your profile was successfully updated");
                    else
                        System.out.println("We were unable to update your profile");
                }
                case "2" ->{
                    ViewCustomerAccount.e = empAcc;
                    ViewCustomerAccount.viewCustomerAccounts(input);
                }
                case "3" ->{
                    if(wireTransfer(input, empAcc)){
                        System.out.println("Wire transfer successful!");
                    }
                    else
                        System.out.println("We were unable to perform the wire transfer");
                }
                case "4" ->{
                    System.out.print("Enter the bank account number you wish to freeze: ");
                    int accNumInput = InputValidationUtil.validIntInput(input);
                    if(accNumInput != -1){
                        if(bDao.freezeAcc(accNumInput)){
                            System.out.println("Account: " + accNumInput + " is successfully frozen");
                            bDao.insertIntoActivityLogs(new ActivityLog(e.getId(), ActionType.FREEZING, accNumInput, LocalDate.now()));
                        }
                        else
                            System.out.println("We were unable to freeze this account");
                    }
                    else
                        System.out.println("Invalid account number");
                }
                case "5" ->{
                    System.out.print("Enter the bank account number you wish to unfreeze: ");
                    int accNumInput = InputValidationUtil.validIntInput(input);
                    if(accNumInput != -1){
                        if(bDao.unfreezeAcc(accNumInput)){
                            System.out.println("Account: " + accNumInput + " is no longer frozen");
                            bDao.insertIntoActivityLogs(new ActivityLog(e.getId(), ActionType.UNFREEZING, accNumInput, LocalDate.now()));
                        }
                        else
                            System.out.println("We were unable to unfreeze this account");
                    }
                    else
                        System.out.println("Invalid account number");
                }
                case "6" ->{
                    String[] suspiciousTag = new String[]{"suspicious-activity"};
                    List<AccountNote> notes = bDao.selectAllAccountNotesByTags(suspiciousTag);
                    if(!ViewCustomerAccount.displayNotes(notes))
                        System.out.println("We were unable to display suspcious notes");
                }
                case "7" ->{
                    String allTagsStr = String.join(", ", AccountNote.getAvailableTags());
                    System.out.printf("""
                        Here are all the available tags you can search by: %s
                        Enter all tags you wish to search by separated by space: """, allTagsStr);
                    String userTagsInput = input.nextLine().trim();
                    String [] searchTags = userTagsInput.split(" ");
                    if(searchTags.length > 0){
                        List<AccountNote> notes = bDao.selectAllAccountNotesByTags(searchTags);
                        if(ViewCustomerAccount.displayNotes(notes)){
                            System.out.println("Searched results from the following tags: " + userTagsInput);
                        }
                        else
                            System.out.println("There are no notes with these tags");
                    }
                    else
                        System.out.println("You did not enter a tag to search by");
                }
                case "8" ->{
                    System.out.println("Logging out");
                    break menuLoop;
                }
                default ->
                    System.out.println("Invalid input");
            }
        }
    }

    //Case 1
    public static boolean updateProfile(Scanner input, UserAccountInterface acc){
        System.out.print("""

            1. Name
            2. Username
            3. Password
            Choose to update one of the options above: """);
        String userInput = input.nextLine().trim();
        switch(userInput){
            case "1" ->{
                System.out.print("Enter your new name: ");
                if(acc instanceof Employee)
                    return bDao.updateEmployeeName(acc.getId(), input.nextLine());
                else
                    return bDao.updateCustomerName(acc.getId(), input.nextLine());
            }
            case "2" ->{
                System.out.print("Enter your new username: ");
                if(acc instanceof Employee)
                    return bDao.updateEmployeeUsername(acc.getId(), input.nextLine());
                else
                    return bDao.updateCustomerName(acc.getId(), input.nextLine());
            }
            case "3" ->{
                System.out.print("Enter your new password: ");
                String newPwd = input.nextLine();
                System.out.print("Confirm your next password: ");
                if(!newPwd.equals(input.nextLine())){
                    System.out.println("Failed to confirm your new password");
                    return false;
                }
                String hashedPwd = PasswordUtil.hashPassword(newPwd);
                if(acc instanceof Employee)
                    return bDao.updateEmployeePwd(acc.getId(), hashedPwd);
                else
                    return bDao.updateCustomerPwd(acc.getId(), hashedPwd);
            }
            default ->{
                System.out.println("Invalid option");
                return false;
            }
        }
    }

    //case 3
    public static boolean wireTransfer(Scanner input, Employee empAcc){
        System.out.print("Enter in the source bank account number: ");
        int sourceAccNum = InputValidationUtil.validIntInput(input);
        System.out.print("Enter in the destination bank account number: ");
        int destinationAccNum = InputValidationUtil.validIntInput(input);
        if(sourceAccNum == -1 || destinationAccNum == -1){
            System.out.println("Invalid source and destination account number");
            return false;
        }
        BankAccount b1 = bDao.selectBankAccountByAccNum(sourceAccNum);
        BankAccount b2 = bDao.selectBankAccountByAccNum(destinationAccNum);
        if(b1 == null || b2 == null){
            System.out.println("We are unable to find the account(s) you are trying to transfer with");
            return false;
        }

        System.out.print("Enter in the amount you wish to transfer: ");
        int amount = InputValidationUtil.validIntInput(input);
        if(amount <= 0){
            System.out.println("You can transfer an amount that is 0 or less");
            return false;
        }
        else if(amount > b1.getBalance()){
            System.out.println("Your transfer amount can't be more than the source account balance");
            return false;
        }

        if(bDao.transferFunds(sourceAccNum, destinationAccNum, amount)){
            bDao.insertIntoActivityLogs(new ActivityLog(e.getId(), ActionType.WIRE_TRANSFER, b1.getAccountNumber(), LocalDate.now()));
            return true;
        }
        return false;
    }
}
