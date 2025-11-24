import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookRepository {

    public void add(Book book) {
        String sql = "INSERT INTO books(title, author, year) VALUES(?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, book.getTitle());
            pstmt.setString(2, book.getAuthor());
            pstmt.setInt(3, book.getYear());
            pstmt.executeUpdate();
            System.out.println("[OK] Kitap basariyla eklendi: " + book.getTitle());
        } catch (SQLException e) {
            System.out.println("[HATA] Kitap ekleme hatasi: " + e.getMessage());
        }
    }

    public List<Book> getAll() {
        String sql = "SELECT id, title, author, year FROM books";
        List<Book> books = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                books.add(new Book(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("year")
                ));
            }
        } catch (SQLException e) {
            System.out.println("[HATA] Kitaplari listeleme hatasi: " + e.getMessage());
        }
        return books;
    }

    public Book getById(int id) {
        String sql = "SELECT id, title, author, year FROM books WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Book(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getInt("year")
                );
            }
        } catch (SQLException e) {
            System.out.println("[HATA] Kitap getirme hatasi: " + e.getMessage());
        }
        return null;
    }

    public void update(Book book) {
        String sql = "UPDATE books SET title = ?, author = ?, year = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, book.getTitle());
            pstmt.setString(2, book.getAuthor());
            pstmt.setInt(3, book.getYear());
            pstmt.setInt(4, book.getId());
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("[OK] Kitap basariyla guncellendi: " + book.getTitle());
            } else {
                System.out.println("[HATA] Guncelleme basarisiz. Kitap bulunamadi.");
            }
        } catch (SQLException e) {
            System.out.println("[HATA] Kitap guncelleme hatasi: " + e.getMessage());
        }
    }

    public void delete(int id) {
        // Silmeden once kitabin odunc alınıp alinmadigini kontrol et
        if (isBookInAnyLoan(id)) {
            System.out.println("[HATA] Bu kitap (ID: " + id + ") bir veya daha fazla odunc kaydinda yer aldigi icin silinemez.");
            return;
        }

        String sql = "DELETE FROM books WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("[OK] Kitap (ID: " + id + ") basariyla silindi.");
            } else {
                System.out.println("[HATA] Silme basarisiz. Kitap bulunamadi.");
            }
        } catch (SQLException e) {
            System.out.println("[HATA] Kitap silme hatasi: " + e.getMessage());
        }
    }

    private boolean isBookInAnyLoan(int bookId) {
        String sql = "SELECT COUNT(*) FROM loans WHERE bookId = ?";
        try (Connection conn = Database.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bookId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.out.println("[HATA] Odunc kaydi kontrol hatasi: " + e.getMessage());
            return true; // Emin olamazsak silmeyi engelle
        }
    }
}
