package service;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

import dao.BankingDAO;
import dao.BankingDAOImplementation;
import models.AccountNote;
import models.ActivityLog;
import models.ActivityLog.ActionType;
import models.BankAccount;
import models.Customer;
import models.Employee;
import models.Transaction;
import models.UserAccountInterface;
import util.InputValidationUtil;
import util.PasswordUtil;

public class EmployeeMenu {
    private static BankingDAO bDao = new BankingDAOImplementation();
    private static Employee e = null;
    public static void employeeMenu(Scanner input, Employee empAcc){
        e = empAcc;
        menuLoop:
        while(true){
            System.out.printf("""

                Welcome %s              EmpID: %d
                1. Update your profile
                2. View Customer Accounts
                3. Perform Wire Transfer
                4. View suspicious accounts
                5. Search All Notes  
                6. Logout
                Press the one of the options above: """, empAcc.getName(), empAcc.getId());
            String userInput = input.nextLine().trim();
            switch(userInput){
                case "1" ->{
                    if(updateProfile(input, empAcc)){
                        empAcc = bDao.selectEmployeeById(empAcc.getId());
                        System.out.println("Your profile was successfully updated");
                    }
                    else
                        System.out.println("We were unable to update your profile");
                }
                case "2" ->{
                    viewCustomerAccounts(input);
                }
                case "3" ->{
                    if(wireTransfer(input, empAcc)){
                        System.out.println("Wire transfer successful!");
                    }
                    else
                        System.out.println("We were unable to perform the wire transfer");
                }
                case "4" ->{
                    String[] suspiciousTag = new String[]{"suspicious-activity"};
                    List<AccountNote> notes = bDao.selectAllAccountNotesByTags(suspiciousTag);
                    if(!ViewCustomerAccount.displayNotes(notes))
                        System.out.println("We were unable to display suspcious notes");
                }
                case "5" ->{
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
                case "6" ->{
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
                    return bDao.updateCustomerUsername(acc.getId(), input.nextLine());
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

    //Case 2
    public static boolean viewCustomerAccounts(Scanner input){
        System.out.print("Enter customer ID. Leave blank if unknown: ");
        String custIdStr = input.nextLine();
        if(!custIdStr.isBlank()){
            try{
                int custId = Integer.parseInt(custIdStr);
                if(bDao.selectCustomerById(custId) == null){
                    System.out.println("Customer account not found");
                    return false;
                }
                List<BankAccount> accounts = bDao.selectBankAccountsByCustId(custId);
                if(accounts == null || accounts.size() == 0){
                    System.out.println("We cannot find any accounts for this customer");
                    return false;
                }
                ViewCustomerAccount.viewAndSelectAccounts(input, accounts, e.getId());
            }
            catch(NumberFormatException e){
                System.out.println("Invalid customer ID");
                return false;
            }
        }
        //case where we dont know customerID but know username
        else{
            System.out.print("Enter your customer account username: ");
            String cusUsername = input.nextLine();
            Customer custAcc = bDao.selectCustomerByUsername(cusUsername);
            if(custAcc == null){
                System.out.println("Customer account not found");
                return false;
            }
            List<BankAccount> accounts = bDao.selectBankAccountsByCustId(custAcc.getId());
            if(accounts == null || accounts.size() == 0){
                System.out.println("We cannot find any accounts for this customer");
                return false;
            }
            ViewCustomerAccount.viewAndSelectAccounts(input, accounts, e.getId());
        }
        return true;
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
        else{
            System.out.println("\nSource Bank Account Info");
            System.out.println(b1);
            System.out.println("Destination Bank Account Info");
            System.out.println(b2);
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
            List<Transaction> srcTrans = bDao.selectTransactionsByAccNum(sourceAccNum);
            List<Transaction> destTrans = bDao.selectTransactionsByAccNum(destinationAccNum);
        
            int srcTid = -1;
            int destTid = -1;
            if(srcTrans != null && srcTrans.size() != 0)
                srcTid = srcTrans.get(0).getTransactionId();
            if(destTrans != null && destTrans.size() != 0)
                destTid = destTrans.get(0).getTransactionId();
            //forcing employee to leave a note and add create_note activity log on both accounts
            System.out.println("Please write a notes for the source bank account");
            ViewCustomerAccount.leaveNoteAndLog(input, b1, e.getId(), "wire-transfer", srcTid); 
            System.out.println("Please write a note for the destination account");
            ViewCustomerAccount.leaveNoteAndLog(input, b2, e.getId(), "wire-transfer", destTid); 

            //Creating wire_transfer activity logs
            ActivityLog wireSrcLog = new ActivityLog(e.getId(), ActionType.WIRE_TRANSFER, b1.getAccountNumber(), LocalDate.now());
            ViewCustomerAccount.addActivityLog(input, wireSrcLog);
            ActivityLog wireDestLog = new ActivityLog(e.getId(), ActionType.WIRE_TRANSFER, b2.getAccountNumber(), LocalDate.now());
            ViewCustomerAccount.addActivityLog(input, wireDestLog);
            return true;
        }
        return false;
    }
}
