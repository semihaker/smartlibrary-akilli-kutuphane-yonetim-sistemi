import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.util.Scanner;
import java.util.List;
import java.time.LocalDate;

/**
 * SmartLibrary konsol uygulamasinin ana sinifi.
 * Kullanici menusunu yonetir ve ilgili operasyonlari cagirir.
 */
public class Main {
    private static Scanner scanner;
    private static final BookRepository bookRepository = new BookRepository();
    private static final StudentRepository studentRepository = new StudentRepository();
    private static final LoanRepository loanRepository = new LoanRepository();

    public static void main(String[] args) {
        // Turkce karakterlerin konsolda dogru goruntulenmesi icin ayar yapiliyor.
        try {
            System.setOut(new PrintStream(System.out, true, "UTF-8"));
            scanner = new Scanner(System.in, "UTF-8");
        } catch (UnsupportedEncodingException e) {
            System.out.println("UTF-8 encoding is not supported.");
            scanner = new Scanner(System.in);
        }

        // Veritabani ve tablolar, uygulama baslarken hazirlanir.
        Database.initialize();
        System.out.println("SmartLibrary - Akilli Kutuphane Yonetim Sistemine Hos Geldiniz!");

        int choice = -1;
        while (choice != 0) {
            displayMenu();
            try {
                choice = readIntInput();
                System.out.println("-------------------------------------");
                handleMenu(choice);
            } catch (NumberFormatException e) {
                System.out.println("X Hatali giris. Lutfen menuden bir sayi secin.");
            }
        }
        System.out.println("Sistemden cikis yapildi. Iyi gunler!");
    }

    private static void displayMenu() {
        System.out.println("\n========== ANA MENU ==========");
        // Kitap Islemleri
        System.out.println("--- Kitap Islemleri ---");
        System.out.println("1. Yeni Kitap Ekle");
        System.out.println("2. Kitap Bilgisi Guncelle");
        System.out.println("3. Kitap Sil");
        System.out.println("4. Tum Kitaplari Listele");

        // Ogrenci Islemleri
        System.out.println("\n--- Ogrenci Islemleri ---");
        System.out.println("5. Yeni Ogrenci Ekle");
        System.out.println("6. Ogrenci Bilgisi Guncelle");
        System.out.println("7. Ogrenci Sil");
        System.out.println("8. Tum Ogrencileri Listele");

        // Odunc Verme Islemleri
        System.out.println("\n--- Odunc Verme Islemleri ---");
        System.out.println("9. Kitap Odunc Ver");
        System.out.println("10. Kitap Geri Al");
        System.out.println("11. Tum Odunc Islemlerini Listele");
        
        System.out.println("\n0. Cikis");
        System.out.print("Seciminiz: ");
    }

    private static void handleMenu(int choice) {
        switch (choice) {
            // Kitap
            case 1: addBook(); break;
            case 2: updateBook(); break;
            case 3: deleteBook(); break;
            case 4: listBooks(); break;
            // Ogrenci
            case 5: addStudent(); break;
            case 6: updateStudent(); break;
            case 7: deleteStudent(); break;
            case 8: listStudents(); break;
            // Odunc
            case 9: lendBook(); break;
            case 10: returnBook(); break;
            case 11: listLoans(); break;
            case 0: break;
            default:
                System.out.println("Gecersiz secim. Lutfen listedeki sayilardan birini girin.");
        }
    }

    // --- KITAP METOTLARI ---
    private static void addBook() {
        System.out.println("-> Yeni Kitap Ekleme");
        System.out.print("Baslik: ");
        String title = scanner.nextLine();
        System.out.print("Yazar: ");
        String author = scanner.nextLine();
        System.out.print("Basim Yili: ");
        int year = readIntInput();
        
        bookRepository.add(new Book(title, author, year));
    }

    private static void listBooks() {
        System.out.println("-> Tum Kitaplarin Listesi");
        List<Book> books = bookRepository.getAll();
        if (books.isEmpty()) {
            System.out.println("Kutuphanede kayitli kitap bulunmuyor.");
            return;
        }
        books.forEach(System.out::println);
    }

    private static void updateBook() {
        System.out.println("-> Kitap Bilgisi Guncelleme");
        listBooks();
        System.out.print("\nGuncellenecek kitabin ID'sini girin: ");
        int id = readIntInput();

        Book existingBook = bookRepository.getById(id);
        if (existingBook == null) {
            System.out.println("X Bu ID'ye sahip bir kitap bulunamadi.");
            return;
        }

        System.out.print("Yeni Baslik (Degistirmek istemiyorsaniz Enter'a basin): ");
        String title = scanner.nextLine();
        System.out.print("Yeni Yazar (Degistirmek istemiyorsaniz Enter'a basin): ");
        String author = scanner.nextLine();
        System.out.print("Yeni Yil (Degistirmek istemiyorsaniz 0 girin): ");
        int year = readIntInput();

        String newTitle = title.trim().isEmpty() ? existingBook.getTitle() : title;
        String newAuthor = author.trim().isEmpty() ? existingBook.getAuthor() : author;
        int newYear = (year == 0) ? existingBook.getYear() : year;

        bookRepository.update(new Book(id, newTitle, newAuthor, newYear));
    }

