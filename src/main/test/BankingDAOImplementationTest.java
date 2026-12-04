import dao.BankingDAOImplementation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import org.bson.Document;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import config.MongoDBConnection;
import config.PostgreSQLConnection;
import models.AccountNote;
import models.ActivityLog;
import models.ActivityLog.ActionType;
import models.BankAccount;
import models.BankAccount.AccountType;
import models.Customer;
import models.Employee;
import models.Transaction;
import models.Transaction.TransactionType;

/**
 * Seed data created before each test (ids are deterministic because of RESTART IDENTITY):
 *   customer 1 "Alice" / "alice"
 *   employee 1 "Emp One" / "empone"
 *   account 1 (customer 1, CHECKING, 100.00)
 *   account 2 (customer 1, SAVING,    50.00)
 */

class BankingDAOImplementationTest {

    private static final double DELTA = 0.001;
    private static final int CUST_ID = 1;
    private static final int EMP_ID = 1;
    private static final int ACC_1 = 1;
    private static final int ACC_2 = 2;

    private BankingDAOImplementation dao;
    private LocalDate today;

    @BeforeEach
    void setUp() throws Exception {
        dao = new BankingDAOImplementation();
        today = LocalDate.now();

        // Postgres: wipe everything and reset SERIAL counters
        try (Connection conn = PostgreSQLConnection.getConnection();
             Statement st = conn.createStatement()) {
            st.execute("TRUNCATE TABLE transactions, bankAccounts, employees, customers RESTART IDENTITY CASCADE");
        }

        // Mongo: wipe both collections
        MongoDBConnection.getDatabase().getCollection("accountNotes").deleteMany(new Document());
        MongoDBConnection.getDatabase().getCollection("activityLog").deleteMany(new Document());

        // Seed Postgres
        assertTrue(dao.insertIntoCustomers(new Customer("Alice", "alice"), "pw1"));
        assertTrue(dao.insertIntoEmployees(new Employee("Emp One", "empone"), "emppw"));
        assertTrue(dao.insertIntoBankAccounts(new BankAccount(CUST_ID, 100.00, AccountType.CHECKING)));
        assertTrue(dao.insertIntoBankAccounts(new BankAccount(CUST_ID, 50.00, AccountType.SAVING)));
    }

    private AccountNote note(int noteId, int accNum, Set<String> tags, int author) {
        return new AccountNote(noteId, accNum, "test note " + noteId, tags, today, author, -1);
    }

    private ActivityLog log(int logId, int empId, ActionType action, int accNum) {
        return new ActivityLog(logId, empId, action, accNum, today);
    }

    @Test
    void selectEmployeeById_returnsSeededEmployee() {
        Employee emp = dao.selectEmployeeById(EMP_ID);
        assertNotNull(emp);
        assertEquals(EMP_ID, emp.getId());
        assertEquals("Emp One", emp.getName());
        assertEquals("empone", emp.getUserName());
    }

    @Test
    void selectEmployeeByUsername_returnsSeededEmployee() {
        Employee emp = dao.selectEmployeeByUsername("empone");
        assertNotNull(emp);
        assertEquals(EMP_ID, emp.getId());
        assertEquals("Emp One", emp.getName());
    }

    @Test
    void insertIntoEmployees_insertsNewEmployee() {
        assertTrue(dao.insertIntoEmployees(new Employee("Emp Two", "emptwo"), "pw2"));
        Employee emp = dao.selectEmployeeByUsername("emptwo");
        assertNotNull(emp);
        assertEquals("Emp Two", emp.getName());
    }

    @Test
    void updateEmployeeName_changesName() {
        assertTrue(dao.updateEmployeeName(EMP_ID, "Renamed Emp"));
        assertEquals("Renamed Emp", dao.selectEmployeeById(EMP_ID).getName());
    }

    @Test
    void deleteEmployeeByName_deletesEmployeeById() {
        assertTrue(dao.deleteEmployeeByName(EMP_ID));
        assertNull(dao.selectEmployeeById(EMP_ID));
    }

    @Test
    void selectEmployeePwdById_returnsStoredPassword() {
        assertEquals("emppw", dao.selectEmployeePwdById(EMP_ID));
    }

    @Test
    void updateEmployeeUsername_changesUsername() {
        assertTrue(dao.updateEmployeeUsername(EMP_ID, "newempname"));
        assertEquals("newempname", dao.selectEmployeeById(EMP_ID).getUserName());
    }

