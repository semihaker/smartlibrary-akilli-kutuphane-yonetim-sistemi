public class Loan {
    private int id;
    private int bookId;
    private int studentId;
    private String dateBorrowed;
    private String dateReturned;

    // Veritabanindan okurken
    public Loan(int id, int bookId, int studentId, String dateBorrowed, String dateReturned) {
        this.id = id;
        this.bookId = bookId;
        this.studentId = studentId;
        this.dateBorrowed = dateBorrowed;
        this.dateReturned = dateReturned;
    }

    // Yeni odunc islemi eklerken
    public Loan(int bookId, int studentId, String dateBorrowed) {
        this.bookId = bookId;
        this.studentId = studentId;
        this.dateBorrowed = dateBorrowed;
        this.dateReturned = null; // Baslangicta null
    }

    public int getId() {
        return id;
    }

    public int getBookId() {
        return bookId;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getDateBorrowed() {
        return dateBorrowed;
    }

    public String getDateReturned() {
        return dateReturned;
    }

    @Override
    public String toString() {
        String status = (dateReturned == null || dateReturned.isEmpty())
                ? "Teslim Edilmedi"
                : "Teslim Edildi (" + dateReturned + ")";
        return "Islem ID: " + id +
                ", Kitap ID: " + bookId +
                ", Ogrenci ID: " + studentId +
                ", Alinma Tarihi: '" + dateBorrowed + "'" +
                ", Durum: " + status;
    }
}
