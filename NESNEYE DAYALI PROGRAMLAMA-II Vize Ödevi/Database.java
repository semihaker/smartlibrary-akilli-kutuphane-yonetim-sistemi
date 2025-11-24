import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static final String DB_URL = "jdbc:sqlite:library.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initialize() {
        String createBooksTable = "CREATE TABLE IF NOT EXISTS books ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "title TEXT NOT NULL,"
                + "author TEXT NOT NULL,"
                + "year INTEGER"
                + ");";

        String createStudentsTable = "CREATE TABLE IF NOT EXISTS students ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "name TEXT NOT NULL,"
                + "department TEXT NOT NULL"
                + ");";

        String createLoansTable = "CREATE TABLE IF NOT EXISTS loans ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "bookId INTEGER NOT NULL,"
                + "studentId INTEGER NOT NULL,"
                + "dateBorrowed TEXT NOT NULL,"
                + "dateReturned TEXT,"
                + "FOREIGN KEY (bookId) REFERENCES books(id),"
                + "FOREIGN KEY (studentId) REFERENCES students(id)"
                + ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // Surucunun yuklendigini kontrol et (istege bagli ama iyi bir pratik)
            Class.forName("org.sqlite.JDBC");

            stmt.execute(createBooksTable);
            stmt.execute(createStudentsTable);
            stmt.execute(createLoansTable);
            System.out.println("Veritabani ve tablolar basariyla hazirlandi.");

        } catch (SQLException | ClassNotFoundException e) {
            System.out.println("Veritabani baslatma hatasi: " + e.getMessage());
        }
    }
}
