package service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dao.BankingDAO;
import dao.BankingDAOImplementation;
import models.AccountNote;
import models.ActivityLog;
import models.ActivityLog.ActionType;
import models.BankAccount;
import models.BankAccount.AccountType;
import models.Customer;
import models.Employee;

class EmployeeMenuTest {
    private BankingDAO dao;
    private BankingDAO viewDao;

    @BeforeEach
    void setUp() throws ReflectiveOperationException {
        dao = mock(BankingDAO.class);
        setDao(dao);
        viewDao = mock(BankingDAO.class);
        setViewDao(viewDao);
    }

    @AfterEach
    void tearDown() throws ReflectiveOperationException {
        setDao(new BankingDAOImplementation());
        setViewDao(new BankingDAOImplementation());
    }

    @Test
    void employeeCanUpdateName() {
        Employee employee = new Employee(20, "Old Name", "employee");
        when(dao.updateEmployeeName(20, "New Name")).thenReturn(true);

        assertTrue(EmployeeMenu.updateProfile(
                new Scanner("1\nNew Name\n"), employee));
    }

    @Test
    void customerCanUpdateUsername() {
        Customer customer = new Customer(10, "Customer", "old-name");
        when(dao.updateCustomerUsername(10, "new-name")).thenReturn(true);

        assertTrue(EmployeeMenu.updateProfile(
                new Scanner("2\nnew-name\n"), customer));
        verify(dao).updateCustomerUsername(10, "new-name");
    }

    @Test
    void employeeCanUpdateUsername() {
        Employee employee = new Employee(20, "Employee", "old-name");
        when(dao.updateEmployeeUsername(20, "new-name")).thenReturn(true);

        assertTrue(EmployeeMenu.updateProfile(
                new Scanner("2\nnew-name\n"), employee));
    }

    @Test
    void updateProfileRejectsInvalidOption() {
        Employee employee = new Employee(20, "Employee", "employee");

        assertFalse(EmployeeMenu.updateProfile(
                new Scanner("9\n"), employee));
    }

    @Test
    void employeeProfileUpdatesReturnFalseWhenDaoRejectsChanges() {
        Employee employee = new Employee(20, "Employee", "employee");
        when(dao.updateEmployeeName(20, "New Name")).thenReturn(false);
        when(dao.updateEmployeeUsername(20, "new-name")).thenReturn(false);
        when(dao.updateEmployeePwd(eq(20), anyString())).thenReturn(false);

        assertFalse(EmployeeMenu.updateProfile(
                new Scanner("1\nNew Name\n"), employee));
        assertFalse(EmployeeMenu.updateProfile(
                new Scanner("2\nnew-name\n"), employee));
        assertFalse(EmployeeMenu.updateProfile(
                new Scanner("3\nsecret\nsecret\n"), employee));
    }

    @Test
    void customerProfileUpdatesReturnFalseWhenDaoRejectsChanges() {
        Customer customer = new Customer(10, "Customer", "customer");
        when(dao.updateCustomerName(10, "New Name")).thenReturn(false);
        when(dao.updateCustomerUsername(10, "new-name")).thenReturn(false);
        when(dao.updateCustomerPwd(eq(10), anyString())).thenReturn(false);

        assertFalse(EmployeeMenu.updateProfile(
                new Scanner("1\nNew Name\n"), customer));
        assertFalse(EmployeeMenu.updateProfile(
                new Scanner("2\nnew-name\n"), customer));
        assertFalse(EmployeeMenu.updateProfile(
                new Scanner("3\nsecret\nsecret\n"), customer));
    }

    @Test
    void updatePasswordRejectsMismatchedConfirmation() {
        Employee employee = new Employee(20, "Employee", "employee");

        assertFalse(EmployeeMenu.updateProfile(
                new Scanner("3\nsecret\nother\n"), employee));
    }

    @Test
    void wireTransferRejectsMissingAccount() {
        Employee employee = new Employee(20, "Employee", "employee");
        when(dao.selectBankAccountByAccNum(100)).thenReturn(null);

        assertFalse(EmployeeMenu.wireTransfer(
                new Scanner("100\n200\n50\n"), employee));
    }

