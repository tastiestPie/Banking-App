package dao;

import config.PostgreSQLConnection;
import models.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class PostgreSQLBankingDAO implements BankingDAO{

    public static enum AccountType {CHECKING, SAVING};

    @Override
    public Employee selectEmployeeById(int empId){

        String sql = "SELECT * FROM employees WHERE empId = ? ";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, empId);

            ResultSet result = pstmt.executeQuery();

            if(result.next()){
                Integer id = result.getInt("empId");
                String name = result.getString("empname");
                String username = result.getString("empUsername");

                Employee employee = new Employee(id, name, username);
                return employee;
            }
        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
        }

        return null;
    }

    @Override
    public Employee selectEmployeeByUsername(String username) {

        String sql = "SELECT * FROM employees WHERE empUsername = ? ";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);

            ResultSet result = pstmt.executeQuery();

            if(result.next()){
                Integer id = result.getInt("empId");
                String name = result.getString("empname");
                String emp_username = result.getString("empUsername");

                Employee employee = new Employee(id, name, emp_username);
                return employee;
            }
        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Boolean insertIntoEmployees(Employee emp, String pwd) {

        String sql = "INSERT INTO employees (empName, empUsername, empPassword) VALUES (?, ?, ?)";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, emp.getName());
            pstmt.setString(2, emp.getUserName());
            pstmt.setString(3, pwd);

            try {
                int rowsUpdated = pstmt.executeUpdate();
                return rowsUpdated > 0;
            } catch (SQLException e) {
                System.out.println("Insert Failed: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Boolean updateEmployeeName(int id, String name) {

        String sql = "UPDATE employees SET empname = ? WHERE empid = ?";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setInt(2, id);
            int rowsUpdated = pstmt.executeUpdate();

            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
            return false;
        }
    }

    //Double Check intended usage (is it supposed to be by name or by id)
    @Override
    public Boolean deleteEmployeeByName(int id) {
        String sql = "DELETE FROM employees WHERE empid = ?";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rowsDeleted = pstmt.executeUpdate();

            return rowsDeleted > 0;
        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String selectEmployeePwdById(int id) {

        String sql = "SELECT emppassword FROM employees WHERE empId = ?";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);

            try(ResultSet result = pstmt.executeQuery()){
                if (result.next()) {
                    return result.getString("emppassword");
                }
            }

        } catch (SQLException e) {
            System.out.println("Query Failed: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Boolean updateEmployeeUsername(int empId, String newUsername) {
        String sql = "UPDATE employees SET empusername = ? WHERE empid = ?";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newUsername);
            pstmt.setInt(2, empId);
            int rowsUpdated = pstmt.executeUpdate();

            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.out.println("Update Failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Boolean updateEmployeePwd(int empId, String newPwd) {
        String sql = "UPDATE employees SET emppassword = ? WHERE empid = ?";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newPwd);
            pstmt.setInt(2, empId);
            int rowsUpdated = pstmt.executeUpdate();

            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Customer selectCustomerById(int id) {
        String sql = "SELECT * FROM customers WHERE custId = ? ";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);

            ResultSet result = pstmt.executeQuery();

            if(result.next()){
                Integer custId = result.getInt("custId");
                String name = result.getString("custname");
                String username = result.getString("username");

                Customer customer = new Customer(custId, name, username);
                return customer;
            }
        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Customer selectCustomerByUsername(String custUsername) {
        String sql = "SELECT * FROM customers WHERE username = ? ";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, custUsername);

            ResultSet result = pstmt.executeQuery();

            if(result.next()){
                Integer id = result.getInt("custId");
                String name = result.getString("custname");
                String username = result.getString("username");

                Customer customer = new Customer(id, name, username);
                return customer;
            }
        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Customer> selectCustomerByName(String name) {
        String sql = "SELECT * FROM customers WHERE custname = ? ";
        List<Customer> customerList = new ArrayList<>();

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);

            try(ResultSet result = pstmt.executeQuery()) {
                while (result.next()) {
                    Integer id = result.getInt("custId");
                    String custname = result.getString("custname");
                    String username = result.getString("username");

                    Customer customer = new Customer(id, custname, username);
                    customerList.add(customer);
                }
            }
            return customerList;
        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
        }

        return List.of();
    }

    @Override
    public Boolean insertIntoCustomers(Customer cust, String pwd) {
        String sql = "INSERT INTO customers (custName, username, custPassword) VALUES (?, ?, ?)";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cust.getName());
            pstmt.setString(2, cust.getUserName());
            pstmt.setString(3, pwd);

            try {
                int rowsUpdated = pstmt.executeUpdate();
                return rowsUpdated > 0;
            } catch (SQLException e) {
                System.out.println("Insert Failed: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Boolean updateCustomerName(int id, String name) {
        String sql = "UPDATE customers SET custname = ? WHERE custid = ?";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setInt(2, id);
            int rowsUpdated = pstmt.executeUpdate();

            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.out.println("Update Failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Boolean deleteCustomerByName(int id) {
        String sql = "DELETE FROM customers WHERE custid = ?";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rowsDeleted = pstmt.executeUpdate();

            return rowsDeleted > 0;
        } catch (SQLException e) {
            System.out.println("Delete Failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Boolean freezeCustomerByName(int id) {
        String sql = "UPDATE bankaccounts SET acctfreeze = ? WHERE custid = ?";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "FROZEN");
            pstmt.setInt(2, id);
            int rowsUpdated = pstmt.executeUpdate();

            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.out.println("Update Failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public String selectCustomerPwdById(int id) {
        String sql = "SELECT custpassword FROM customers WHERE custId = ?";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);

            try(ResultSet result = pstmt.executeQuery()){
                if (result.next()) {
                    return result.getString("custpassword");
                }
            }

        } catch (SQLException e) {
            System.out.println("Query Failed: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Boolean updateCustomerUsername(int id, String newUsername) {
        String sql = "UPDATE customers SET username = ? WHERE custId = ?";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newUsername);
            pstmt.setInt(2, id);
            int rowsUpdated = pstmt.executeUpdate();

            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.out.println("Update Failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Boolean updateCustomerPwd(int id, String newPwd) {
        String sql = "UPDATE customers SET custpassword = ? WHERE custId = ?";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, newPwd);
            pstmt.setInt(2, id);
            int rowsUpdated = pstmt.executeUpdate();

            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.out.println("Update Failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public BankAccount selectBankAccountByAccNum(int accNum) {
        String sql = "SELECT * FROM bankAccounts WHERE accNum = ? ";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, accNum);

            ResultSet result = pstmt.executeQuery();

            if(result.next()){
                Integer id = result.getInt("empId");
                String name = result.getString("empname");
                String username = result.getString("empUsername");

                Employee employee = new Employee(id, name, username);
                return employee;
            }
        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
        }

        return null;
    }

    @Override
    public Boolean insertIntoBankAccounts(BankAccount acc) {
        String sql = "INSERT INTO bankAccounts (custId, balance, acctType, acctFreeze) VALUES (?, ?, ?, ?)";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, acc.getCustId());
            pstmt.setDouble(2, acc.getBalance());
            pstmt.setString(3, acc.getType().name());
            pstmt.setBoolean(4, false);

            try {
                int rowsUpdated = pstmt.executeUpdate();
                return rowsUpdated > 0;
            } catch (SQLException e) {
                System.out.println("Insert Failed: " + e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<BankAccount> selectBankAccountsByCustId(int id) {
        String sql = "SELECT * FROM bankAccounts WHERE custId = ? ";
        List<BankAccount> accountList = new ArrayList<>();

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);

            try(ResultSet result = pstmt.executeQuery()) {
                while (result.next()) {
                    Integer accNum = result.getInt("accnum");
                    Integer custId = result.getInt("custId");
                    Double balance = result.getDouble("balance");
                    AccountType type = AccountType.valueOf(result.getString("accttype"));

                    BankAccount account = new BankAccount(accNum, custId, balance, type);
                    accountList.add(account);
                }
            }
            return accountList;
        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
        }

        return List.of();
    }

    @Override
    public Boolean deleteBankAccountByAccNum(int accNum) {
        String sql = "DELETE FROM bankAccounts WHERE accNum = ?";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, accNum);
            int rowsDeleted = pstmt.executeUpdate();

            return rowsDeleted > 0;
        } catch (SQLException e) {
            System.out.println("Delete Failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Boolean deleteBankAccountsByCustId(int custId) {
        String sql = "DELETE FROM bankAccounts WHERE custId = ?";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, custId);
            int rowsDeleted = pstmt.executeUpdate();

            return rowsDeleted > 0;
        } catch (SQLException e) {
            System.out.println("Delete Failed: " + e.getMessage());
            return false;
    }

    @Override
    public List<BankAccount> selectSuspiciousAccounts() {
        return List.of();
    }

    @Override
    public Boolean withdraw(int accNum, double amount) {
        return null;
    }

    @Override
    public Boolean deposit(int accNum, double amount) {
        return null;
    }

    @Override
    public Boolean transferFunds(int fromAccNum, int toAccNum, double amount) {
        return null;
    }

    @Override
    public Boolean freezeAcc(int accNum) {
        return null;
    }

    @Override
    public Boolean unfreezeAcc(int accNum) {
        return null;
    }

    @Override
    public Transaction selectTransactionById(int transId) {
        return null;
    }

    @Override
    public Boolean insertIntoTransactions(Transaction trans) {
        return null;
    }

    @Override
    public List<Transaction> selectTransactionsByAccNum(int accNum) {
        return List.of();
    }

    @Override
    public List<Transaction> selectTransactionsByType(int accNum, Transaction.TransactionType type) {
        return List.of();
    }

    @Override
    public List<Transaction> selectTransactionsByDateRange(int accNum, LocalDate start, LocalDate end) {
        return List.of();
    }

    @Override
    public AccountNote selectAccountNoteById(int noteId) {
        return null;
    }

    @Override
    public Boolean insertIntoAccountNotes(AccountNote note) {
        return null;
    }

    @Override
    public List<AccountNote> selectAccountNotesByAccNum(int accNum) {
        return List.of();
    }

    @Override
    public List<AccountNote> selectAllAccountNotesByTags(String[] tags) {
        return List.of();
    }

    @Override
    public List<AccountNote> selectAccountNotesByTags(int accNum, String[] tags) {
        return List.of();
    }

    @Override
    public List<AccountNote> selectAccountNotesByAuthor(int accNum, int author) {
        return List.of();
    }

    @Override
    public List<AccountNote> selectAccountNotesByDateRange(int accNum, LocalDate start, LocalDate end) {
        return List.of();
    }

    @Override
    public ActivityLog selectActivityLogById(int logId) {
        return null;
    }

    @Override
    public Boolean insertIntoActivityLogs(ActivityLog log) {
        return null;
    }

    @Override
    public List<ActivityLog> SelectActivityLogByAccNum(int accNum) {
        return List.of();
    }

    @Override
    public List<ActivityLog> selectActivityLogsByEmpId(int accNum, int empId) {
        return List.of();
    }

    @Override
    public List<ActivityLog> selectActivityLogsByAction(int accNum, ActivityLog.ActionType action) {
        return List.of();
    }

    @Override
    public List<ActivityLog> selectActivityLogsByDateRange(int accNum, LocalDate start, LocalDate end) {
        return List.of();
    }
}

