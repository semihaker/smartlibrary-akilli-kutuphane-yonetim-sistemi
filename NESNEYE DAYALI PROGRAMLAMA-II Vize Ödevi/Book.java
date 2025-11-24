public class Book {
    private int id;
    private String title;
    private String author;
    private int year;

    // Veritabanindan okurken kullanilacak constructor
    public Book(int id, String title, String author, int year) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.year = year;
    }

    // Yeni kitap eklerken kullanilacak constructor (id otomatik atanacak)
    public Book(String title, String author, int year) {
        this.title = title;
        this.author = author;
        this.year = year;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getYear() {
        return year;
    }

    @Override
    public String toString() {
        return "ID: " + id + ", Baslik: '" + title + "'" + ", Yazar: '" + author + "'" + ", Yil: " + year;
    }
}