    @Test
    void wireTransferRejectsAmountGreaterThanBalance() {
        Employee employee = new Employee(20, "Employee", "employee");
        BankAccount source =
                new BankAccount(100, 10, 25.0, AccountType.CHECKING, false);
        BankAccount destination =
                new BankAccount(200, 11, 0.0, AccountType.CHECKING, false);
        when(dao.selectBankAccountByAccNum(100)).thenReturn(source);
        when(dao.selectBankAccountByAccNum(200)).thenReturn(destination);

        assertFalse(EmployeeMenu.wireTransfer(
                new Scanner("100\n200\n50\n"), employee));
    }

    @Test
    void wireTransferReturnsFalseWhenDaoRejectsTransfer() {
        Employee employee = new Employee(20, "Employee", "employee");
        BankAccount source =
                new BankAccount(100, 10, 100.0, AccountType.CHECKING, false);
        BankAccount destination =
                new BankAccount(200, 11, 0.0, AccountType.CHECKING, false);
        when(dao.selectBankAccountByAccNum(100)).thenReturn(source);
        when(dao.selectBankAccountByAccNum(200)).thenReturn(destination);
        when(dao.transferFunds(100, 200, 50.0)).thenReturn(false);

        assertFalse(EmployeeMenu.wireTransfer(
                new Scanner("100\n200\n50\n"), employee));
    }

    @Test
    void viewCustomerAccountsReturnsFalseWhenCustomerIdLookupIsNull() {
        when(dao.selectCustomerById(10)).thenReturn(null);

        assertFalse(EmployeeMenu.viewCustomerAccounts(new Scanner("10\n")));
    }

    @Test
    void viewCustomerAccountsReturnsFalseWhenAccountListIsNull() {
        when(dao.selectCustomerById(10))
                .thenReturn(new Customer(10, "Customer", "customer"));
        when(dao.selectBankAccountsByCustId(10)).thenReturn(null);

        assertFalse(EmployeeMenu.viewCustomerAccounts(new Scanner("10\n")));
    }

    @Test
    void viewCustomerAccountsReturnsFalseWhenUsernameLookupIsNull() {
        when(dao.selectCustomerByUsername("missing")).thenReturn(null);

        assertFalse(EmployeeMenu.viewCustomerAccounts(
                new Scanner("\nmissing\n")));
    }

    @Test
    void viewCustomerAccountsReturnsFalseWhenUsernameAccountListIsNull() {
        when(dao.selectCustomerByUsername("customer"))
                .thenReturn(new Customer(10, "Customer", "customer"));
        when(dao.selectBankAccountsByCustId(10)).thenReturn(null);

        assertFalse(EmployeeMenu.viewCustomerAccounts(
                new Scanner("\ncustomer\n")));
    }

    @Test
    void employeeMenuHandlesNullSuspiciousNotes() {
        Employee employee = new Employee(20, "Employee", "employee");
        when(dao.selectAllAccountNotesByTags(any(String[].class)))
                .thenReturn(null);

        assertDoesNotThrow(() ->
                EmployeeMenu.employeeMenu(new Scanner("4\n6\n"), employee));
        verify(dao).selectAllAccountNotesByTags(any(String[].class));
    }

    @Test
    void employeeMenuHandlesNullSearchNotes() {
        Employee employee = new Employee(20, "Employee", "employee");
        when(dao.selectAllAccountNotesByTags(any(String[].class)))
                .thenReturn(null);

        assertDoesNotThrow(() -> EmployeeMenu.employeeMenu(
                new Scanner("5\nwire-transfer\n6\n"), employee));
        verify(dao).selectAllAccountNotesByTags(any(String[].class));
    }

