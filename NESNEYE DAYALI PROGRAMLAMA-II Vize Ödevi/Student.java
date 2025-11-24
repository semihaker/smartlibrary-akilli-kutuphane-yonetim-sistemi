public class Student {
    private int id;
    private String name;
    private String department;

    // Veritabanindan okurken
    public Student(int id, String name, String department) {
        this.id = id;
        this.name = name;
        this.department = department;
    }

    // Yeni ogrenci eklerken
    public Student(String name, String department) {
        this.name = name;
        this.department = department;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public String toString() {
        return "ID: " + id +
                ", Ad: '" + name + "'" +
                ", Bolum: '" + department + "'";
    }
}