    @Test
    void updateEmployeePwd_changesPassword() {
        assertTrue(dao.updateEmployeePwd(EMP_ID, "newpw"));
        assertEquals("newpw", dao.selectEmployeePwdById(EMP_ID));
    }

    @Test
    void selectCustomerById_returnsSeededCustomer() {
        Customer cust = dao.selectCustomerById(CUST_ID);
        assertNotNull(cust);
        assertEquals(CUST_ID, cust.getId());
        assertEquals("Alice", cust.getName());
        assertEquals("alice", cust.getUserName());
    }

    @Test
    void selectCustomerByUsername_returnsSeededCustomer() {
        Customer cust = dao.selectCustomerByUsername("alice");
        assertNotNull(cust);
        assertEquals(CUST_ID, cust.getId());
    }

    @Test
    void selectCustomerByName_returnsMatchingCustomers() {
        List<Customer> customers = dao.selectCustomerByName("Alice");
        assertEquals(1, customers.size());
        assertEquals("alice", customers.get(0).getUserName());
    }

    @Test
    void insertIntoCustomers_insertsNewCustomer() {
        assertTrue(dao.insertIntoCustomers(new Customer("Bob", "bob"), "pw2"));
        Customer cust = dao.selectCustomerByUsername("bob");
        assertNotNull(cust);
        assertEquals("Bob", cust.getName());
    }

    @Test
    void updateCustomerName_changesName() {
        assertTrue(dao.updateCustomerName(CUST_ID, "Alice Smith"));
        assertEquals("Alice Smith", dao.selectCustomerById(CUST_ID).getName());
    }

    @Test
    void freezeCustomerByName_freezesAllCustomerAccounts() {
        assertTrue(dao.freezeCustomerByName(CUST_ID));
        assertTrue(dao.selectBankAccountByAccNum(ACC_1).isFrozen());
        assertTrue(dao.selectBankAccountByAccNum(ACC_2).isFrozen());
    }

    @Test
    void selectCustomerPwdById_returnsStoredPassword() {
        assertEquals("pw1", dao.selectCustomerPwdById(CUST_ID));
    }

    @Test
    void updateCustomerUsername_changesUsername() {
        assertTrue(dao.updateCustomerUsername(CUST_ID, "alice2"));
        assertEquals("alice2", dao.selectCustomerById(CUST_ID).getUserName());
    }

    @Test
    void updateCustomerPwd_changesPassword() {
        assertTrue(dao.updateCustomerPwd(CUST_ID, "newpw"));
        assertEquals("newpw", dao.selectCustomerPwdById(CUST_ID));
    }

    @Test
    void selectBankAccountByAccNum_returnsSeededAccount() {
        BankAccount acc = dao.selectBankAccountByAccNum(ACC_1);
        assertNotNull(acc);
        assertEquals(ACC_1, acc.getAccountNumber());
        assertEquals(CUST_ID, acc.getCustId());
        assertEquals(100.00, acc.getBalance(), DELTA);
        assertEquals(AccountType.CHECKING, acc.getType());
        assertFalse(acc.isFrozen());
    }

    @Test
    void insertIntoBankAccounts_insertsNewAccount() {
        assertTrue(dao.insertIntoBankAccounts(new BankAccount(CUST_ID, 500.00, AccountType.SAVING)));
        BankAccount acc = dao.selectBankAccountByAccNum(3);
        assertNotNull(acc);
        assertEquals(500.00, acc.getBalance(), DELTA);
        assertEquals(AccountType.SAVING, acc.getType());
    }

    @Test
    void selectBankAccountsByCustId_returnsAllCustomerAccounts() {
        List<BankAccount> accounts = dao.selectBankAccountsByCustId(CUST_ID);
        assertEquals(2, accounts.size());
        assertEquals(ACC_1, accounts.get(0).getAccountNumber());
        assertEquals(ACC_2, accounts.get(1).getAccountNumber());
    }

    @Test
    void deleteBankAccountByAccNum_deletesAccount() {
        assertTrue(dao.deleteBankAccountByAccNum(ACC_1));
        assertNull(dao.selectBankAccountByAccNum(ACC_1));
    }

