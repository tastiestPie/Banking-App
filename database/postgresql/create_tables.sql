DROP TABLE IF EXISTS transactions;
DROP TABLE IF EXISTS bankAccounts;
DROP TABLE IF EXISTS employees;
DROP TABLE IF EXISTS customers;

CREATE TABLE customers (
    custId SERIAL PRIMARY KEY,
    custName VARCHAR(50) NOT NULL,
    userName VARCHAR(50) UNIQUE NOT NULL,
    custPassword VARCHAR(200) NOT NULL
);

CREATE TABLE employees (
    empId SERIAL PRIMARY KEY,
    empName VARCHAR(50) NOT NULL,
    empUserName VARCHAR(50) UNIQUE NOT NULL,
    empPassword VARCHAR(200) NOT NULL
);

CREATE TABLE bankAccounts (
      accNum SERIAL PRIMARY KEY,
      custId INTEGER REFERENCES customers(custId) ON UPDATE CASCADE ON DELETE CASCADE,
      balance NUMERIC(12, 2) NOT NULL,
      acctType VARCHAR(20),
      acctFreeze BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE transactions (
    transId SERIAL PRIMARY KEY,
    accNum INTEGER REFERENCES bankAccounts(accNum) ON UPDATE CASCADE ON DELETE CASCADE,
    transType VARCHAR(50) NOT NULL,
    date DATE NOT NULL,
    amount NUMERIC(12, 2) NOT NULL,
    resBalance NUMERIC(12, 2) NOT NULL
);