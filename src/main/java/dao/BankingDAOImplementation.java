package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.bson.Document;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Sorts;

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


public class BankingDAOImplementation implements BankingDAO{

    @Override
    public Employee selectEmployeeById(int empId){

        String sql = "SELECT * FROM employees WHERE empId = ? ";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, empId);

            ResultSet result = pstmt.executeQuery();

            if(result.next()){
                int id = result.getInt("empId");
                String name = result.getString("empname");
                String username = result.getString("empUsername");

                return new Employee(id, name, username);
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
                int id = result.getInt("empId");
                String name = result.getString("empname");
                String emp_username = result.getString("empUsername");

                return new Employee(id, name, emp_username);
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
                int custId = result.getInt("custId");
                String name = result.getString("custname");
                String username = result.getString("username");

                return new Customer(custId, name, username);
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
                int id = result.getInt("custId");
                String name = result.getString("custname");
                String username = result.getString("username");

                return new Customer(id, name, username);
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
                    int id = result.getInt("custId");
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
            pstmt.setBoolean(1, true);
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
        String sql = "SELECT * FROM bankAccounts WHERE accNum = ? ORDER BY accNum";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, accNum);

            ResultSet result = pstmt.executeQuery();

            if(result.next()){
                int acctNum = result.getInt("accnum");
                int custId = result.getInt("custId");
                double balance = result.getDouble("balance");
                AccountType type = AccountType.valueOf(result.getString("accttype").toUpperCase());
                boolean frozen = result.getBoolean("acctFreeze");
                return new BankAccount(acctNum, custId, balance, type, frozen);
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
        String sql = "SELECT * FROM bankAccounts WHERE custId = ? ORDER BY accNum";
        List<BankAccount> accountList = new ArrayList<>();

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);

