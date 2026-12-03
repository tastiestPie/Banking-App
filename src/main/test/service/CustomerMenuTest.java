package service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import dao.BankingDAO;
import dao.BankingDAOImplementation;
import models.BankAccount;
import models.BankAccount.AccountType;
import models.Customer;
import models.Transaction.TransactionType;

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
        setDao(new BankingDAOImplementation());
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
    void createAccountReturnsFalseWhenDaoRejectsInsert() {
        when(dao.insertIntoBankAccounts(any(BankAccount.class))).thenReturn(false);

        assertFalse(CustomerMenu.createBankAccount(
                new Scanner("100\n1\n"), customer));
    }

    @Test
    void depositSucceedsWithPositiveAmount() {
        BankAccount account =
                new BankAccount(100, 10, 25.0, AccountType.CHECKING, false);
        when(dao.selectBankAccountsByCustId(10)).thenReturn(List.of(account));
        when(dao.selectBankAccountByAccNum(100)).thenReturn(account);
        when(dao.deposit(100, 75.0)).thenReturn(true);

        assertTrue(CustomerMenu.depositBankAccount(
                new Scanner("100\n75\n"), customer));
    }

    @Test
    void depositRejectsZeroAmount() {
        BankAccount account =
                new BankAccount(100, 10, 25.0, AccountType.CHECKING, false);
        when(dao.selectBankAccountsByCustId(10)).thenReturn(List.of(account));
        when(dao.selectBankAccountByAccNum(100)).thenReturn(account);

        assertFalse(CustomerMenu.depositBankAccount(
                new Scanner("100\n0\n"), customer));
    }

    @Test
    void depositReturnsFalseWhenDaoRejectsDeposit() {
        BankAccount account =
                new BankAccount(100, 10, 25.0, AccountType.CHECKING, false);
        when(dao.selectBankAccountsByCustId(10)).thenReturn(List.of(account));
        when(dao.selectBankAccountByAccNum(100)).thenReturn(account);
        when(dao.deposit(100, 75.0)).thenReturn(false);

        assertFalse(CustomerMenu.depositBankAccount(
                new Scanner("100\n75\n"), customer));
    }

    @Test
    void withdrawSucceedsForUnfrozenAccount() {
        BankAccount account =
                new BankAccount(100, 10, 100.0, AccountType.SAVING, false);
        when(dao.selectBankAccountsByCustId(10)).thenReturn(List.of(account));
        when(dao.selectBankAccountByAccNum(100)).thenReturn(account);
        when(dao.withdraw(100, 40.0)).thenReturn(true);

        assertTrue(CustomerMenu.withdrawBankAccount(
                new Scanner("100\n40\n"), customer));
    }

    @Test
    void withdrawRejectsFrozenAccount() {
        BankAccount account =
                new BankAccount(100, 10, 100.0, AccountType.SAVING, true);
        when(dao.selectBankAccountsByCustId(10)).thenReturn(List.of(account));
        when(dao.selectBankAccountByAccNum(100)).thenReturn(account);

        assertFalse(CustomerMenu.withdrawBankAccount(
                new Scanner("100\n40\n"), customer));
    }

    @Test
    void withdrawReturnsFalseWhenDaoRejectsWithdrawal() {
        BankAccount account =
                new BankAccount(100, 10, 100.0, AccountType.SAVING, false);
        when(dao.selectBankAccountsByCustId(10)).thenReturn(List.of(account));
        when(dao.selectBankAccountByAccNum(100)).thenReturn(account);
        when(dao.withdraw(100, 40.0)).thenReturn(false);

        assertFalse(CustomerMenu.withdrawBankAccount(
                new Scanner("100\n40\n"), customer));
    }

    @Test
    void transferRequiresTwoAccounts() {
        BankAccount account =
                new BankAccount(100, 10, 100.0, AccountType.CHECKING, false);
        when(dao.selectBankAccountsByCustId(10)).thenReturn(List.of(account));

        assertFalse(CustomerMenu.transferBankAccounts(
                new Scanner("100\n100\n50\n"), customer));
    }

    @Test
    void deleteReturnsFalseWhenDaoRejectsDeletion() {
        BankAccount account =
                new BankAccount(100, 10, 0.0, AccountType.CHECKING, false);
        when(dao.selectBankAccountsByCustId(10)).thenReturn(List.of(account));
        when(dao.selectBankAccountByAccNum(100)).thenReturn(account);
        when(dao.deleteBankAccountByAccNum(100)).thenReturn(false);

        assertFalse(CustomerMenu.deleteBankAccount(new Scanner("100\n"), customer));
    }

    @Test
    void transferReturnsFalseWhenDaoRejectsTransfer() {
        BankAccount source =
                new BankAccount(100, 10, 100.0, AccountType.CHECKING, false);
        BankAccount destination =
                new BankAccount(101, 10, 0.0, AccountType.SAVING, false);
        when(dao.selectBankAccountsByCustId(10)).thenReturn(List.of(source, destination));
        when(dao.selectBankAccountByAccNum(100)).thenReturn(source);
        when(dao.selectBankAccountByAccNum(101)).thenReturn(destination);
        when(dao.transferFunds(100, 101, 40.0)).thenReturn(false);

        assertFalse(CustomerMenu.transferBankAccounts(
                new Scanner("100\n101\n40\n"), customer));
    }

    @Test
    void accountOperationsHandleNullAccountList() {
        when(dao.selectBankAccountsByCustId(10)).thenReturn(null);

        assertFalse(CustomerMenu.deleteBankAccount(new Scanner(""), customer));
        assertFalse(CustomerMenu.depositBankAccount(new Scanner(""), customer));
        assertFalse(CustomerMenu.withdrawBankAccount(new Scanner(""), customer));
        assertFalse(CustomerMenu.transferBankAccounts(new Scanner(""), customer));
    }

    @Test
    void viewAccountsHandlesNullAccountList() {
        when(dao.selectBankAccountsByCustId(10)).thenReturn(null);

        assertDoesNotThrow(() ->
                CustomerMenu.viewAccounts(new Scanner(""), customer));
    }

    @Test
    void hasAccountsReturnsNullWhenDaoReturnsNullAccountList() {
        when(dao.selectBankAccountsByCustId(10)).thenReturn(null);

        assertNull(CustomerMenu.hasAccounts(customer));
    }

    @Test
    void accountOperationsHandleNullAccountLookup() {
        BankAccount first =
                new BankAccount(100, 10, 100.0, AccountType.CHECKING, false);
        BankAccount second =
                new BankAccount(101, 10, 0.0, AccountType.SAVING, false);
        when(dao.selectBankAccountsByCustId(10)).thenReturn(List.of(first, second));
        when(dao.selectBankAccountByAccNum(anyInt())).thenReturn(null);

        assertFalse(CustomerMenu.deleteBankAccount(new Scanner("100\n"), customer));
        assertFalse(CustomerMenu.depositBankAccount(
                new Scanner("100\n10\n"), customer));
        assertFalse(CustomerMenu.withdrawBankAccount(
                new Scanner("100\n10\n"), customer));
        assertFalse(CustomerMenu.transferBankAccounts(
                new Scanner("100\n101\n10\n"), customer));
    }

    @Test
    void transactionHistoryHandlesNullFromEveryDaoQuery() {
        BankAccount account =
                new BankAccount(100, 10, 25.0, AccountType.CHECKING, false);
        when(dao.selectTransactionsByDateRange(
                100, LocalDate.parse("2025-01-01"), LocalDate.parse("2025-01-31")))
                .thenReturn(null);
        when(dao.selectTransactionsByType(100, TransactionType.WITHDRAWAL))
                .thenReturn(null);
        when(dao.selectTransactionsByType(100, TransactionType.DEPOSIT))
                .thenReturn(null);
        when(dao.selectTransactionsByType(100, TransactionType.TRANSFER))
                .thenReturn(null);
        when(dao.selectTransactionsByAccNum(100)).thenReturn(null);

        assertDoesNotThrow(() -> {
            CustomerMenu.viewTransactionHistory(
                    new Scanner("1\n2025-01-01\n2025-01-31\n"), account);
            CustomerMenu.viewTransactionHistory(
                    new Scanner("2\n1\n"), account);
            CustomerMenu.viewTransactionHistory(
                    new Scanner("2\n2\n"), account);
            CustomerMenu.viewTransactionHistory(
                    new Scanner("2\n3\n"), account);
            CustomerMenu.viewTransactionHistory(new Scanner("3\n"), account);
        });

        verify(dao).selectTransactionsByDateRange(
                100, LocalDate.parse("2025-01-01"), LocalDate.parse("2025-01-31"));
        verify(dao).selectTransactionsByType(100, TransactionType.WITHDRAWAL);
        verify(dao).selectTransactionsByType(100, TransactionType.DEPOSIT);
        verify(dao).selectTransactionsByType(100, TransactionType.TRANSFER);
        verify(dao).selectTransactionsByAccNum(100);
    }

    private static void setDao(BankingDAO replacement)
            throws ReflectiveOperationException {
        Field daoField = CustomerMenu.class.getDeclaredField("bDao");
        daoField.setAccessible(true);
        daoField.set(null, replacement);
    }
}
