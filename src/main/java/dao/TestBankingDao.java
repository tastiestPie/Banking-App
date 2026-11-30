package dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import models.AccountNote;
import models.ActivityLog;
import models.ActivityLog.ActionType;
import models.BankAccount;
import models.Customer;
import models.Employee;
import models.Transaction;

public class TestBankingDao implements BankingDAO{
    Employee testEmployee = new Employee(0, "Test Employee", "testemployee");
    Customer testCustomer = new Customer(0, "Test Customer", "Test Customer");
    BankAccount testBankAccount = new BankAccount(0, 0, 0, BankAccount.AccountType.CHECKING);
    Transaction testTransaction = new Transaction(0, 0, Transaction.TransactionType.WITHDRAWAL, LocalDate.now(), 0, 0);
    AccountNote testAccountNote = new AccountNote(0, 0, "test note", Set.of("general"), LocalDate.now(), 0, -1);
    ActivityLog testActivityLog = new ActivityLog(0, ActionType.VIEW_CUSTOMER_ACCOUNT, 0, LocalDate.now());
    
    //Employee methods
    public Employee selectEmployeeById(int empId){return testEmployee;}
    public Employee selectEmployeeByUsername(String username){return testEmployee;}
    public Boolean insertIntoEmployees(Employee emp, String pwd){return true;}
    public Boolean updateEmployeeName(int empId, String newName){return true;}
    public Boolean deleteEmployeeByName(int empId){return true;}
    //Hash value of the password 'test'
    public String selectEmployeePwdById(int empId){return "$argon2id$v=19$m=15360,t=2,p=1$OR9c/vflJSjp7a/R6R7OmsaXvybeh7NixQ5A8/IEl8T1X3n3de8fdqwJK+xmdyUHkV7w1RERwbpjHgEqubnWGw$PuSZTHfpBie0ZDPTfDrjzYgWn/ebrn29ye6D6iBJu/U";}
    public Boolean updateEmployeeUsername(int empId, String newUsername){return true;}
    public Boolean updateEmployeePwd(int empId, String newPwd){return true;}

    //Customer methods
    public Customer selectCustomerById(int custId){return testCustomer;}
    public Customer selectCustomerByUsername(String username){return testCustomer;}
    public List<Customer> selectCustomerByName(String name){return List.of(testCustomer);}
    public Boolean insertIntoCustomers(Customer cust, String pwd){return true;}
    public Boolean updateCustomerName(int custId, String newName){return true;}
    public Boolean deleteCustomerByName(int custId){return true;}
    public Boolean freezeCustomerByName(int custId){return true;}
    //Hash value of the password 'test'
    public String selectCustomerPwdById(int custId){return "$argon2id$v=19$m=15360,t=2,p=1$OR9c/vflJSjp7a/R6R7OmsaXvybeh7NixQ5A8/IEl8T1X3n3de8fdqwJK+xmdyUHkV7w1RERwbpjHgEqubnWGw$PuSZTHfpBie0ZDPTfDrjzYgWn/ebrn29ye6D6iBJu/U";}
    public Boolean updateCustomerUsername(int custId, String newUsername){return true;}
    public Boolean updateCustomerPwd(int custId, String newPwd){return true;}

    //BankAccount methods
    public BankAccount selectBankAccountByAccNum(int accNum){return testBankAccount;}
    public Boolean insertIntoBankAccounts(BankAccount acc){return true;}
    public Boolean withdraw(int accNum, double amount){return true;}
    public Boolean deposit(int accNum, double amount){return true;}
    public List<BankAccount> selectBankAccountsByCustId(int custId){return List.of(testBankAccount);}
    public Boolean deleteBankAccountByAccNum(int accNum){return true;}
    public Boolean deleteBankAccountsByCustId(int custId){return true;}
    public Boolean transferFunds(int fromAccNum, int toAccNum, double amount){return true;}
    public List<BankAccount> selectSuspiciousAccounts(){return List.of(testBankAccount);} //based on account notes
    public Boolean freezeAcc(int accNum){return true;}
    public Boolean unfreezeAcc(int accNum){return true;}

    //Transaction methods
    public Transaction selectTransactionById(int transId){return testTransaction;}
    public Boolean insertIntoTransactions(Transaction trans){return true;}
    public List<Transaction> selectTransactionsByAccNum(int accNum){return List.of(testTransaction);}
    public List<Transaction> selectTransactionsByType(int accNum, Transaction.TransactionType type){return List.of(testTransaction);}
    public List<Transaction> selectTransactionsByDateRange(int accNum, LocalDate start, LocalDate end){return List.of(testTransaction);}

    //AccountNote methods
    public AccountNote selectAccountNoteById(int transId){return testAccountNote;}
    public Boolean insertIntoAccountNotes(AccountNote note){return true;}
    public List<AccountNote> selectAllAccountNotesByTags(String [] tags){return List.of(testAccountNote);}
    public List<AccountNote> selectAccountNotesByAccNum(int accNum){return List.of(testAccountNote);} //order by newest first
    public List<AccountNote> selectAccountNotesByTags(int accNum, String [] tags){return List.of(testAccountNote);} // searching account notes by 1 or more tags
    public List<AccountNote> selectAccountNotesByAuthor(int accNum, int author){return List.of(testAccountNote);}
    public List<AccountNote> selectAccountNotesByDateRange(int accNum, LocalDate start, LocalDate end){return List.of(testAccountNote);} 

    //Activity Log methods
    public ActivityLog selectActivityLogById(int logId){return testActivityLog;}
    public Boolean insertIntoActivityLogs(ActivityLog log){return true;}
    public List<ActivityLog> SelectActivityLogByAccNum(int accNum){return List.of(testActivityLog);}
    public List<ActivityLog> selectActivityLogsByEmpId(int accNum, int empId){return List.of(testActivityLog);}
    public List<ActivityLog> selectActivityLogsByAction(int accNum, ActionType action){return List.of(testActivityLog);}
    public List<ActivityLog> selectActivityLogsByDateRange(int accNum, LocalDate start, LocalDate end){return List.of(testActivityLog);}
}
