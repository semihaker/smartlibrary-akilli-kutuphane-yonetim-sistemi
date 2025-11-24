import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentRepository {

    public void add(Student student) {
        String sql = "INSERT INTO students(name, department) VALUES(?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getDepartment());
            pstmt.executeUpdate();
            System.out.println("[OK] Ogrenci basariyla eklendi: " + student.getName());
        } catch (SQLException e) {
            System.out.println("[HATA] Ogrenci ekleme hatasi: " + e.getMessage());
        }
    }

    public List<Student> getAll() {
        String sql = "SELECT id, name, department FROM students";
        List<Student> students = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                students.add(new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("department")
                ));
            }
        } catch (SQLException e) {
            System.out.println("[HATA] Ogrencileri listeleme hatasi: " + e.getMessage());
        }
        return students;
    }

    public void delete(int id) {
        // Silmeden once ogrencinin odunc kaydi olup olmadigini kontrol et
        if (isStudentInAnyLoan(id)) {
            System.out.println("[HATA] Bu ogrencinin (ID: " + id + ") odunc kaydi bulundugu icin silinemez.");
            return;
        }

        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("[OK] Ogrenci (ID: " + id + ") basariyla silindi.");
            } else {
                System.out.println("[HATA] Silme basarisiz. Ogrenci bulunamadi.");
            }
        } catch (SQLException e) {
            System.out.println("[HATA] Ogrenci silme hatasi: " + e.getMessage());
        }
    }

    private boolean isStudentInAnyLoan(int studentId) {
        String sql = "SELECT COUNT(*) FROM loans WHERE studentId = ?";
        try (Connection conn = Database.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.out.println("[HATA] Odunc kaydi kontrol hatasi: " + e.getMessage());
            return true; // Emin olamazsak silmeyi engelle
        }
    }

    public Student getById(int id) {
        String sql = "SELECT id, name, department FROM students WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Student(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("department")
                );
            }
        } catch (SQLException e) {
            System.out.println("[HATA] Ogrenci getirme hatasi: " + e.getMessage());
        }
        return null;
    }

    public void update(Student student) {
        String sql = "UPDATE students SET name = ?, department = ? WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, student.getName());
            pstmt.setString(2, student.getDepartment());
            pstmt.setInt(3, student.getId());
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("[OK] Ogrenci basariyla guncellendi: " + student.getName());
            } else {
                System.out.println("[HATA] Guncelleme basarisiz. Ogrenci bulunamadi.");
            }
        } catch (SQLException e) {
            System.out.println("[HATA] Ogrenci guncelleme hatasi: " + e.getMessage());
        }
    }
}
