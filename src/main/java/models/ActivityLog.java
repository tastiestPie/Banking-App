package models;
import java.time.LocalDate;

public class ActivityLog {
    public static enum ActionType {WIRE_TRANSFER, FREEZING, UNFREEZING, CREATE_NOTE, VIEW_CUSTOMER_ACCOUNT};
    private int logId;
    private int accNum;
    private int empId;
    private ActionType action;
    private LocalDate date;
    private static int generator = 1;

    public ActivityLog(int logId, int empId, ActionType action, int accNum, LocalDate date) {
        this.logId = logId;
        this.empId = empId;
        this.action = action;
        this.date = date;
        this.accNum = accNum;
    }

    //inserting new activity log
    public ActivityLog(int empId, ActionType action, int accNum, LocalDate date) {
        this.logId = generator++;
        this.empId = empId;
        this.action = action;
        this.date = date;
        this.accNum = accNum;
    }

    // Getters and Setters
    public int getLogId() { return logId; }
    public int getEmpId() { return empId; }
    public int getAccNum() {return accNum;}
    public ActionType getAction() { return action; }
    public LocalDate getDate() { return date; }

    public String toString(){return String.format("LogId: %d | AccNum: %d | EmpId: %d | Action: %s | Date: %s"
    , logId, accNum, empId, action, date);}
}
