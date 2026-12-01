package dao;
import java.time.LocalDate;
import java.util.List;

import models.AccountNote;
import models.ActivityLog;
import models.BankAccount;
import models.Customer;
import models.Employee;
import models.Transaction;
import models.ActivityLog.ActionType;

public interface BankingDAO {
    //Employee methods
    public Employee selectEmployeeById(int empId);
    public Employee selectEmployeeByUsername(String username); //username should be unique
    public Boolean insertIntoEmployees(Employee emp, String pwd);
    public Boolean updateEmployeeName(int empId, String name);
    public Boolean deleteEmployeeByName(int empId);
    public String selectEmployeePwdById(int empId);
    public Boolean updateEmployeeUsername(int empId, String newUsername);
    public Boolean updateEmployeePwd(int empId, String newPwd);

    //Customer methods
    public Customer selectCustomerById(int custId);
    public Customer selectCustomerByUsername(String username);
    public List<Customer> selectCustomerByName(String name);
    public Boolean insertIntoCustomers(Customer cust, String pwd);
    public Boolean updateCustomerName(int custId, String name);
    public Boolean deleteCustomerByName(int custId);
    public Boolean freezeCustomerByName(int custId);
    public String selectCustomerPwdById(int custId);
    public Boolean updateCustomerUsername(int custId, String newUsername);
    public Boolean updateCustomerPwd(int custId, String newPwd);

    //BankAccount methods
    public BankAccount selectBankAccountByAccNum(int accNum);
    public Boolean insertIntoBankAccounts(BankAccount acc);
    public List<BankAccount> selectBankAccountsByCustId(int custId);
    public Boolean deleteBankAccountByAccNum(int accNum);
    public Boolean deleteBankAccountsByCustId(int custId);
    public List<BankAccount> selectSuspiciousAccounts(); //based on suspicious account notes with no resolved note(story point 37)
    //Must create new banking transaction for each of the following. Must also use TCL for database as well. 
    public Boolean withdraw(int accNum, double amount);
    public Boolean deposit(int accNum, double amount);
    public Boolean transferFunds(int fromAccNum, int toAccNum, double amount);
    public Boolean freezeAcc(int accNum);
    public Boolean unfreezeAcc(int accNum);

    //Transaction methods
    public Transaction selectTransactionById(int transId);
    public Boolean insertIntoTransactions(Transaction trans); //must be used for any banking transaction
    public List<Transaction> selectTransactionsByAccNum(int accNum);
    public List<Transaction> selectTransactionsByType(int accNum, Transaction.TransactionType type);
    public List<Transaction> selectTransactionsByDateRange(int accNum, LocalDate start, LocalDate end);

    //AccountNote methods
    public AccountNote selectAccountNoteById(int noteId);
    public Boolean insertIntoAccountNotes(AccountNote note);
    public List<AccountNote> selectAccountNotesByAccNum(int accNum); //order by newest first
    public List<AccountNote> selectAllAccountNotesByTags(String [] tags);
    public List<AccountNote> selectAccountNotesByTags(int accNum, String [] tags); // searching account notes by 1 or more tags
    public List<AccountNote> selectAccountNotesByAuthor(int accNum, int author);
    public List<AccountNote> selectAccountNotesByDateRange(int accNum, LocalDate start, LocalDate end); 

    //Activity Log methods
    public ActivityLog selectActivityLogById(int logId);
    public Boolean insertIntoActivityLogs(ActivityLog log);
    public List<ActivityLog> SelectActivityLogByAccNum(int accNum);
    public List<ActivityLog> selectActivityLogsByEmpId(int accNum, int empId);
    public List<ActivityLog> selectActivityLogsByAction(int accNum, ActionType action);
    public List<ActivityLog> selectActivityLogsByDateRange(int accNum, LocalDate start, LocalDate end);

} 