    @Test
    void activityLogQueriesHandleNullResults() {
        BankAccount account =
                new BankAccount(100, 10, 100.0, AccountType.CHECKING, false);
        LocalDate start = LocalDate.parse("2025-01-01");
        LocalDate end = LocalDate.parse("2025-01-31");
        when(viewDao.selectActivityLogsByDateRange(100, start, end))
                .thenReturn(null);
        when(viewDao.selectActivityLogsByAction(100, ActionType.WIRE_TRANSFER))
                .thenReturn(null);
        when(viewDao.selectActivityLogsByEmpId(100, 20)).thenReturn(null);
        when(viewDao.SelectActivityLogByAccNum(100)).thenReturn(null);

        assertDoesNotThrow(() -> {
            ViewCustomerAccount.viewActivityLogs(
                    new Scanner("1\n2025-01-01\n2025-01-31\n"), account);
            ViewCustomerAccount.viewActivityLogs(
                    new Scanner("2\nWIRE_TRANSFER\n"), account);
            ViewCustomerAccount.viewActivityLogs(new Scanner("3\n20\n"), account);
            ViewCustomerAccount.viewActivityLogs(new Scanner("4\n"), account);
        });

        verify(viewDao).selectActivityLogsByDateRange(100, start, end);
        verify(viewDao).selectActivityLogsByAction(100, ActionType.WIRE_TRANSFER);
        verify(viewDao).selectActivityLogsByEmpId(100, 20);
        verify(viewDao).SelectActivityLogByAccNum(100);
    }

    @Test
    void accountNoteQueriesHandleNullResults() {
        BankAccount account =
                new BankAccount(100, 10, 100.0, AccountType.CHECKING, false);
        LocalDate start = LocalDate.parse("2025-01-01");
        LocalDate end = LocalDate.parse("2025-01-31");
        when(viewDao.selectAccountNotesByDateRange(100, start, end))
                .thenReturn(null);
        when(viewDao.selectAccountNotesByTags(100, new String[] {"wire-transfer"}))
                .thenReturn(null);
        when(viewDao.selectAccountNotesByAuthor(100, 20)).thenReturn(null);
        when(viewDao.selectAccountNotesByAccNum(100)).thenReturn(null);

        assertDoesNotThrow(() -> {
            ViewCustomerAccount.viewNotes(
                    new Scanner("1\n2025-01-01\n2025-01-31\n"), account);
            ViewCustomerAccount.viewNotes(
                    new Scanner("2\nwire-transfer\n"), account);
            ViewCustomerAccount.viewNotes(new Scanner("3\n20\n"), account);
            ViewCustomerAccount.viewNotes(new Scanner("4\n"), account);
        });

        verify(viewDao).selectAccountNotesByDateRange(100, start, end);
        verify(viewDao).selectAccountNotesByTags(
                100, new String[] {"wire-transfer"});
        verify(viewDao).selectAccountNotesByAuthor(100, 20);
        verify(viewDao).selectAccountNotesByAccNum(100);
    }

    @Test
    void writeNoteReturnsFalseWhenDaoRejectsInsert() {
        BankAccount account =
                new BankAccount(100, 10, 100.0, AccountType.CHECKING, false);
        when(viewDao.insertIntoAccountNotes(any(AccountNote.class)))
                .thenReturn(false);

        assertFalse(ViewCustomerAccount.writeNote(
                new Scanner("Details\n\n\nn\n"), account, 20, null, -1));
    }

    @Test
    void addActivityLogHandlesDaoRejection() {
        ActivityLog log =
                new ActivityLog(20, ActionType.CREATE_NOTE, 100, LocalDate.now());
        when(viewDao.insertIntoActivityLogs(log)).thenReturn(false);

        assertDoesNotThrow(() ->
                ViewCustomerAccount.addActivityLog(new Scanner("n\n"), log));
        verify(viewDao).insertIntoActivityLogs(log);
    }

    @Test
    void freezeAndUnfreezeHandleDaoRejection() {
        BankAccount account =
                new BankAccount(100, 10, 100.0, AccountType.CHECKING, false);
        when(viewDao.freezeAcc(100)).thenReturn(false);
        when(viewDao.unfreezeAcc(100)).thenReturn(false);

        assertDoesNotThrow(() -> ViewCustomerAccount.viewAccountDetail(
                new Scanner("5\n6\n7\n"), account, 20));
        verify(viewDao).freezeAcc(100);
        verify(viewDao).unfreezeAcc(100);
    }

    private static void setDao(BankingDAO replacement)
            throws ReflectiveOperationException {
        Field daoField = EmployeeMenu.class.getDeclaredField("bDao");
        daoField.setAccessible(true);
        daoField.set(null, replacement);
    }

    private static void setViewDao(BankingDAO replacement)
            throws ReflectiveOperationException {
        Field daoField = ViewCustomerAccount.class.getDeclaredField("bDao");
        daoField.setAccessible(true);
        daoField.set(null, replacement);
    }
}
