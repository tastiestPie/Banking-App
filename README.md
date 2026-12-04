# Banking-App
## The Application's Purpose
The purpose of this application is to replicate core features of a banking
application.

## Features
### For Customers
- Register an account
- Manage bank account(s)
- Deposit and Withdraw Money
- Transfer money between accounts
- Review Transactions

### For Employees
- Log In
- Assist Customers with Account Operations
- Record Notes and Activity Logs on Customer Accounts

## Technologies Used
- Java
- Maven
- PostgreSQL
- JDBC
- MongoDB
- MongoDB Java Driver
- Git and Github
- JUnit

## Project Architecture
### Presentation Layer
The presentation layer of our application is presented in the console. We provide a customer and employee 
facing menu depending on which role is logged in, and the application will take in data to pass into the 
service layer.

### Service Layer
The service layer of our application takes in data from the presentation layer and first verifies the data.
Then, it calls DAO implementations depending on what a user wants to do. This layer handles our business logic,
which includes input handling, customer/employee registration and sign in, and the general flow of our application.

### Data Access Layer
The data access layer of our application enables the service layer to access data in our PostgreSQL and MongoDB Databases.
Our application has a DAO which tells the service layer what methods are available, and we implement those methods
in order to connect to our databases and manage them using CRUD operations.

### Model Layer
The model layer is where all the object classes for our application live. Both the DAO and service layer leverage these classes
to build objects and pass relevant information to each other.

### Configuration Layer
In the config layer, we created 2 connection files for both PostgreSQL and MongoDB. For PostgreSQL, we utilize JDBC in order to
make a method that returns a connection object to execute queries on. For MongoDB, we use the Mongo Java Driver to provide
methods to open the connection to the database as well as close that connection.

## PostgreSQL Database Design
![img.png](Documentation/postgresql_schema.png)

## MongoDB Database Design
### Collection 1: accountNotes
![accountNotes_schema.png](Documentation/accountNotes_schema.png)

### Collection 2: activityLog
![activityLog_schema.png](Documentation/activityLog_schema.png)
## Database Data Types
### PostgreSQL Database
#### customers
- custid: integer (Primary Key)
- custname: string
- username: string
- custpassword: string

#### bankaccounts
- accnum: integer (Primary Key)
- custid: integer (Foreign Key referencing customers)
- balance: double
- accttype: string
- acctfreeze: boolean

Instead of keeping track of account status with a string, we opted to use a boolean instead. Because an account 
can only be ACTIVE, FROZEN, or CLOSED, we determined it would be simpler to represent status with a boolean,
where ACTIVE accounts are not frozen, FROZEN accounts are frozen, and CLOSED accounts are removed from the database.

#### transactions
- transid: integer (Primary Key)
- accnum: integer (Foreign Key referencing bankaccounts)
- transtype: string
- date: date
- amount: double
- resbalance: double

#### employees
- empid: serial
- empname: string
- empusername: string
- emppassword: string

### MonogDB Database
#### accountNotes
- id: integer
- accNum: integer
- note: String
- tags: String Array
- transId: integer
- date: date
- author: integer

#### activityLog
- id: integer
- empId: integer
- accNum: integer
- action: string
- date: date

## Tag Formatting
Our full list of tags are as follows:
"general", "suspicious-activity", "customer-request", "wire-transfer", "identity-verified",
"fraud-review", "account-frozen", "account-unfrozen", "large-deposit", "large-withdrawal",
"customer-contact", "complaint", "follow-up-required", "resolved"

## Handling of Cross-DB References
To handle cross database references, we kept stored relevant primary keys in each collection.
In accountNotes, we kept track of accNum and transId. In activityLog, we kept track of empId and accNum.
In this way, we are able to relate our collections to different tables and be able to query the relevant data 
from both databases based on a shared key.

## Strategy for Operations that Touch Both Databases
For operations that update both PostgreSQL and MongoDB simultaneously (such as wire transfers), PostgreSQL changes are committed and will not roll back if the subsequent MongoDB write fails. Instead, the user is prompted to retry the MongoDB operation as many times as needed until it succeeds, or choose to bypass it. Proceeding without the MongoDB write means that the corresponding Account Note or Activity Log will not be recorded.

## Configuration Process
This project uses Git to manage version control and Maven to handle the build process and external libraries, such as
the MongoDB Java Driver.

## How Employee Accounts are Created
From the main menu, a user is given the option to create an employee account. The service layer will take
input from the user and store those credentials in the PostgreSQL database.

We also create and insert 2 employee accounts when the PostgreSQL set up script is first ran.

## Setup and Run Instructions
### 1.) PostgreSQL Database Setup
Set up the following in your environment variables:
- POSTGRESQL_USER - the username of your postgresql installation
- POSTGRESQL_PASSWORD - the password for your username
- POSTGRESQL_URL - the url that connects to your database

Then run the following line in the terminal. Swap the bracketed field with the name of your database. Make sure you are in the root of the project before running. \
psql -U postgres -d \[insert-db-name-here] -f database/postgresql/setup.sql

### 2.) MongoDB Database Setup
Set up the following in your environment variables:
- MONGODB_DATABASE - the name of your database
- MONGODB_URI - the uri that connects to your database

Then run the following line in the terminal. Make sure to swap the bracketed fields with the relevant information
and run the script from the root of the project. \
mongosh ["db-connection-string"] --username [db-user-name] --file .\database\mongodb\setup.js

## Test instructions
Once the databases are set up, enter the application by executing the BankingService class.

If you want to view the unit tests, they are located in the src/main/test folder. We have testing for the service layer
and the data access layer.

## DAO Implementation
Both the DAO and DAO implementation are located in src/main/java/dao. The DAO is an interface which specifies which methods should
be impemented, and the DAOImplementation class implements the specified methods.

The DAOImplementation class has effectively 2 components, the methods involving JDBC and methods involving MongoDB Java Driver.
JDBC methods create a connection object in a try with resources block, make a query or update, then close the resource. Mongo Java Driver
methods leverage an already open connection with the database (opened on application start).

## Known Limitations
- From the start menu, users can make an employee account instead of a customer account. To address this limitation, we would need to introduce
a verification system that can tell if a non-logged in user has permission to make an employee account. Potentially something similar to a sign-up link that 
new employees would use.