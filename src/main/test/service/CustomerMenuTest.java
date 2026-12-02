package service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import dao.BankingDAO;
import dao.TestBankingDao;
import models.BankAccount;
import models.BankAccount.AccountType;
import models.Customer;

class CustomerMenuTest {
    private BankingDAO dao;
    private Customer customer;

    @BeforeEach
    void setUp() throws ReflectiveOperationException {
        dao = mock(BankingDAO.class);
        setDao(dao);
        customer = new Customer(10, "Test Customer", "customer");
    }

    @AfterEach
    void tearDown() throws ReflectiveOperationException {
        setDao(new TestBankingDao());
    }

    @Test
    void createCheckingAccountSucceeds() {
        when(dao.insertIntoBankAccounts(any(BankAccount.class))).thenReturn(true);

        assertTrue(CustomerMenu.createBankAccount(
                new Scanner("250.50\n1\n"), customer));

        ArgumentCaptor<BankAccount> captor =
                ArgumentCaptor.forClass(BankAccount.class);
        verify(dao).insertIntoBankAccounts(captor.capture());
        assertTrue(captor.getValue().getBalance() == 250.50);
        assertTrue(captor.getValue().getType() == AccountType.CHECKING);
    }

    @Test
    void createAccountRejectsInvalidBalance() {
        boolean result = CustomerMenu.createBankAccount(
                new Scanner("not-a-number\n1\n"), customer);

        assertFalse(result);
    }

    @Test
    void createAccountRejectsInvalidAccountType() {
        assertFalse(CustomerMenu.createBankAccount(
                new Scanner("100\n3\n"), customer));
    }

    @Test
    void depositSucceedsWithPositiveAmount() {
        BankAccount account =
                new BankAccount(100, 10, 25.0, AccountType.CHECKING);
        when(dao.selectBankAccountsByCustId(10)).thenReturn(List.of(account));
        when(dao.selectBankAccountByAccNum(100)).thenReturn(account);
        when(dao.deposit(100, 75.0)).thenReturn(true);

        assertTrue(CustomerMenu.depositBankAccount(
                new Scanner("100\n75\n"), customer));
    }

    @Test
    void depositRejectsZeroAmount() {
        BankAccount account =
                new BankAccount(100, 10, 25.0, AccountType.CHECKING);
        when(dao.selectBankAccountsByCustId(10)).thenReturn(List.of(account));
        when(dao.selectBankAccountByAccNum(100)).thenReturn(account);

        assertFalse(CustomerMenu.depositBankAccount(
                new Scanner("100\n0\n"), customer));
    }

    @Test
    void withdrawSucceedsForUnfrozenAccount() {
        BankAccount account =
                new BankAccount(100, 10, 100.0, AccountType.SAVING);
        when(dao.selectBankAccountsByCustId(10)).thenReturn(List.of(account));
        when(dao.selectBankAccountByAccNum(100)).thenReturn(account);
        when(dao.withdraw(100, 40.0)).thenReturn(true);

        assertTrue(CustomerMenu.withdrawBankAccount(
                new Scanner("100\n40\n"), customer));
    }

    @Test
    void withdrawRejectsFrozenAccount() {
        BankAccount account =
                new BankAccount(100, 10, 100.0, AccountType.SAVING);
        account.setFrozen(true);
        when(dao.selectBankAccountsByCustId(10)).thenReturn(List.of(account));
        when(dao.selectBankAccountByAccNum(100)).thenReturn(account);

        assertFalse(CustomerMenu.withdrawBankAccount(
                new Scanner("100\n40\n"), customer));
    }

    @Test
    void transferRequiresTwoAccounts() {
        BankAccount account =
                new BankAccount(100, 10, 100.0, AccountType.CHECKING);
        when(dao.selectBankAccountsByCustId(10)).thenReturn(List.of(account));

        assertFalse(CustomerMenu.transferBankAccounts(
                new Scanner("100\n100\n50\n"), customer));
    }

    private static void setDao(BankingDAO replacement)
            throws ReflectiveOperationException {
        Field daoField = CustomerMenu.class.getDeclaredField("bDao");
        daoField.setAccessible(true);
        daoField.set(null, replacement);
    }
}