    @Test
    void deleteBankAccountsByCustId_deletesAllCustomerAccounts() {
        assertTrue(dao.deleteBankAccountsByCustId(CUST_ID));
        assertTrue(dao.selectBankAccountsByCustId(CUST_ID).isEmpty());
    }

    @Test
    void selectSuspiciousAccounts_returnsAccountsWithSuspiciousNote() {
        assertTrue(dao.insertIntoAccountNotes(note(1, ACC_1, Set.of("suspicious-activity"), EMP_ID)));
        assertTrue(dao.insertIntoAccountNotes(note(2, ACC_2, Set.of("general"), EMP_ID)));

        List<BankAccount> accounts = dao.selectSuspiciousAccounts();
        assertEquals(1, accounts.size());
        assertEquals(ACC_1, accounts.get(0).getAccountNumber());
    }

    @Test
    void withdraw_reducesBalanceAndRecordsTransaction() {
        assertTrue(dao.withdraw(ACC_1, 40.00));
        assertEquals(60.00, dao.selectBankAccountByAccNum(ACC_1).getBalance(), DELTA);

        List<Transaction> transactions = dao.selectTransactionsByAccNum(ACC_1);
        assertEquals(1, transactions.size());
        assertEquals(TransactionType.WITHDRAWAL, transactions.get(0).getTransactionType());
        assertEquals(60.00, transactions.get(0).getRemainingBalance(), DELTA);
    }

    @Test
    void deposit_increasesBalanceAndRecordsTransaction() {
        assertTrue(dao.deposit(ACC_1, 25.00));
        assertEquals(125.00, dao.selectBankAccountByAccNum(ACC_1).getBalance(), DELTA);

        List<Transaction> transactions = dao.selectTransactionsByAccNum(ACC_1);
        assertEquals(1, transactions.size());
        assertEquals(TransactionType.DEPOSIT, transactions.get(0).getTransactionType());
        assertEquals(125.00, transactions.get(0).getRemainingBalance(), DELTA);
    }

    @Test
    void transferFunds_movesMoneyBetweenAccounts() {
        assertTrue(dao.transferFunds(ACC_1, ACC_2, 30.00));
        assertEquals(70.00, dao.selectBankAccountByAccNum(ACC_1).getBalance(), DELTA);
        assertEquals(80.00, dao.selectBankAccountByAccNum(ACC_2).getBalance(), DELTA);

        assertEquals(1, dao.selectTransactionsByAccNum(ACC_1).size());
        assertEquals(1, dao.selectTransactionsByAccNum(ACC_2).size());
    }

    @Test
    void freezeAcc_freezesAccount() {
        assertTrue(dao.freezeAcc(ACC_1));
        assertTrue(dao.selectBankAccountByAccNum(ACC_1).isFrozen());
    }

    @Test
    void unfreezeAcc_unfreezesAccount() {
        assertTrue(dao.freezeAcc(ACC_1));
        assertTrue(dao.unfreezeAcc(ACC_1));
        assertFalse(dao.selectBankAccountByAccNum(ACC_1).isFrozen());
    }

    @Test
    void selectTransactionById_returnsInsertedTransaction() {
        assertTrue(dao.insertIntoTransactions(new Transaction(ACC_1, TransactionType.DEPOSIT, today, 25.00, 125.00)));

        Transaction trans = dao.selectTransactionById(1);
        assertNotNull(trans);
        assertEquals(1, trans.getTransactionId());
        assertEquals(ACC_1, trans.getAccountNumber());
        assertEquals(TransactionType.DEPOSIT, trans.getTransactionType());
        assertEquals(today, trans.getTransactionDate());
        assertEquals(25.00, trans.getTransactionAmount(), DELTA);
        assertEquals(125.00, trans.getRemainingBalance(), DELTA);
    }

    @Test
    void insertIntoTransactions_insertsTransaction() {
        assertTrue(dao.insertIntoTransactions(new Transaction(ACC_1, TransactionType.WITHDRAWAL, today, 10.00, 90.00)));
        assertEquals(1, dao.selectTransactionsByAccNum(ACC_1).size());
    }

