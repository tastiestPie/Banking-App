package service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

import dao.BankingDAO;
import dao.TestBankingDao;
import models.AccountNote;
import models.ActivityLog;
import models.ActivityLog.ActionType;
import models.BankAccount;
import models.Customer;
import models.Employee;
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
                7. Search   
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
                    viewCustomerAccounts(input);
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
    public static boolean updateProfile(Scanner input, Employee empAcc){
        System.out.print("""

            1. Name
            2. Username
            3. Password
            Choose to update one of the options above: """);
        String userInput = input.nextLine().trim();
        switch(userInput){
            case "1" ->{
                System.out.print("Enter your new name: ");
                return bDao.updateEmployeeName(empAcc.getId(), input.nextLine());
            }
            case "2" ->{
                System.out.print("Enter your new username: ");
                return bDao.updateEmployeeUsername(empAcc.getId(), input.nextLine());
            }
            case "3" ->{
                System.out.print("Enter your new password: ");
                String hashedPwd = PasswordUtil.hashPassword(input.nextLine());
                return bDao.updateEmployeePwd(empAcc.getId(), hashedPwd);
            }
            default ->{
                System.out.println("Invalid option");
                return false;
            }
        }
    }

    public static void viewAndSelectAccounts(Scanner input, List<BankAccount> accounts){
        while(true){
            Map<Integer, BankAccount> accOption = new HashMap<>();
            int i = 1;
            System.out.println("\n==================ACCOUNTS====================");
            for(BankAccount acc : accounts){
                System.out.printf(i + ". Account Number: %s | Account type: %s | Balance: %.2f | Frozen: %s\n", acc.getAccountNumber(), acc.getType(), acc.getBalance(), acc.isFrozen());
                accOption.put(i++, acc);
            }
            System.out.println(i + ". Exit view");
            System.out.println("==============================================");
            System.out.print("Select the account you wish or exit view: ");
            if(input.hasNextInt()){
                int userInput = input.nextInt();
                input.nextLine();
                if(userInput == i)
                    return;
                BankAccount selectedAcc = accOption.get(userInput);
                if(selectedAcc != null){
                    viewAccountDetail(input, selectedAcc);
                    bDao.insertIntoActivityLogs(new ActivityLog(e.getId(), ActionType.VIEW_CUSTOMER_ACCOUNT, selectedAcc.getAccountNumber(), LocalDate.now()));
                    return;
                }
                else
                    System.out.println("Invalid account selection");
            }
            else{
                input.nextLine();
                System.out.println("Invalid option");
            }
        }
    }

    public static void viewAccountDetail(Scanner input, BankAccount acc){
        System.out.print("""

            1. View transaction history
            2. View notes
            3. View activity log
            4. Leave a note
            5. Exit
            Enter one of the options above: """);
        String userInput = input.nextLine().trim();
        switch(userInput){
            case "1" ->{
                CustomerMenu.viewTransactionHistory(input, acc);
            }
            case "2" ->{
                viewNotes(input, acc);
            }
            case "3" ->{
                viewActivityLogs(input, acc);
            }
            case "4"->{
                if(writeNotes(input, acc)){
                    bDao.insertIntoActivityLogs(new ActivityLog(e.getId(), ActionType.CREATE_NOTE, acc.getAccountNumber(), LocalDate.now()));
                    System.out.println("You were able to successfully write a new account note");
                }
                else{
                    System.out.println("We were unable to create a new note");
                }
            }
            default ->
                System.out.println("Invalid input");
        }
    }

    public static boolean writeNotes(Scanner input, BankAccount acc){
        System.out.print("Type out your note details: ");
        String notesDetail = input.nextLine().trim();
        System.out.print("Type out related transaction ID or leave blank: ");
        int tid = -1;
        String tIdString = input.nextLine().trim();
        if(!tIdString.isBlank()){
            try {
                tid = Integer.parseInt(tIdString);
            } catch (NumberFormatException e) {
                System.out.println("Invalid transaction ID");
                return false;
            }
        }

        String allTagsStr = String.join(", ", AccountNote.getAvailableTags());
        System.out.printf("""
            Here are all the available tags you can add to your notes: %s
            Enter all tags you wish to add to your notes separated by space: """, allTagsStr);
        String tags = input.nextLine().trim().toLowerCase();
        String [] tagArr = tags.split(" ");
        Set<String> tagSet = new HashSet<>(Arrays.asList(tagArr));
        AccountNote.addTags(tagSet);

        AccountNote newNote = new AccountNote(-1, acc.getAccountNumber(), notesDetail, tagSet, LocalDate.now(), e.getId(), tid);
        return bDao.insertIntoAccountNotes(newNote);
    }

    public static void viewActivityLogs(Scanner input, BankAccount acc){
        System.out.print("""
            
            1. Filter by date
            2. Filter by action
            3. Filter by author(Employee ID)
            4. View all
            Choose a filter option: """);
        String userInput = input.nextLine().trim();
        switch(userInput){
            case "1" ->{ //filter by date
                System.out.print("Enter your start date in YYYY-MM-DD format: ");
                String startDateStr = input.nextLine().trim();
                System.out.print("Enter your end date in YYYY-MM-DD format: ");
                String endDateStr = input.nextLine().trim();
                LocalDate startDate = null;
                LocalDate endDate = null;

                //parse will succeed if the str format is correct
                try {
                    startDate = LocalDate.parse(startDateStr);
                    endDate = LocalDate.parse(endDateStr);
                } catch (DateTimeParseException e) {
                    System.out.println("Invalid date format");
                    return;
                }

                List<ActivityLog> logs = bDao.selectActivityLogsByDateRange(acc.getAccountNumber(), startDate, endDate);
                if(displayLogs(logs)){
                    System.out.println("Filtered activity logs by " + startDateStr + " and " + endDateStr);
                    return;
                }
                System.out.println("You don't have any logs in this time range for this account");
            }
            case "2" ->{ //filter by action
                List<String> actionsType = List.of("WIRE_TRANSFER", "FREEZING", "UNFREEZING", "CREATE_NOTE", "VIEW_CUSTOMER_ACCOUNT");
                String allActionStr = actionsType.toString();
                System.out.printf("""
                    Here are the available actions you can filter by: %s
                    Enter the action you want to filter: """, allActionStr);
                String userActionInput = input.nextLine().trim().toUpperCase();

                if(actionsType.contains(userActionInput)){
                    List<ActivityLog> logs = bDao.selectActivityLogsByAction(acc.getAccountNumber(), ActionType.valueOf(userActionInput));
                    if(displayLogs(logs)){
                        System.out.println("Filtered activity logs by the following action: " + userActionInput);
                        return;
                    }
                    System.out.println("You don't have any logs with this action in this account");
                }
                else
                    System.out.println("Your input does not match any activity logs");
            }
            case "3" ->{
                System.out.print("Enter the employee Id you wish to filter by: ");
                if(input.hasNextInt()){
                    int empIdInput = input.nextInt();
                    input.nextLine();
                    List<ActivityLog> logs = bDao.selectActivityLogsByEmpId(acc.getAccountNumber(), empIdInput);
                    if(displayLogs(logs)){
                        System.out.println("Filtered activity logs by employee Id: " + empIdInput);
                        return;
                    }
                    System.out.println("There are no logs of this employee");
                }
                else{
                    input.nextLine();
                    System.out.println("Invalid employee id");
                }
            }
            case "4" ->{//view all transactions
                List<ActivityLog> logs = bDao.SelectActivityLogByAccNum(acc.getAccountNumber());
                if(displayLogs(logs)){
                    System.out.println("Displayed all notes for this account");
                    return;
                }
            }
            default ->
                System.out.println("Invalid input");
        }
    }

    public static boolean displayLogs(List<ActivityLog> logs){
        if(logs != null && logs.size() != 0){
            System.out.println("\n==================ACTIVITY LOGS====================");
            for(ActivityLog l: logs)
                System.out.println(l);
            System.out.println("=========================================================");
            return true;
        }
        return false;
    }

    public static boolean displayNotes(List<AccountNote> notes){
        if(notes != null && notes.size() != 0){
            System.out.println("\n==================ACCOUNT NOTES HISTORY====================");
            for(AccountNote n: notes)
                System.out.println(n);
            System.out.println("=========================================================");
            return true;
        }
        else
            return false;
    }

    public static void viewNotes(Scanner input, BankAccount acc){
        if(acc != null){
            System.out.print("""

            1. Filter by date
            2. Filter by tag
            3. Filter by author(Employee ID)
            4. View all
            Choose a filter option: """);

            String userInput = input.nextLine().trim();
            switch(userInput){
                case "1" ->{ //filter by date
                    System.out.print("Enter your start date in YYYY-MM-DD format: ");
                    String startDateStr = input.nextLine().trim();
                    System.out.print("Enter your end date in YYYY-MM-DD format: ");
                    String endDateStr = input.nextLine().trim();
                    LocalDate startDate = null;
                    LocalDate endDate = null;

                    //parse will succeed if the str format is correct
                    try {
                        startDate = LocalDate.parse(startDateStr);
                        endDate = LocalDate.parse(endDateStr);
                    } catch (DateTimeParseException e) {
                        System.out.println("Invalid date format");
                        return;
                    }

                    List<AccountNote> notes = bDao.selectAccountNotesByDateRange(acc.getAccountNumber(), startDate, endDate);
                    if(displayNotes(notes)){
                        System.out.println("Filtered account notes by " + startDateStr + " and " + endDateStr);
                        return;
                    }
                    else
                        System.out.println("You don't have any notes for this time range for this account");
                }
                case "2" ->{ //filter by tags
                    String allTagsStr = String.join(", ", AccountNote.getAvailableTags());
                    System.out.printf("""
                        Here are all the available tags you can filter by: %s
                        Enter all tags you wish to filter by separated by space: """, allTagsStr);
                    String userTagsInput = input.nextLine().trim();
                    String [] filterTags = userTagsInput.split(" ");

                    if(filterTags.length > 0){
                        List<AccountNote> notes = bDao.selectAccountNotesByTags(acc.getAccountNumber(), filterTags);
                        if(displayNotes(notes)){
                            System.out.println("Filtered account notes by the following tags: " + userTagsInput);
                            return;
                        }
                        else
                            System.out.println("You don't have any notes with these tags in this account");
                    }
                    else
                        System.out.println("You did not enter any tags to filter");
                }
                case "3" ->{
                    System.out.print("Enter the employee Id you wish to filter by: ");
                    if(input.hasNextInt()){
                        int empIdInput = input.nextInt();
                        input.nextLine();
                        List<AccountNote> notes = bDao.selectAccountNotesByAuthor(acc.getAccountNumber(), empIdInput);
                        if(displayNotes(notes)){
                            System.out.println("Filtered account notes by employee Id: " + empIdInput);
                            return;
                        }
                        else{
                            input.nextLine();
                            System.out.println("There are no notes written by this employee");
                        }
                    }
                    else
                        System.out.println("Invalid employee id");

                }
                case "4" ->{//view all transactions
                    List<AccountNote> notes = bDao.selectAccountNotesByAccNum(acc.getAccountNumber());
                    if(displayNotes(notes)){
                        System.out.println("Displayed all notes for this account");
                        return;
                    }
                }
                default ->
                    System.out.println("Invalid input");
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
                if(accounts == null){
                    System.out.println("We cannot find any accounts for this customer");
                    return false;
                }
                viewAndSelectAccounts(input, accounts);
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
            List<BankAccount> accounts = bDao.selectBankAccountsByCustId(custAcc.getId());
            if(accounts == null){
                System.out.println("We cannot find any accounts for this customer");
                return false;
            }
            viewAndSelectAccounts(input, accounts);
        }
        return true;
    }
}
