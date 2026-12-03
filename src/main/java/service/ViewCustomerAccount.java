package service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

import dao.BankingDAO;
import dao.BankingDAOImplementation;
import models.AccountNote;
import models.ActivityLog;
import models.ActivityLog.ActionType;
import models.BankAccount;
import util.InputValidationUtil;

public class ViewCustomerAccount {
    private static BankingDAO bDao = new BankingDAOImplementation();
    public static void viewAndSelectAccounts(Scanner input, List<BankAccount> accounts, int empId){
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

            int userInput = InputValidationUtil.validIntInput(input);
            if(userInput == -1){
                System.out.println("Invalid option");
                continue;
            }
            else if(userInput == i)
                return;
            
            BankAccount selectedAcc = accOption.get(userInput);
            if(selectedAcc != null){
                viewAccountDetail(input, selectedAcc, empId);
                bDao.insertIntoActivityLogs(new ActivityLog(empId, ActionType.VIEW_CUSTOMER_ACCOUNT, selectedAcc.getAccountNumber(), LocalDate.now()));
                return;
            }
            else
                System.out.println("Invalid account selection");
        }
    }

    public static void addActivityLog(Scanner input, ActivityLog log){
        while(!bDao.insertIntoActivityLogs(log)){
            System.out.println("ERROR: We were unable to create a new activity log");
            System.out.println("Press 'y' to retry or 'n' to continue without adding new log: ");
            String contInput = input.nextLine().trim().toLowerCase();
            if(contInput.equals("n"))
                break;
            else if(!contInput.equals("y"))
                System.out.println("Please enter a valid option");
        }
    }

    public static void viewAccountDetail(Scanner input, BankAccount acc, int empId){
        accountDetail:
        while(true){
            System.out.print("""

                1. View transaction history
                2. View notes
                3. View activity log
                4. Leave a note
                5. Freeze account
                6. Unfreeze account
                7. Exit
                Enter one of the options above: """);
            String userInput = input.nextLine().trim();
            switch(userInput){
                case "1" ->
                    CustomerMenu.viewTransactionHistory(input, acc);
                case "2" ->
                    viewNotes(input, acc);
                case "3" ->
                    viewActivityLogs(input, acc);
                case "4" ->
                    leaveNoteAndLog(input, acc, empId, null, -1);
                case "5" ->{
                    if(bDao.freezeAcc(acc.getAccountNumber())){
                        System.out.println("Account: " + acc.getAccountNumber() + " is successfully frozen");
                        acc.setFrozen(true);
                        System.out.println("Please write a note explaining the outcome!");

                        ViewCustomerAccount.leaveNoteAndLog(input, acc, empId, "account-frozen", -1);
                    }
                    else
                        System.out.println("We were unable to freeze this account");
                }
                case "6" ->{
                    if(bDao.unfreezeAcc(acc.getAccountNumber())){
                        System.out.println("Account: " + acc.getAccountNumber() + " is successfully unfrozen");
                        acc.setFrozen(true);
                        System.out.println("Please write a note explaining the outcome!");

                        ViewCustomerAccount.leaveNoteAndLog(input, acc, empId, "account-unfrozen", -1);
                    }
                    else
                        System.out.println("We were unable to unfreeze this account");
                }
                case "7" -> {
                    break accountDetail;
                }
                default ->
                    System.out.println("Invalid input");
            }
        }
    }

    public static void leaveNoteAndLog(Scanner input, BankAccount acc, int empId, String tag, int tid){
        if(writeNote(input, acc, empId, tag, tid)){
            System.out.println("\nYou were able to successfully write a new account note");
            ActivityLog newLog = new ActivityLog(empId, ActionType.CREATE_NOTE, acc.getAccountNumber(), LocalDate.now());
            addActivityLog(input, newLog);
        }
        else{
            System.out.println("We were unable to create a new note");
        }
    }

    public static boolean writeNote(Scanner input, BankAccount acc, int empId, String tag, int tid){
        System.out.print("Type out your note details: ");
        String notesDetail = input.nextLine().trim();
        if(tid == -1){
            System.out.print("Type out related transaction ID or leave blank: ");
            String tIdString = input.nextLine().trim();
            if(!tIdString.isBlank()){
                try {
                    tid = Integer.parseInt(tIdString);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid transaction ID");
                    return false;
                }
            }
        }

        //Letting employee chooose tags
        String allTagsStr = String.join(", ", AccountNote.getAvailableTags());
        System.out.printf("""
            Here are all the available tags you can add to your notes: %s
            Enter all tags you wish to add to your notes separated by comma(,): """, allTagsStr);
        
        //Normalizing tags
        String tags = input.nextLine().trim().toLowerCase();
        String [] tagArr = tags.split(",");
        Set<String> tagSet = new HashSet<>();
        for (String rawTag : tagArr) {
            String normalized = rawTag.trim().replace(" ", "-");
            if (!normalized.isEmpty()) {
                tagSet.add(normalized);
            }
        }

        //Automatically adding certain tags such as wire-transfer, freeze, unfreeze, if the employee hasn't already
        if(tag != null && tag.length() != 0)
            tagSet.add(tag);
        if(tagSet.size() == 0)
            tagSet.add("general");
        AccountNote.addTags(tagSet);
        AccountNote newNote = new AccountNote(acc.getAccountNumber(), notesDetail, tagSet, LocalDate.now(), empId, tid);

        //prompting user to retry if we were unable to add notes
        while(!bDao.insertIntoAccountNotes(newNote)){
            System.out.println("ERROR: We were unable to create a new note");
            System.out.println("Press 'y' to retry or 'n' to continue without adding new note: ");
            String contInput = input.nextLine().trim().toLowerCase();
            if(contInput.equals("n"))
                return false;
            else if(!contInput.equals("y"))
                System.out.println("Please enter a valid option");
        }
        return true;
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

                if(!actionsType.contains(userActionInput)){
                    System.out.println("Your input does not match any activity logs");
                    return;
                }

                List<ActivityLog> logs = bDao.selectActivityLogsByAction(acc.getAccountNumber(), ActionType.valueOf(userActionInput));
                if(displayLogs(logs)){
                    System.out.println("Filtered activity logs by the following action: " + userActionInput);
                    return;
                }
                System.out.println("You don't have any logs with this action in this account");
            }
            case "3" ->{
                System.out.print("Enter the employee Id you wish to filter by: ");
                int empIdInput = InputValidationUtil.validIntInput(input);
                if(empIdInput == -1){
                    System.out.println("Invalid employee id");
                    return;
                }

                List<ActivityLog> logs = bDao.selectActivityLogsByEmpId(acc.getAccountNumber(), empIdInput);
                if(displayLogs(logs)){
                    System.out.println("Filtered activity logs by employee Id: " + empIdInput);
                    return;
                }
                System.out.println("There are no logs of this employee");
            }
            case "4" ->{//view all transactions
                List<ActivityLog> logs = bDao.SelectActivityLogByAccNum(acc.getAccountNumber());
                if(displayLogs(logs)){
                    System.out.println("Displayed all logs for this account");
                    return;
                }
                System.out.println("There are no logs of this employee");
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
                    System.out.println("You don't have any notes for this time range for this account");
                }
                case "2" ->{ //filter by tags
                    String allTagsStr = String.join(", ", AccountNote.getAvailableTags());
                    System.out.printf("""
                        Here are all the available tags you can filter by: %s
                        Enter all tags you wish to filter by separated by space: """, allTagsStr);
                    String userTagsInput = input.nextLine().trim();
                    String [] filterTags = userTagsInput.split(" ");

                    if(filterTags.length == 0){
                        System.out.println("You did not enter any tags to filter");
                        return;
                    }

                    List<AccountNote> notes = bDao.selectAccountNotesByTags(acc.getAccountNumber(), filterTags);
                    if(displayNotes(notes)){
                        System.out.println("Filtered account notes by the following tags: " + userTagsInput);
                        return;
                    }
                    System.out.println("You don't have any notes with these tags in this account");
                }
                case "3" ->{
                    System.out.print("Enter the employee Id you wish to filter by: ");
                    int empIdInput = InputValidationUtil.validIntInput(input);
                    if(empIdInput == 1){
                        System.out.println("Invalid employee id");
                        return;
                    }

                    List<AccountNote> notes = bDao.selectAccountNotesByAuthor(acc.getAccountNumber(), empIdInput);
                    if(displayNotes(notes)){
                        System.out.println("Filtered account notes by employee Id: " + empIdInput);
                        return;
                    }
                    System.out.println("There are no notes written by this employee");
                }
                case "4" ->{//view all transactions
                    List<AccountNote> notes = bDao.selectAccountNotesByAccNum(acc.getAccountNumber());
                    if(displayNotes(notes)){
                        System.out.println("Displayed all notes for this account");
                        return;
                    }
                    System.out.println("There are no notes for this account");
                }
                default ->
                    System.out.println("Invalid input");
            }
        }
    }
}