    private static void deleteBook() {
        System.out.println("-> Kitap Silme");
        listBooks();
        System.out.print("\nSilinecek kitabin ID'sini girin: ");
        int id = readIntInput();
        bookRepository.delete(id);
    }

    // --- OGRENCI METOTLARI ---
    private static void addStudent() {
        System.out.println("-> Yeni Ogrenci Ekleme");
        System.out.print("Ogrenci Adi Soyadi: ");
        String name = scanner.nextLine();
        System.out.print("Bolumu: ");
        String department = scanner.nextLine();

        studentRepository.add(new Student(name, department));
    }

    private static void listStudents() {
        System.out.println("-> Tum Ogrencilerin Listesi");
        List<Student> students = studentRepository.getAll();
        if (students.isEmpty()) {
            System.out.println("Sistemde kayitli ogrenci bulunmuyor.");
            return;
        }
        students.forEach(System.out::println);
    }

    private static void updateStudent() {
        System.out.println("-> Ogrenci Bilgisi Guncelleme");
        listStudents();
        System.out.print("\nGuncellenecek ogrencinin ID'sini girin: ");
        int id = readIntInput();

        Student existingStudent = studentRepository.getById(id);
        if (existingStudent == null) {
            System.out.println("X Bu ID'ye sahip bir ogrenci bulunamadi.");
            return;
        }

        System.out.print("Yeni Ad Soyad (Degistirmek istemiyorsaniz Enter'a basin): ");
        String name = scanner.nextLine();
        System.out.print("Yeni Bolum (Degistirmek istemiyorsaniz Enter'a basin): ");
        String department = scanner.nextLine();

        String newName = name.trim().isEmpty() ? existingStudent.getName() : name;
        String newDepartment = department.trim().isEmpty() ? existingStudent.getDepartment() : department;

        studentRepository.update(new Student(id, newName, newDepartment));
    }
    
    private static void deleteStudent() {
        System.out.println("-> Ogrenci Silme");
        listStudents();
        System.out.print("\nSilinecek ogrencinin ID'sini girin: ");
        int id = readIntInput();
        studentRepository.delete(id);
    }
    
    // --- ODUNC METOTLARI ---
    private static void lendBook() {
        System.out.println("-> Kitap Odunc Verme");
        listBooks();
        System.out.print("\nOdunc verilecek kitabin ID'sini girin: ");
        int bookId = readIntInput();

        System.out.println();
        listStudents();
        System.out.print("\nOdunc alacak ogrencinin ID'sini girin: ");
        int studentId = readIntInput();

        String dateBorrowed = LocalDate.now().toString();
        
        loanRepository.add(new Loan(bookId, studentId, dateBorrowed));
    }
    
    private static void listLoans() {
        System.out.println("-> Tum Odunc Islemleri");
        List<Loan> loans = loanRepository.getAll();
        if (loans.isEmpty()) {
            System.out.println("Sistemde kayitli odunc islemi bulunmuyor.");
            return;
        }
        loans.forEach(System.out::println);
    }
    
    private static void returnBook() {
        System.out.println("-> Kitap Geri Alma");
        List<Loan> activeLoans = loanRepository.getActiveLoans();

        if (activeLoans.isEmpty()) {
            System.out.println("Geri alinacak (aktif) bir odunc islemi bulunmamaktadir.");
            return;
        }

        System.out.println("--- Aktif Odunc Islemleri ---");
        activeLoans.forEach(System.out::println);

        System.out.print("\nTeslim alinan islemin ID'sini girin: ");
        int loanId = readIntInput();
        String returnDate = LocalDate.now().toString();

        boolean success = loanRepository.returnBook(loanId, returnDate);
        if (success) {
            System.out.println("V Kitap basariyla geri alindi.");
        } else {
            System.out.println("X Teslim alma islemi basarisiz. Lutfen listeden gecerli bir Islem ID'si girin.");
        }
    }

    // Kullanicidan guvenli bir sekilde integer almak icin yardimci metot
    private static int readIntInput() {
        while (true) {
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.print("Gecersiz format. Lutfen bir sayi girin: ");
            }
        }
    }
}