db.activityLog.insertOne({
    empId: 1,
    action: "Transfer",
    date: new Date()
});

db.accountNotes.insertOne({
    accNum: 1,
    note: "Employee Assisted Transfer",
    tags: ["customer-request"],
    transId: 2,
    date: new Date(),
    author: 2
});