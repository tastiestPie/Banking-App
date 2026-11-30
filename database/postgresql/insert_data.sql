INSERT INTO employees (empName, empUserName, empPassword)
VALUES
    ('Jensen Huang', 'JHuang', '5f4dcc3b5aa765d61d8327deb882cf99'),
    ('Alice Huang', 'AHuang', '5f4dcc3b5aa765d61d8327deb882cf99');

WITH new_customer AS (
    INSERT INTO customers (custName, userName, custPassword)
        VALUES ('John Doe', 'JDoe2026', '5f4dcc3b5aa765d61d8327deb882cf99')
        RETURNING custId),

    new_account AS (
    INSERT INTO bankAccounts (custId, balance, acctType)
    SELECT custId, 500.00, 'Checking'
    FROM new_customer
    RETURNING accNum),

    new_transaction AS (
    INSERT INTO transactions (accNum, transType, date, amount, resBalance)
    SELECT accNum, 'Deposit', CURRENT_DATE, 500.00, 500.00
    FROM new_account
           RETURNING transId
    )
SELECT
    new_customer.custId,
    new_account.accNum,
    new_transaction.transId
FROM new_customer, new_account, new_transaction;
