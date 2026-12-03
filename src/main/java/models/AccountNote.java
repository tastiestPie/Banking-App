package models;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
public class AccountNote {
    private static final Set <String> availableTags = new HashSet<>(List.of(
        "general", "suspicious-activity", "customer-request", "wire-transfer", "identity-verified",
        "fraud-review", "account-frozen", "account-unfrozen", "large-deposit", "large-withdrawal", 
        "customer-contact", "address-change", "complaint", "follow-up-required", "resolved"
    ));
    public static int generator = 1;

    private int noteId;
    private int accNum;
    private String note;
    private Set<String> tags; //create index for tags field in account notes collection so it become multikey index
    private int transId;
    private LocalDate date;
    private int author; //EmpId

    //-1 noteId for inserting new notes and -1 transid if no related transaction
    public AccountNote(int noteId, int accNum, String note, Set<String> tags, LocalDate date, int author, int transId){
        this.noteId = noteId;
        this.accNum = accNum;
        this.note = note;
        this.tags = tags;
        this.transId = transId;
        this.date = date;
        this.author = author;
    }

    public AccountNote(int accNum, String note, Set<String> tags, LocalDate date, int author, int transId){
        this.noteId = generator++;
        this.accNum = accNum;
        this.note = note;
        this.tags = tags;
        this.transId = transId;
        this.date = date;
        this.author = author;
    }

    //Getters and Setters
    public int getNoteId(){return noteId;}
    public int getAccNum(){return accNum;}
    public String getNote(){return note;}
    public Set<String> getTags(){return tags;}
    public int getTransId(){return transId;}
    public LocalDate getDate(){return date;}
    public int getAuthor(){return author;}
    public static Set<String> getAvailableTags(){return Collections.unmodifiableSet(availableTags);} // return unmodifiable set
    public void setNote(String note){this.note = note;}

    public static boolean addTags(Set<String> tag){
        return availableTags.addAll(tag);
    }
    public boolean deleteTag(String tag){return availableTags.remove(tag);}
    public String toString(){return String.format(
        "NoteId: %d | Attached AccNum: %d | Note: %s | Tags: %s | TID: %d | Date: %s | AuthorId: %d"
        , noteId, accNum, note, tags.toString(), transId, date.toString(), author);}
}
