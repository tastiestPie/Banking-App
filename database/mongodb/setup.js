//run mongosh ["db-connection-string"] --username [db-user-name] --file .\database\mongodb\setup.js
//make sure to replace the connection string and db username with your own

const databaseName = process.env.MONGODB_DATABASE;

if (!databaseName) {
    throw new Error("MONGODB_DATABASE has not been set as an environment variable.")
}


use(process.env.MONGODB_DATABASE);

// Drop collections if they already exist
if (db.getCollectionNames().includes("activityLog")) {
    db.activityLog.drop();
}

if (db.getCollectionNames().includes("accountNotes")) {
    db.accountNotes.drop();
}

db.activityLog.insertOne({
    _id: 0,
    empId: 1,
    accNum: 2,
    action: "WIRE_TRANSFER",
    date: new Date()
});

db.accountNotes.insertOne({
    _id: 0,
    accNum: 1,
    note: "Employee Assisted Transfer",
    tags: ["customer-request"],
    transId: 2,
    date: new Date(),
    author: 2
});