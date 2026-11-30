package service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import dao.BankingDAO;
import dao.TestBankingDao;
import models.BankAccount;
import models.Customer;
import models.Transaction;
import models.Transaction.TransactionType;
import util.PasswordUtil;

public class CustomerMenu {
    private static BankingDAO bDao = new TestBankingDao();
    public static void customerMenu(Scanner input, Customer custAcc){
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
                    if(updateProfile(input, custAcc))
                        System.out.println("Your profile was successfully updated");
                    else
                        System.out.println("We were unable to update your profile");
                }
                case "2" ->{
                    if(createBankAccount(input, custAcc))
                        System.out.println("Your account was successfully created!");
                    else
                        System.out.println("We were unable to create an account");
                }
                case "3" ->{
                    viewAccounts(input, custAcc);
                }
                case "4" -> {
                    if(deleteBankAccount(input, custAcc))
                        System.out.println("Your account was succesfully deleted");
                    else
                        System.out.println("We were unable to delete your account");
                }
                case "5" ->{
                    if(depositBankAccount(input, custAcc))
                        System.out.println("You successfully deposited to your account!");
                    else
                        System.out.println("We were unable to deposit to your account");
                }
                case "6" ->{
                    if(withdrawBankAccount(input, custAcc))
                        System.out.println("You successfully withdrew from your account");
                    else
                        System.out.println("You were unable to withdraw from your account");
                }
                case "7" ->{
                    if(transferBankAccounts(input, custAcc))
                        System.out.println("You successfully transfer funds between your accounts");
                    else
                        System.out.println("We were unable to transfer funds between your accounts");
                }
                case "8" -> {
                    System.out.println("Logging out");
                    break menuLoop;
                }
            }
        }
    }

    //Case 1
    public static boolean updateProfile(Scanner input, Customer custAcc){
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

    //Case 2
    public static boolean createBankAccount(Scanner input, Customer custAcc){
        double balance = 0;
        System.out.print("Enter your initial balance: ");
        if(input.hasNextDouble()){
            balance = input.nextDouble();
            input.nextLine();
        }
        else{
            input.nextLine();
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
                return bDao.insertIntoBankAccounts(new BankAccount(custAcc.getId(), balance, BankAccount.AccountType.CHECKING));
            }
            case "2" -> {
                return bDao.insertIntoBankAccounts(new BankAccount(custAcc.getId(), balance, BankAccount.AccountType.SAVING));
            }
            default ->{
                System.out.println("Invalid option");
                return false;
            }
        }   
    }

    // Case 3
    public static boolean viewAccounts(Scanner input, Customer custAcc){
        List<BankAccount> accounts = bDao.selectBankAccountsByCustId(custAcc.getId());
        if(accounts.size() == 0)
            System.out.println("You have no accounts");
        else{
            BankAccount selectedAcc = null;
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
                System.out.print("Select the account you wish to view or exit: ");
                if(input.hasNextInt()){
                    int userInput = input.nextInt();
                    input.nextLine();
                    if(userInput == i)
                        return true;
                    selectedAcc = accOption.get(userInput);
                    if(selectedAcc != null)
                        break;
                    else
                        System.out.println("Invalid input");
                }
                else{
                    input.nextLine();
                    System.out.println("Invalid input");
                }
            }
            return viewTransactionHistory(input, selectedAcc);
        }
        return false;
    }

    public static boolean viewTransactionHistory(Scanner input, BankAccount selectedAcc){
        if(selectedAcc != null){
            System.out.print("""

                    1. Filter by date
                    2. Filter by type
                    3. View all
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
                        return false;
                    }

                    List<Transaction> transactions = bDao.selectTransactionsByDateRange(selectedAcc.getAccountNumber(), startDate, endDate);
                    if(viewTransactions(transactions)){
                        System.out.println("Filtered transaction history by " + startDateStr + " and " + endDateStr);
                        return true;
                    }
                }
                case "2" ->{ //filter by type
                    System.out.print("""

                        1. WITHDRAWAL
                        2. DESPOSIT
                        3. TRANSFER
                        Choose transaction type: """);
                    String typeOption = input.nextLine().trim();
                    List<Transaction> transactions = null;
                    //map util to print out transaction type detail
                    Map<String, String> typeMap = Map.of("1", "withdrawal", "2", "deposit", "3", "transfer");
                    
                    if(typeOption.equals("1"))
                        transactions = bDao.selectTransactionsByType(selectedAcc.getAccountNumber(), TransactionType.WITHDRAWAL);
                    else if(typeOption.equals("2"))
                        transactions = bDao.selectTransactionsByType(selectedAcc.getAccountNumber(), TransactionType.DEPOSIT);
                    else if(typeOption.equals("3"))
                        transactions = bDao.selectTransactionsByType(selectedAcc.getAccountNumber(), TransactionType.TRANSFER);
                    else{
                        System.out.println("Invalid option");
                        return false;
                    }

                    if(viewTransactions(transactions)){
                        System.out.println("Filtered by transaction type" + typeMap.get(typeOption));
                        return true;
                    }
                }
                case "3" ->{//view all transactions
                    List<Transaction> transactions = bDao.selectTransactionsByAccNum(selectedAcc.getAccountNumber());
                    if(viewTransactions(transactions)){
                        System.out.println("Account's full transaction history is above!");
                        return true;
                    }
                }
                default ->
                    System.out.println("Invalid input");
            }
        }
        return false;
    }

    //HELPER for case 4-7: check if the account the customer selects belongs to the customer's accounts
    public static BankAccount isCustAccount(List<BankAccount> accounts, Scanner input, boolean balanceOp){
        if(input.hasNextInt()){
            int accNum = input.nextInt();
            input.nextLine();
            BankAccount acc = bDao.selectBankAccountByAccNum(accNum);
            if(acc == null)
                System.out.println("Account number does not exist");
            else if(!accounts.contains(acc))
                System.out.println("You do not have access to this account");
            else if(balanceOp && acc.getBalance() != 0)
                System.out.println("Please withdraw your entire balance before deleting your account");
            else
                return acc;
        }
        else{
            input.nextLine();
            System.out.println("Invalid account number");
        }
        return null;
    }

    ////HELPER for case 4-7: checks if the customer has any accounts and if they do, display it
    public static List<BankAccount> hasAccounts(Customer custAcc){
        List<BankAccount> accounts = bDao.selectBankAccountsByCustId(custAcc.getId());
        if(accounts == null || accounts.size() == 0){
            System.out.println("You have no accounts to withdraw from");
            return null;
        }
        System.out.println("\n==================ACCOUNTS====================");
        for(BankAccount acc : accounts)
            System.out.printf("Account Number: %s | Account type: %s | Balance: %.2f | Frozen: %s\n", acc.getAccountNumber(), acc.getType(), acc.getBalance(), acc.isFrozen());
        System.out.println("==============================================");
        return accounts;
    }

    //Case 4
    public static boolean deleteBankAccount(Scanner input, Customer custAcc){
        List<BankAccount> accounts = hasAccounts(custAcc);
        if(accounts == null)
            return false;
        System.out.print("Type the account number you wish to delete: ");
        BankAccount acc = isCustAccount(accounts, input, false);
        if(acc != null)
            return bDao.deleteBankAccountByAccNum(acc.getAccountNumber());
        else
            return false;
    }

    //Case 5
    public static boolean depositBankAccount(Scanner input, Customer custAcc){
        List<BankAccount> accounts = hasAccounts(custAcc);
        if(accounts == null)
            return false;
        System.out.print("Type the account number you wish to deposit to: ");
        BankAccount acc = isCustAccount(accounts, input, false); 
        if(acc != null){
            System.out.print("Enter the amount you wish to deposit: ");
            if(input.hasNextDouble()){
                double amount = input.nextDouble();
                input.nextLine();
                if(amount > 0)
                    return bDao.deposit(acc.getAccountNumber(), amount);
                else
                    System.out.println("Your deposit amount can't be 0 or less!");
            }
            else{
                input.nextLine();
                System.out.println("Invalid amount value");
            }
        }
        return false;
    }

    //Case 6
    public static boolean withdrawBankAccount(Scanner input, Customer custAcc){
        List<BankAccount> accounts = hasAccounts(custAcc);
        if(accounts == null)
            return false;
        System.out.print("Type the account number you wish to withdraw from: ");
        BankAccount acc = isCustAccount(accounts, input, false); 
        if(acc != null){
            if(!acc.isFrozen()){
                System.out.print("Enter the amount you wish to withdraw: ");
                if(input.hasNextDouble()){
                    double amount = input.nextDouble();
                    input.nextLine();
                    if(acc.getBalance() >= amount && amount > 0)
                        return bDao.withdraw(acc.getAccountNumber(), amount);
                    else{
                        System.out.println("Your withdrawal amount can't be greater than your account balance and can't be 0 or less!");
                    }
                }
                else{
                    input.nextLine();
                    System.out.println("Invalid amount value");
                }
            }
            else
                System.out.println("Your account is frozen! You can't withdraw from your account while it is frozen.");
        }
        return false;
    }

    //Case 7
    public static boolean transferBankAccounts(Scanner input, Customer custAcc){
        List<BankAccount> accounts = hasAccounts(custAcc);
        if(accounts == null || accounts.size() < 2){
            System.out.println("You don't have enough accounts to transfer balance");
            return false;
        }
        System.out.print("Type the your source account number: ");
        BankAccount acc1 = isCustAccount(accounts, input, false); 
        System.out.print("Type your destination account number: ");
        BankAccount acc2 = isCustAccount(accounts, input, false);
        if(acc1 != null && acc2 != null){
            if(!acc1.isFrozen()){
                System.out.print("Enter the amount you wish to transfer: ");
                if(input.hasNextDouble()){
                    double amount = input.nextDouble();
                    input.nextLine();
                    if(acc1.getBalance() >= amount && amount > 0)
                        return bDao.transferFunds(acc1.getAccountNumber(), acc2.getAccountNumber(), amount);
                    else{
                        System.out.println("Your transfer amount can't be greater than your source account balance and can't be 0 or less");
                    }
                }
                else{
                    input.nextLine();
                    System.out.println("Invalid amount value");
                }
            }
            else
                System.out.println("Your source account is frozen! You can't transfer from your account while it is frozen.");
        }
        return false;
    }

    //Helper for case 8: Displays transaction history
    public static boolean viewTransactions(List<Transaction> transactions){
        if(transactions != null && transactions.size() != 0){
            System.out.println("\n==================TRANSACTION HISTORY====================");
            for(Transaction t: transactions)
                System.out.println(t);
            System.out.println("=========================================================");
            return true;
        }
        else{
            System.out.println("You don't have any transactions for this account");
            return false;
        }
    }
}
