import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LoanRepository {

    public void add(Loan loan) {
        // Kitabin zaten oduncte olup olmadigini kontrol et
        if (isBookOnLoan(loan.getBookId())) {
            System.out.println("[HATA] Bu kitap (ID: " + loan.getBookId() + ") zaten odunc verilmis ve henuz teslim edilmemis.");
            return;
        }

        String sql = "INSERT INTO loans(bookId, studentId, dateBorrowed) VALUES(?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, loan.getBookId());
            pstmt.setInt(2, loan.getStudentId());
            pstmt.setString(3, loan.getDateBorrowed());
            pstmt.executeUpdate();
            System.out.println("[OK] Kitap (ID: " + loan.getBookId() + ") ogrenciye (ID: " + loan.getStudentId() + ") basariyla odunc verildi.");
        } catch (SQLException e) {
            System.out.println("[HATA] Odunc verme islemi hatasi: " + e.getMessage());
        }
    }

    public List<Loan> getAll() {
        String sql = "SELECT id, bookId, studentId, dateBorrowed, dateReturned FROM loans";
        List<Loan> loans = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                loans.add(new Loan(
                        rs.getInt("id"),
                        rs.getInt("bookId"),
                        rs.getInt("studentId"),
                        rs.getString("dateBorrowed"),
                        rs.getString("dateReturned")
                ));
            }
        } catch (SQLException e) {
            System.out.println("[HATA] Odunc listesini alma hatasi: " + e.getMessage());
        }
        return loans;
    }

    public List<Loan> getActiveLoans() {
        String sql = "SELECT id, bookId, studentId, dateBorrowed, dateReturned FROM loans WHERE dateReturned IS NULL";
        List<Loan> loans = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                loans.add(new Loan(
                        rs.getInt("id"),
                        rs.getInt("bookId"),
                        rs.getInt("studentId"),
                        rs.getString("dateBorrowed"),
                        rs.getString("dateReturned")
                ));
            }
        } catch (SQLException e) {
            System.out.println("[HATA] Aktif odunc listesini alma hatasi: " + e.getMessage());
        }
        return loans;
    }

    // Istenen ana islev: Kitap Geri Teslim Alma
    public boolean returnBook(int loanId, String returnDate) {
        String sql = "UPDATE loans SET dateReturned = ? WHERE id = ? AND dateReturned IS NULL";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, returnDate);
            pstmt.setInt(2, loanId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.out.println("[HATA] Kitap teslim alma hatasi: " + e.getMessage());
            return false;
        }
    }

    /**
     * Bir kitabin oduncte olup olmadigini (yani teslim edilmemis bir kaydi olup olmadigini) kontrol eder.
     * @param bookId Kontrol edilecek kitabin ID'si
     * @return Kitap oduncte ise true, degilse false
     */
    private boolean isBookOnLoan(int bookId) {
        String sql = "SELECT COUNT(*) FROM loans WHERE bookId = ? AND dateReturned IS NULL";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.out.println("[HATA] Odunc kontrolu hatasi: " + e.getMessage());
        }
        return false;
    }

    public void delete(int id) {
        String sql = "DELETE FROM loans WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("[OK] Odunc kaydi (ID: " + id + ") basariyla silindi.");
            } else {
                System.out.println("[HATA] Silme basarisiz. Odunc kaydi bulunamadi.");
            }
        } catch (SQLException e) {
            System.out.println("[HATA] Odunc kaydi silme hatasi: " + e.getMessage());
        }
    }

    public Loan getById(int id) {
        String sql = "SELECT id, bookId, studentId, dateBorrowed, dateReturned FROM loans WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Loan(
                        rs.getInt("id"),
                        rs.getInt("bookId"),
                        rs.getInt("studentId"),
                        rs.getString("dateBorrowed"),
                        rs.getString("dateReturned")
                );
            }
        } catch (SQLException e) {
            System.out.println("[HATA] Odunc kaydi getirme hatasi: " + e.getMessage());
        }
        return null;
    }

    public void update(Loan loan) {
        String sql = "UPDATE loans SET bookId = ?, studentId = ?, dateBorrowed = ?, dateReturned = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, loan.getBookId());
            pstmt.setInt(2, loan.getStudentId());
            pstmt.setString(3, loan.getDateBorrowed());
            pstmt.setString(4, loan.getDateReturned());
            pstmt.setInt(5, loan.getId());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("[OK] Odunc kaydi (ID: " + loan.getId() + ") basariyla guncellendi.");
            } else {
                System.out.println("[HATA] Guncelleme basarisiz. Odunc kaydi bulunamadi.");
            }
        } catch (SQLException e) {
            System.out.println("[HATA] Odunc kaydi guncelleme hatasi: " + e.getMessage());
        }
    }
}
