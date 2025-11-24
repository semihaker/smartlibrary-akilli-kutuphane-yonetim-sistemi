# SmartLibrary - Akıllı Kütüphane Yönetim Sistemi

Bu proje, bir üniversite kütüphanesi için geliştirilmiş, Java tabanlı basit bir konsol yönetim sistemidir. "SmartLibrary", nesneye yönelik programlama (OOP) ilkeleri kullanılarak tasarlanmış ve veritabanı işlemleri için JDBC ile SQLite entegrasyonu yapılmıştır.

## 🚀 Projenin Amacı

Uygulamanın temel amacı, bir kütüphanedeki **Kitap**, **Öğrenci** ve **Ödünç Alma** işlemlerini yönetmektir. Proje, OOP prensiplerinin ve veritabanı bağlantısının temellerini atmak için bir ödev olarak geliştirilmiştir.

## ✨ Temel Özellikler

- **Kitap Yönetimi:**
  - Yeni kitap ekleme
  - Mevcut kitap bilgilerini güncelleme
  - Kitap silme (Eğer ödünç verilmemişse)
  - Tüm kitapları listeleme
- **Öğrenci Yönetimi:**
  - Yeni öğrenci ekleme
  - Mevcut öğrenci bilgilerini güncelleme
  - Öğrenci silme (Eğer üzerinde aktif bir ödünç kaydı yoksa)
  - Tüm öğrencileri listeleme
- **Ödünç İşlemleri:**
  - Bir öğrenciye kitap ödünç verme
  - Ödünç alınan bir kitabı geri teslim alma
  - Tüm ödünç alma işlemlerini ve durumlarını (Teslim Edildi / Edilmedi) listeleme
- **Veritabanı:**
  - Uygulama ilk çalıştığında `library.db` adında bir SQLite veritabanı dosyası ve gerekli tabloları otomatik olarak oluşturur.

## 🛠️ Kullanılan Teknolojiler ve Konseptler

Bu projede, belirtilen teknik gereksinimleri karşılamak amacıyla aşağıdaki teknolojiler ve programlama konseptleri kullanılmıştır:

- **Programlama Dili:** `Java`
- **Veritabanı:** `SQLite`
- **Veritabanı Bağlantısı:** `JDBC (Java Database Connectivity)`
- **Nesneye Yönelik Programlama (OOP):**
  - **Sınıflar (Classes):** `Book`, `Student`, `Loan` gibi veri modelleri ve `BookRepository`, `Database` gibi servis sınıfları.
  - **Constructor Kullanımı:** Farklı senaryolar için (yeni kayıt, veritabanından okuma) özelleşmiş kurucu metotlar.
  - **Koleksiyonlar:** Verileri bellekte tutmak ve işlemek için `ArrayList`.
  - **Nesne İlişkileri:** Sınıflar arası ilişkiler (Kompozisyon).
- **Veritabanı İşlemleri:**
  - **CRUD Operasyonları:** (Create, Read, Update, Delete) işlemleri her modül için ayrı `Repository` sınıflarında yönetilmiştir.
  - **PreparedStatement:** SQL enjeksiyon saldırılarına karşı güvenliği artırmak ve sorguları parametrik hale getirmek için kullanılmıştır.

## 📂 Proje Yapısı

Proje, sorumlulukların ayrılması (Separation of Concerns) ilkesine uygun olarak katmanlı bir yapıda tasarlanmıştır:

- `Main.java`: Kullanıcı arayüzünü (konsol menüsü) yöneten ve uygulamanın başlangıç noktası olan ana sınıf.
- `Database.java`: Veritabanı bağlantısını kuran, bağlantıyı kapatan ve tabloları ilk kez oluşturan yardımcı sınıf.
- **Model (POJO) Sınıfları:**
  - `Book.java`: Kitap nesnesinin veri yapısını tutar.
  - `Student.java`: Öğrenci nesnesinin veri yapısını tutar.
  - `Loan.java`: Ödünç alma işleminin veri yapısını tutar.
- **Repository (Data Access) Sınıfları:**
  - `BookRepository.java`: `books` tablosu için veritabanı işlemlerini (CRUD) yapar.
  - `StudentRepository.java`: `students` tablosu için veritabanı işlemlerini yapar.
  - `LoanRepository.java`: `loans` tablosu için veritabanı işlemlerini yapar.

## ⚙️ Kurulum ve Çalıştırma

Projeyi yerel makinenizde çalıştırmak için aşağıdaki adımları izleyin:

1.  **Ön Gereksinim:** Makinenizde **Java JDK**'nın kurulu olduğundan emin olun.
2.  **Proje Dosyaları:** Tüm `.java` dosyaları ve `lib` klasörünün aynı dizinde olduğundan emin olun.
3.  **Derleme:** Proje dizininde bir terminal açın ve aşağıdaki komutu çalıştırarak tüm Java dosyalarını derleyin. `-encoding UTF-8` parametresi, Türkçe karakterlerin doğru derlenmesi için önemlidir.

    ```shell
    javac -encoding UTF-8 -cp "lib/sqlite-jdbc-3.51.0.0.jar" *.java
    ```

4.  **Çalıştırma:** Derleme işlemi başarıyla tamamlandıktan sonra, uygulamayı başlatmak için aşağıdaki komutu kullanın:

    *Windows için:*
    ```shell
    java -cp ".;lib/sqlite-jdbc-3.51.0.0.jar" Main
    ```
    *macOS/Linux için:*
    ```shell
    java -cp ".:lib/sqlite-jdbc-3.51.0.0.jar" Main
    ```
    Uygulama başlayacak ve konsolda ana menüyü göreceksiniz.

## 🗃️ Veritabanı Şeması

Uygulama, aşağıdaki yapıya sahip üç adet tablo kullanır:

**1. `books` Tablosu**
```sql
CREATE TABLE IF NOT EXISTS books (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    author TEXT NOT NULL,
    year INTEGER
);
```

**2. `students` Tablosu**
```sql
CREATE TABLE IF NOT EXISTS students (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    department TEXT NOT NULL
);
```

**3. `loans` Tablosu**
```sql
CREATE TABLE IF NOT EXISTS loans (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    bookId INTEGER NOT NULL,
    studentId INTEGER NOT NULL,
    dateBorrowed TEXT NOT NULL,
    dateReturned TEXT,
    FOREIGN KEY (bookId) REFERENCES books(id),
    FOREIGN KEY (studentId) REFERENCES students(id)
);
```