    @Test
    void selectTransactionsByAccNum_returnsTransactionsNewestFirst() {
        dao.insertIntoTransactions(new Transaction(ACC_1, TransactionType.DEPOSIT, today, 10.00, 110.00));
        dao.insertIntoTransactions(new Transaction(ACC_1, TransactionType.WITHDRAWAL, today, 5.00, 105.00));
        dao.insertIntoTransactions(new Transaction(ACC_2, TransactionType.DEPOSIT, today, 1.00, 51.00));

        List<Transaction> transactions = dao.selectTransactionsByAccNum(ACC_1);
        assertEquals(2, transactions.size());
        assertEquals(2, transactions.get(0).getTransactionId());
        assertEquals(1, transactions.get(1).getTransactionId());
    }

    @Test
    void selectTransactionsByType_filtersByType() {
        dao.insertIntoTransactions(new Transaction(ACC_1, TransactionType.DEPOSIT, today, 10.00, 110.00));
        dao.insertIntoTransactions(new Transaction(ACC_1, TransactionType.WITHDRAWAL, today, 5.00, 105.00));

        List<Transaction> deposits = dao.selectTransactionsByType(ACC_1, TransactionType.DEPOSIT);
        assertEquals(1, deposits.size());
        assertEquals(TransactionType.DEPOSIT, deposits.get(0).getTransactionType());
    }

    @Test
    void selectTransactionsByDateRange_returnsTransactionsInsideRange() {
        dao.insertIntoTransactions(new Transaction(ACC_1, TransactionType.DEPOSIT, today, 10.00, 110.00));
        dao.insertIntoTransactions(new Transaction(ACC_1, TransactionType.DEPOSIT, today.minusDays(30), 10.00, 100.00));

        List<Transaction> transactions = dao.selectTransactionsByDateRange(ACC_1, today.minusDays(1), today.plusDays(1));
        assertEquals(1, transactions.size());
        assertEquals(today, transactions.get(0).getTransactionDate());
    }

    @Test
    void selectAccountNoteById_returnsInsertedNote() {
        assertTrue(dao.insertIntoAccountNotes(note(1, ACC_1, Set.of("general", "complaint"), EMP_ID)));

        AccountNote found = dao.selectAccountNoteById(1);
        assertNotNull(found);
        assertEquals(1, found.getNoteId());
        assertEquals(ACC_1, found.getAccNum());
        assertEquals("test note 1", found.getNote());
        assertEquals(Set.of("general", "complaint"), found.getTags());
        assertEquals(EMP_ID, found.getAuthor());
        assertEquals(-1, found.getTransId());
        assertEquals(today, found.getDate());
    }

    @Test
    void insertIntoAccountNotes_insertsNote() {
        assertTrue(dao.insertIntoAccountNotes(note(1, ACC_1, Set.of("general"), EMP_ID)));
        assertNotNull(dao.selectAccountNoteById(1));
    }

    @Test
    void selectAccountNotesByAccNum_returnsNotesForAccountNewestFirst() {
        dao.insertIntoAccountNotes(note(1, ACC_1, Set.of("general"), EMP_ID));
        dao.insertIntoAccountNotes(note(2, ACC_1, Set.of("general"), EMP_ID));
        dao.insertIntoAccountNotes(note(3, ACC_2, Set.of("general"), EMP_ID));

        List<AccountNote> notes = dao.selectAccountNotesByAccNum(ACC_1);
        assertEquals(2, notes.size());
        assertEquals(2, notes.get(0).getNoteId());
        assertEquals(1, notes.get(1).getNoteId());
    }

    @Test
    void selectAllAccountNotesByTags_returnsNotesAcrossAccounts() {
        dao.insertIntoAccountNotes(note(1, ACC_1, Set.of("fraud-review"), EMP_ID));
        dao.insertIntoAccountNotes(note(2, ACC_2, Set.of("fraud-review"), EMP_ID));
        dao.insertIntoAccountNotes(note(3, ACC_2, Set.of("general"), EMP_ID));

        List<AccountNote> notes = dao.selectAllAccountNotesByTags(new String[]{"fraud-review"});
        assertEquals(2, notes.size());
    }

    @Test
    void selectAccountNotesByTags_returnsMatchingNotesForAccount() {
        dao.insertIntoAccountNotes(note(1, ACC_1, Set.of("fraud-review"), EMP_ID));
        dao.insertIntoAccountNotes(note(2, ACC_1, Set.of("general"), EMP_ID));
        dao.insertIntoAccountNotes(note(3, ACC_2, Set.of("fraud-review"), EMP_ID));

        List<AccountNote> notes = dao.selectAccountNotesByTags(ACC_1, new String[]{"fraud-review"});
        assertEquals(1, notes.size());
        assertEquals(1, notes.get(0).getNoteId());
    }