            try(ResultSet result = pstmt.executeQuery()) {
                while (result.next()) {
                    int accNum = result.getInt("accnum");
                    int custId = result.getInt("custId");
                    double balance = result.getDouble("balance");
                    AccountType type = AccountType.valueOf(result.getString("accttype").toUpperCase());
                    boolean frozen = result.getBoolean("acctFreeze");
                    BankAccount account = new BankAccount(accNum, custId, balance, type, frozen);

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
    }

    @Override
    public List<BankAccount> selectSuspiciousAccounts() {

        List<AccountNote> suspiciousAccounts = selectAllAccountNotesByTags(new String[]{"suspicious-activity"});
        Set<Integer> accountNumbers = suspiciousAccounts.stream().map(AccountNote::getAccNum).collect(Collectors.toSet());
        List<BankAccount> accounts = new ArrayList<>();

        for (Integer accNum : accountNumbers) {
            BankAccount account = selectBankAccountByAccNum(accNum);

            if (account != null) {
                accounts.add(account);
            }
        }
        return accounts;
    }

    @Override
    public Boolean withdraw(int accNum, double amount) {

        if (amount <= 0) {
            return false;
        }

        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            String update = "UPDATE bankAccounts SET balance = balance - ? WHERE accNum = ? AND balance >= ? RETURNING balance";
            double balance;

            try(PreparedStatement pstmt = conn.prepareStatement(update)) {
                //Updating Account
                pstmt.setDouble(1, amount);
                pstmt.setInt(2, accNum);
                pstmt.setDouble(3, amount);

                try(ResultSet rs = pstmt.executeQuery()){
                    if(!rs.next()){
                        conn.rollback();
                        return false;
                    }
                    balance = rs.getDouble("balance");
                }

                //Then insert transaction record
                Transaction trans = new Transaction(accNum, TransactionType.WITHDRAWAL, LocalDate.now(), amount, balance);
                insertIntoTransactions(trans);

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Withdrawal Failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Boolean deposit(int accNum, double amount) {

        if (amount <= 0) {
            return false;
        }

        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            String update = "UPDATE bankAccounts SET balance = balance + ? WHERE accNum = ? RETURNING balance";
            double balance;

            try(PreparedStatement pstmt = conn.prepareStatement(update)) {
                //Updating Account
                pstmt.setDouble(1, amount);
                pstmt.setInt(2, accNum);

                try(ResultSet rs = pstmt.executeQuery()){
                    if(!rs.next()){
                        conn.rollback();
                        return false;
                    }
                    balance = rs.getDouble("balance");
                }

                //Then insert transaction record
                Transaction trans = new Transaction(accNum, TransactionType.DEPOSIT, LocalDate.now(), amount, balance);
                insertIntoTransactions(trans);

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Deposit Failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Boolean transferFunds(int fromAccNum, int toAccNum, double amount) {

        if (amount <= 0 || fromAccNum == toAccNum) {
            return false;
        }

        try (Connection conn = PostgreSQLConnection.getConnection()) {
            conn.setAutoCommit(false);
            String withdrawFrom = "UPDATE bankAccounts SET balance = balance - ? WHERE accNum = ? AND balance >= ? RETURNING balance";
            String depositTo = "UPDATE bankAccounts SET balance = balance + ? WHERE accNum = ? RETURNING balance";
            double fromAccBalance;
            double toAccBalance;

            try(PreparedStatement withdraw = conn.prepareStatement(withdrawFrom); PreparedStatement deposit = conn.prepareStatement(depositTo)) {
                //Withdrawing
                withdraw.setDouble(1, amount);
                withdraw.setInt(2, fromAccNum);
                withdraw.setDouble(3, amount);

                try(ResultSet rs1 = withdraw.executeQuery()){
                    if(!rs1.next()){
                        conn.rollback();
                        return false;
                    }
                    fromAccBalance = rs1.getDouble("balance");
                }

                //Depositing
                deposit.setDouble(1, amount);
                deposit.setInt(2, toAccNum);

                try(ResultSet rs2 = deposit.executeQuery()){
                    if(!rs2.next()){
                        conn.rollback();
                        return false;
                    }
                    toAccBalance = rs2.getDouble("balance");
                }

                //Then insert transaction record
                Transaction fromTrans = new Transaction(fromAccNum, TransactionType.TRANSFER, LocalDate.now(), amount, fromAccBalance);
                insertIntoTransactions(fromTrans);

                Transaction toTrans = new Transaction(toAccNum, TransactionType.TRANSFER, LocalDate.now(), amount, toAccBalance);
                insertIntoTransactions(toTrans);

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                return false;
            }

        } catch (SQLException e) {
            System.out.println("Deposit Failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Boolean freezeAcc(int accNum) {
        String sql = "UPDATE bankAccounts SET acctfreeze = ? WHERE accNum = ? ";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBoolean(1, true);
            pstmt.setInt(2, accNum);
            int rowsUpdated = pstmt.executeUpdate();

            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.out.println("Update Failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Boolean unfreezeAcc(int accNum) {
        String sql = "UPDATE bankAccounts SET acctfreeze = ? WHERE accNum = ? ";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBoolean(1, false);
            pstmt.setInt(2, accNum);
            int rowsUpdated = pstmt.executeUpdate();

            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.out.println("Update Failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public Transaction selectTransactionById(int transId) {
        String sql = "SELECT * FROM transactions WHERE transid = ? ORDER BY transId DESC";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, transId);

            ResultSet result = pstmt.executeQuery();

            if(result.next()){
                int id = result.getInt("transid");
                int accnum = result.getInt("accnum");
                TransactionType type = TransactionType.valueOf(result.getString("transtype").toUpperCase());
                LocalDate date = result.getDate("date").toLocalDate();
                double amount = result.getDouble("amount");
                double resbalance = result.getDouble("resbalance");

                return new Transaction(id, accnum, type, date, amount, resbalance);
            }
        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
        }

        return null;
    }

    @Override
    public Boolean insertIntoTransactions(Transaction trans) {
        String sql = "INSERT INTO transactions (accnum, transtype, date, amount, resbalance) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, trans.getAccountNumber());
            pstmt.setString(2, trans.getTransactionType().name());
            LocalDate localDate = trans.getTransactionDate();
            pstmt.setDate(3, java.sql.Date.valueOf(localDate));
            pstmt.setDouble(4, trans.getTransactionAmount());
            pstmt.setDouble(5, trans.getRemainingBalance());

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
    public List<Transaction> selectTransactionsByAccNum(int accNum) {
        String sql = "SELECT * FROM transactions WHERE accnum = ? ORDER BY transId DESC";
        List<Transaction> transactionList = new ArrayList<>();

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, accNum);

            try(ResultSet result = pstmt.executeQuery()) {
                while (result.next()) {
                    int id = result.getInt("transid");
                    TransactionType type = TransactionType.valueOf(result.getString("transtype").toUpperCase());
                    LocalDate date = result.getDate("date").toLocalDate();
                    double amount = result.getDouble("amount");
                    double resbalance = result.getDouble("resbalance");

                    Transaction transaction = new Transaction(id, accNum, type, date, amount, resbalance);
                    transactionList.add(transaction);
                }
            }
            return transactionList;
        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
        }

        return List.of();
    }

    @Override
    public List<Transaction> selectTransactionsByType(int accNum, Transaction.TransactionType type) {
        String sql = "SELECT * FROM transactions WHERE transtype = ? AND accNum = ? ORDER BY transId DESC";
        List<Transaction> transactionList = new ArrayList<>();

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, type.name());
            pstmt.setInt(2, accNum);

            try(ResultSet result = pstmt.executeQuery()) {
                while (result.next()) {
                    int id = result.getInt("transid");
                    TransactionType transtype = TransactionType.valueOf(result.getString("transtype").toUpperCase());
                    LocalDate date = result.getDate("date").toLocalDate();
                    double amount = result.getDouble("amount");
                    double resbalance = result.getDouble("resbalance");

                    Transaction transaction = new Transaction(id, accNum, transtype, date, amount, resbalance);
                    transactionList.add(transaction);
                }
            }
            return transactionList;
        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
        }

        return List.of();
    }

    @Override
    public List<Transaction> selectTransactionsByDateRange(int accNum, LocalDate start, LocalDate end) {
        String sql = "SELECT * FROM transactions WHERE accNum = ? AND date BETWEEN ? AND ? ORDER BY transId DESC ";
        List<Transaction> transactionList = new ArrayList<>();

        try (Connection conn = PostgreSQLConnection.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, accNum);
            pstmt.setDate(2, Date.valueOf(start));
            pstmt.setDate(3, Date.valueOf(end));

            try(ResultSet result = pstmt.executeQuery()) {
                while (result.next()) {
                    int id = result.getInt("transid");
                    TransactionType type = TransactionType.valueOf(result.getString("transtype").toUpperCase());
                    LocalDate date = result.getDate("date").toLocalDate();
                    double amount = result.getDouble("amount");
                    double resbalance = result.getDouble("resbalance");

                    Transaction transaction = new Transaction(id, accNum, type, date, amount, resbalance);
                    transactionList.add(transaction);
                }
            }
            return transactionList;
        } catch (SQLException e) {
            System.out.println("Connection Failed: " + e.getMessage());
        }

        return List.of();
    }

    @Override
    public AccountNote selectAccountNoteById(int noteId) {

        MongoCollection<Document> notes = MongoDBConnection.getDatabase().getCollection("accountNotes");

        Document filter = new Document("_id", noteId);
        Document result = notes.find(filter).first();

        if(result == null){
            return null;
        }

        int accNum = result.getInteger("accNum");
        String note = result.getString("note");
        List<String> tags = result.getList("tags", String.class);
        int transId = result.getInteger("transId");
        int author = result.getInteger("author");

        LocalDate date = result.getDate("date").toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        Set<String> tagList = (tags == null) ? new HashSet<>() : new HashSet<>(tags);

        return new AccountNote(noteId, accNum, note, tagList, date, author, transId);
    }

    @Override
    public Boolean insertIntoAccountNotes(AccountNote note) {

        MongoCollection<Document> notes = MongoDBConnection.getDatabase().getCollection("accountNotes");

        try {

            Document document = new Document("_id", note.getNoteId())
                    .append("accNum", note.getAccNum())
                    .append("note", note.getNote())
                    .append("tags", new ArrayList<>(note.getTags()))
                    .append("transId", note.getTransId())
                    .append("date", Date.from(
                            note.getDate()
                                    .atStartOfDay(ZoneId.systemDefault())
                                    .toInstant()
                    ))
                    .append("author", note.getAuthor());

            notes.insertOne(document);

            return true;
        } catch (Exception e) {
            System.out.println("Insert Failed: " + e.getMessage());
            return false;
        }

    }

    @Override
    public List<AccountNote> selectAccountNotesByAccNum(int accNum) {

        MongoCollection<Document> notes = MongoDBConnection.getDatabase().getCollection("accountNotes");
        Document filter = new Document("accNum", accNum);
        FindIterable<Document> results = notes.find(filter);
        List<AccountNote> accountNotes = new ArrayList<>();

        for (Document result : results.sort(Sorts.descending("_id"))) {
            int noteId = result.getInteger("_id");
            String note = result.getString("note");
            List<String> tags = result.getList("tags", String.class);
            int transId = result.getInteger("transId");
            int author = result.getInteger("author");

            LocalDate date = result.getDate("date").toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            Set<String> tagList = (tags == null) ? new HashSet<>() : new HashSet<>(tags);

            accountNotes.add(new AccountNote(noteId, accNum, note, tagList, date, author, transId));
        }
        return accountNotes;
    }

    @Override
    public List<AccountNote> selectAllAccountNotesByTags(String[] tags) {
        MongoCollection<Document> notes = MongoDBConnection.getDatabase().getCollection("accountNotes");
        Document filter = new Document("tags", new Document("$in", Arrays.asList(tags)));
        FindIterable<Document> results = notes.find(filter);
        List<AccountNote> accountNotes = new ArrayList<>();

        for (Document result : results.sort(Sorts.descending("_id"))) {
            int noteId = result.getInteger("_id");
            int accNum = result.getInteger("accNum");
            String note = result.getString("note");
            int author = result.getInteger("author");
            List<String> tagList = result.getList("tags", String.class);
            int transId = result.getInteger("transId");

            LocalDate date = result.getDate("date").toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            Set<String> tagsSet = (tagList == null) ? new HashSet<>() : new HashSet<>(tagList);

            accountNotes.add(new AccountNote(noteId, accNum, note, tagsSet, date, author, transId));
        }
        return accountNotes;
    }

    @Override
    public List<AccountNote> selectAccountNotesByTags(int accNum, String[] tags) {
        MongoCollection<Document> notes = MongoDBConnection.getDatabase().getCollection("accountNotes");
        Document filter = new Document("accNum", accNum).append("tags", new Document("$in", Arrays.asList(tags)));

        FindIterable<Document> results = notes.find(filter);
        List<AccountNote> accountNotes = new ArrayList<>();

        for (Document result : results.sort(Sorts.descending("_id"))) {
            int noteId = result.getInteger("_id");
            String note = result.getString("note");
            int author = result.getInteger("author");
            List<String> tagList = result.getList("tags", String.class);
            int transId = result.getInteger("transId");

            LocalDate date = result.getDate("date").toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            Set<String> tagsSet = (tagList == null) ? new HashSet<>() : new HashSet<>(tagList);

            accountNotes.add(new AccountNote(noteId, accNum, note, tagsSet, date, author, transId));
        }
        return accountNotes;
    }

    @Override
    public List<AccountNote> selectAccountNotesByAuthor(int accNum, int author) {
        MongoCollection<Document> notes = MongoDBConnection.getDatabase().getCollection("accountNotes");
        Document filter = new Document("accNum", accNum).append("author", author);
        FindIterable<Document> results = notes.find(filter);
        List<AccountNote> accountNotes = new ArrayList<>();

        for (Document result : results.sort(Sorts.descending("_id"))) {
            int noteId = result.getInteger("_id");
            String note = result.getString("note");
            List<String> tags = result.getList("tags", String.class);
            int transId = result.getInteger("transId");

            LocalDate date = result.getDate("date").toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            Set<String> tagList = (tags == null) ? new HashSet<>() : new HashSet<>(tags);

            accountNotes.add(new AccountNote(noteId, accNum, note, tagList, date, author, transId));
        }

        return accountNotes;
    }

    @Override
    public List<AccountNote> selectAccountNotesByDateRange(int accNum, LocalDate start, LocalDate end) {

        if (start == null || end == null || start.isAfter(end)) {
            return null;
        }

        MongoCollection<Document> notes = MongoDBConnection.getDatabase().getCollection("accountNotes");

        java.util.Date startDate = Date.from(start.atStartOfDay(ZoneId.systemDefault()).toInstant());
        java.util.Date endDate = Date.from(end.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

        Document filter = new Document("accNum", accNum).append("date", new Document("$gte", startDate).append("$lt", endDate));
        FindIterable<Document> results = notes.find(filter);
        List<AccountNote> accountNotes = new ArrayList<>();

        for (Document result : results.sort(Sorts.descending("_id"))) {
            int noteId = result.getInteger("_id");
            String note = result.getString("note");
            int author = result.getInteger("author");
            List<String> tags = result.getList("tags", String.class);
            int transId = result.getInteger("transId");

            LocalDate date = result.getDate("date").toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            Set<String> tagList = (tags == null) ? new HashSet<>() : new HashSet<>(tags);

            accountNotes.add(new AccountNote(noteId, accNum, note, tagList, date, author, transId));
        }

        return accountNotes;
    }

    @Override
    public ActivityLog selectActivityLogById(int logId) {

        MongoCollection<Document> logs = MongoDBConnection.getDatabase().getCollection("activityLog");
        Document filter = new Document("_id", logId);
        Document result = logs.find(filter).first();

        if(result == null){
            return null;
        }

        int accNum = result.getInteger("accNum");
        int empId = result.getInteger("empId");
        ActionType action = ActionType.valueOf(result.getString("action").toUpperCase());

        LocalDate date = result.getDate("date").toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

        return new ActivityLog(logId, empId, action, accNum, date);
    }

    @Override
    public Boolean insertIntoActivityLogs(ActivityLog log) {
        MongoCollection<Document> logs = MongoDBConnection.getDatabase().getCollection("activityLog");

        try {
            Document document = new Document("_id", log.getLogId())
                .append("empId", log.getEmpId())
                    .append("accNum", log.getAccNum())
                    .append("action", log.getAction().name())
                    .append("date", Date.from(
                            log.getDate()
                                    .atStartOfDay(ZoneId.systemDefault())
                                    .toInstant()
                    ));

            logs.insertOne(document);

            return true;
        } catch (Exception e) {
            System.out.println("Insert Failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<ActivityLog> SelectActivityLogByAccNum(int accNum) {
        MongoCollection<Document> notes = MongoDBConnection.getDatabase().getCollection("activityLog");
        Document filter = new Document("accNum", accNum);
        FindIterable<Document> results = notes.find(filter);
        List<ActivityLog> logs = new ArrayList<>();

        for (Document result : results.sort(Sorts.descending("_id"))) {
            int logId = result.getInteger("_id");
            int empId = result.getInteger("empId");
            ActionType action = ActionType.valueOf(result.getString("action").toUpperCase());
            LocalDate date = result.getDate("date").toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            logs.add(new ActivityLog(logId, empId, action, accNum, date));
        }

        return logs;
    }

    @Override
    public List<ActivityLog> selectActivityLogsByEmpId(int accNum, int empId) {
        MongoCollection<Document> notes = MongoDBConnection.getDatabase().getCollection("activityLog");
        Document filter = new Document("accNum", accNum).append("empId", empId);
        FindIterable<Document> results = notes.find(filter);
        List<ActivityLog> logs = new ArrayList<>();

        for (Document result : results.sort(Sorts.descending("_id"))) {
            int logId = result.getInteger("_id");
            ActionType action = ActionType.valueOf(result.getString("action").toUpperCase());
            LocalDate date = result.getDate("date").toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            logs.add(new ActivityLog(logId, empId, action, accNum, date));
        }

        return logs;
    }

    @Override
    public List<ActivityLog> selectActivityLogsByAction(int accNum, ActivityLog.ActionType action) {

        if (action == null) {
            throw new IllegalArgumentException("Action cannot be null");
        }

        MongoCollection<Document> notes = MongoDBConnection.getDatabase().getCollection("activityLog");
        Document filter = new Document("accNum", accNum).append("action", action.name());
        FindIterable<Document> results = notes.find(filter);
        List<ActivityLog> logs = new ArrayList<>();

        for (Document result : results.sort(Sorts.descending("_id"))) {
            int logId = result.getInteger("_id");
            int empId = result.getInteger("empId");
            LocalDate date = result.getDate("date").toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            logs.add(new ActivityLog(logId, empId, action, accNum, date));
        }

        return logs;
    }

    @Override
    public List<ActivityLog> selectActivityLogsByDateRange(int accNum, LocalDate start, LocalDate end) {

        if (start == null || end == null || start.isAfter(end)) {
            return null;
        }

        MongoCollection<Document> notes = MongoDBConnection.getDatabase().getCollection("activityLog");

        java.util.Date startDate = Date.from(start.atStartOfDay(ZoneId.systemDefault()).toInstant());
        java.util.Date endDate = Date.from(end.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant());

        Document filter = new Document("accNum", accNum).append("date", new Document("$gte", startDate).append("$lt", endDate));

        FindIterable<Document> results = notes.find(filter);
        List<ActivityLog> logs = new ArrayList<>();

        for (Document result : results.sort(Sorts.descending("_id"))) {
            int logId = result.getInteger("_id");
            int empId = result.getInteger("empId");
            ActionType action = ActionType.valueOf(result.getString("action").toUpperCase());
            LocalDate date = result.getDate("date").toInstant().atZone(ZoneId.systemDefault()).toLocalDate();

            logs.add(new ActivityLog(logId, empId, action, accNum, date));
        }

        return logs;
    }
}

