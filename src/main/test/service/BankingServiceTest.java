package service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.util.Scanner;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import dao.BankingDAO;
import dao.BankingDAOImplementation;
import models.Customer;
import models.Employee;
import models.UserAccountInterface;

class BankingServiceTest {
    private static final String TEST_PASSWORD_HASH =
            "$argon2id$v=19$m=15360,t=2,p=1$OR9c/vflJSjp7a/R6R7OmsaXvybeh7NixQ5A8/IEl8T1X3n3de8fdqwJK+xmdyUHkV7w1RERwbpjHgEqubnWGw$PuSZTHfpBie0ZDPTfDrjzYgWn/ebrn29ye6D6iBJu/U";

    private BankingDAO dao;

    @BeforeEach
    void setUp() throws ReflectiveOperationException {
        dao = mock(BankingDAO.class);
        setDao(dao);
    }

    @AfterEach
    void tearDown() throws ReflectiveOperationException {
        setDao(new BankingDAOImplementation());
    }

    @Test
    void loginReturnsCustomerWithValidCredentials() {
        Customer customer = new Customer(10, "Test Customer", "alice");
        when(dao.selectCustomerByUsername("alice")).thenReturn(customer);
        when(dao.selectCustomerPwdById(10)).thenReturn(TEST_PASSWORD_HASH);

        UserAccountInterface loggedIn =
                BankingService.login(new Scanner("alice\ntest\n"), false);

        assertSame(customer, loggedIn);
    }

    @Test
    void loginReturnsEmployeeWithValidCredentials() {
        Employee employee = new Employee(20, "Test Employee", "worker");
        when(dao.selectEmployeeByUsername("worker")).thenReturn(employee);
        when(dao.selectEmployeePwdById(20)).thenReturn(TEST_PASSWORD_HASH);

        UserAccountInterface loggedIn =
                BankingService.login(new Scanner("worker\ntest\n"), true);

        assertSame(employee, loggedIn);
    }

    @Test
    void loginFailsWhenUsernameDoesNotExist() {
        when(dao.selectCustomerByUsername("missing")).thenReturn(null);

        assertNull(BankingService.login(new Scanner("missing\n"), false));
    }

    @Test
    void loginFailsWhenEmployeeUsernameDoesNotExist() {
        when(dao.selectEmployeeByUsername("missing")).thenReturn(null);

        assertNull(BankingService.login(new Scanner("missing\n"), true));
    }

    @Test
    void loginFailsWhenPasswordIsIncorrect() {
        Customer customer = new Customer(10, "Test Customer", "alice");
        when(dao.selectCustomerByUsername("alice")).thenReturn(customer);
        when(dao.selectCustomerPwdById(10)).thenReturn(TEST_PASSWORD_HASH);

        assertNull(BankingService.login(
                new Scanner("alice\nwrong-password\n"), false));
    }

    @Test
    void registerCustomerCreatesCustomerAndPasswordHash() {
        when(dao.insertIntoCustomers(any(Customer.class), any(String.class)))
                .thenReturn(true);

        boolean result = BankingService.registerCustomer(
                new Scanner("Jane Doe\njane\nsecret\n"));

        assertTrue(result);
        ArgumentCaptor<Customer> customerCaptor =
                ArgumentCaptor.forClass(Customer.class);
        ArgumentCaptor<String> passwordCaptor =
                ArgumentCaptor.forClass(String.class);
        verify(dao).insertIntoCustomers(
                customerCaptor.capture(), passwordCaptor.capture());

        assertEquals("Jane Doe", customerCaptor.getValue().getName());
        assertEquals("jane", customerCaptor.getValue().getUserName());
        assertFalse(passwordCaptor.getValue().isBlank());
    }

    @Test
    void registerCustomerReturnsFalseWhenDaoFails() {
        when(dao.insertIntoCustomers(any(Customer.class), any(String.class)))
                .thenReturn(false);

        boolean result = BankingService.registerCustomer(
                new Scanner("Jane Doe\njane\nsecret\n"));

        assertFalse(result);
    }

    @Test
    void registerEmployeeCreatesEmployeeAndPasswordHash() {
        when(dao.insertIntoEmployees(any(Employee.class), any(String.class)))
                .thenReturn(true);

        boolean result = BankingService.registerEmployee(
                new Scanner("John Smith\njohn\nsecret\n"));

        assertTrue(result);
        ArgumentCaptor<Employee> employeeCaptor =
                ArgumentCaptor.forClass(Employee.class);
        ArgumentCaptor<String> passwordCaptor =
                ArgumentCaptor.forClass(String.class);
        verify(dao).insertIntoEmployees(
                employeeCaptor.capture(), passwordCaptor.capture());

        assertEquals("John Smith", employeeCaptor.getValue().getName());
        assertEquals("john", employeeCaptor.getValue().getUserName());
        assertFalse(passwordCaptor.getValue().isBlank());
    }

    private static void setDao(BankingDAO replacement)
            throws ReflectiveOperationException {
        Field daoField = BankingService.class.getDeclaredField("bDao");
        daoField.setAccessible(true);
        daoField.set(null, replacement);
    }
}