    @Test
    void selectAccountNotesByAuthor_returnsNotesWrittenByAuthor() {
        dao.insertIntoAccountNotes(note(1, ACC_1, Set.of("general"), 1));
        dao.insertIntoAccountNotes(note(2, ACC_1, Set.of("general"), 2));

        List<AccountNote> notes = dao.selectAccountNotesByAuthor(ACC_1, 1);
        assertEquals(1, notes.size());
        assertEquals(1, notes.get(0).getAuthor());
    }

    @Test
    void selectAccountNotesByDateRange_returnsNotesInsideRange() {
        dao.insertIntoAccountNotes(note(1, ACC_1, Set.of("general"), EMP_ID));
        dao.insertIntoAccountNotes(new AccountNote(2, ACC_1, "old note", Set.of("general"), today.minusDays(30), EMP_ID, -1));

        List<AccountNote> notes = dao.selectAccountNotesByDateRange(ACC_1, today.minusDays(1), today.plusDays(1));
        assertEquals(1, notes.size());
        assertEquals(1, notes.get(0).getNoteId());
    }

    @Test
    void selectActivityLogById_returnsInsertedLog() {
        assertTrue(dao.insertIntoActivityLogs(log(1, EMP_ID, ActionType.FREEZING, ACC_1)));

        ActivityLog found = dao.selectActivityLogById(1);
        assertNotNull(found);
        assertEquals(1, found.getLogId());
        assertEquals(EMP_ID, found.getEmpId());
        assertEquals(ACC_1, found.getAccNum());
        assertEquals(ActionType.FREEZING, found.getAction());
        assertEquals(today, found.getDate());
    }

    @Test
    void insertIntoActivityLogs_insertsLog() {
        assertTrue(dao.insertIntoActivityLogs(log(1, EMP_ID, ActionType.CREATE_NOTE, ACC_1)));
        assertNotNull(dao.selectActivityLogById(1));
    }

    @Test
    void SelectActivityLogByAccNum_returnsLogsForAccountNewestFirst() {
        dao.insertIntoActivityLogs(log(1, EMP_ID, ActionType.FREEZING, ACC_1));
        dao.insertIntoActivityLogs(log(2, EMP_ID, ActionType.UNFREEZING, ACC_1));
        dao.insertIntoActivityLogs(log(3, EMP_ID, ActionType.FREEZING, ACC_2));

        List<ActivityLog> logs = dao.SelectActivityLogByAccNum(ACC_1);
        assertEquals(2, logs.size());
        assertEquals(2, logs.get(0).getLogId());
        assertEquals(1, logs.get(1).getLogId());
    }

    @Test
    void selectActivityLogsByEmpId_returnsLogsForEmployee() {
        dao.insertIntoActivityLogs(log(1, 1, ActionType.FREEZING, ACC_1));
        dao.insertIntoActivityLogs(log(2, 2, ActionType.FREEZING, ACC_1));

        List<ActivityLog> logs = dao.selectActivityLogsByEmpId(ACC_1, 1);
        assertEquals(1, logs.size());
        assertEquals(1, logs.get(0).getEmpId());
    }

    @Test
    void selectActivityLogsByAction_returnsLogsWithMatchingAction() {
        dao.insertIntoActivityLogs(log(1, EMP_ID, ActionType.FREEZING, ACC_1));
        dao.insertIntoActivityLogs(log(2, EMP_ID, ActionType.UNFREEZING, ACC_1));

        List<ActivityLog> logs = dao.selectActivityLogsByAction(ACC_1, ActionType.FREEZING);
        assertEquals(1, logs.size());
        assertEquals(ActionType.FREEZING, logs.get(0).getAction());
    }

    @Test
    void selectActivityLogsByDateRange_returnsLogsInsideRange() {
        dao.insertIntoActivityLogs(log(1, EMP_ID, ActionType.FREEZING, ACC_1));
        dao.insertIntoActivityLogs(new ActivityLog(2, EMP_ID, ActionType.FREEZING, ACC_1, today.minusDays(30)));

        List<ActivityLog> logs = dao.selectActivityLogsByDateRange(ACC_1, today.minusDays(1), today.plusDays(1));
        assertEquals(1, logs.size());
        assertEquals(1, logs.get(0).getLogId());
    }
}
