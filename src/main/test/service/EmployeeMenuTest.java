package service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import dao.BankingDAO;
import dao.TestBankingDao;
import models.BankAccount;
import models.BankAccount.AccountType;
import models.Customer;
import models.Employee;

class EmployeeMenuTest {
    private BankingDAO dao;

    @BeforeEach
    void setUp() throws ReflectiveOperationException {
        dao = mock(BankingDAO.class);
        setDao(dao);
    }

    @AfterEach
    void tearDown() throws ReflectiveOperationException {
        setDao(new TestBankingDao());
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
                new BankAccount(100, 10, 25.0, AccountType.CHECKING);
        BankAccount destination =
                new BankAccount(200, 11, 0.0, AccountType.CHECKING);
        when(dao.selectBankAccountByAccNum(100)).thenReturn(source);
        when(dao.selectBankAccountByAccNum(200)).thenReturn(destination);

        assertFalse(EmployeeMenu.wireTransfer(
                new Scanner("100\n200\n50\n"), employee));
    }

    private static void setDao(BankingDAO replacement)
            throws ReflectiveOperationException {
        Field daoField = EmployeeMenu.class.getDeclaredField("bDao");
        daoField.setAccessible(true);
        daoField.set(null, replacement);
    }
}
