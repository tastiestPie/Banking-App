INSERT INTO employees (empName, empUserName)
VALUES
    ('Jensen Huang', 'JHuang'),
    ('Alice Huang', 'AHuang');

WITH new_customer AS (
    INSERT INTO customers (custName, userName)
        VALUES ('John Doe', 'JDoe2026')
        RETURNING custId),

    new_account AS (
    INSERT INTO bankAccounts (custId, balance, acctType)
    SELECT custId, 500.00, 'Checking'
    FROM new_customer
    RETURNING acctNum),

    new_transaction AS (
    INSERT INTO transactions (acctNum, transType, date, amount, resBalance)
    SELECT acctNum, 'Deposit', CURRENT_DATE, 500.00, 500.00
    FROM new_account
           RETURNING transId
    )
SELECT
    new_customer.custId,
    new_account.acctNum,
    new_transaction.transId
FROM new_customer, new_account, new_transaction;
