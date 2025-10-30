import java.util.*;

// ========================== MODEL CLASSES ==========================
class Course {
    private int courseId;
    private String courseName;
    private String duration;

    public Course(int courseId, String courseName, String duration) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.duration = duration;
    }

    public int getCourseId() { return courseId; }
    public String getCourseName() { return courseName; }

    @Override
    public String toString() {
        return "📘 Course: " + courseName + " (" + duration + ")";
    }
}

class Student {
    private int id;
    private String name;
    private Course course;
    private double balance;

    public Student(int id, String name, Course course, double balance) {
        this.id = id;
        this.name = name;
        this.course = course;
        this.balance = balance;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public Course getCourse() { return course; }
    public double getBalance() { return balance; }

    public void setName(String name) { this.name = name; }
    public void setCourse(Course course) { this.course = course; }
    public void setBalance(double balance) { this.balance = balance; }

    @Override
    public String toString() {
        return "🎓 Student ID: " + id + ", Name: " + name + ", " + course + ", 💰 Balance: " + balance;
    }
}

// ========================== DAO LAYER (Simulated Hibernate CRUD) ==========================
class StudentDAO {
    private final Map<Integer, Student> db = new HashMap<>();

    public void save(Student s) {
        db.put(s.getId(), s);
        System.out.println("✅ Student added successfully!");
    }

    public Student get(int id) {
        return db.get(id);
    }

    public void update(Student s) {
        db.put(s.getId(), s);
        System.out.println("✅ Student updated successfully!");
    }

    public void delete(int id) {
        db.remove(id);
        System.out.println("🗑️ Student deleted successfully!");
    }

    public void listAll() {
        if (db.isEmpty()) System.out.println("⚠️ No students found!");
        else db.values().forEach(System.out::println);
    }
}

// ========================== SERVICE LAYER (Simulating Spring + Transactions) ==========================
class FeeService {
    private StudentDAO dao;

    public FeeService(StudentDAO dao) {
        this.dao = dao;
    }

    // Transaction simulation
    public void payFees(int id, double amount) {
        Student s = dao.get(id);
        if (s == null) {
            System.out.println("❌ Student not found!");
            return;
        }

        try {
            double newBalance = s.getBalance() - amount;
            if (newBalance < 0) throw new Exception("Insufficient balance for transaction!");
            s.setBalance(newBalance);
            dao.update(s);
            System.out.println("💸 Payment successful! New balance: " + s.getBalance());
        } catch (Exception e) {
            System.out.println("🚫 Transaction failed: " + e.getMessage());
            System.out.println("🔁 Rolling back transaction...");
        }
    }

    public void refund(int id, double amount) {
        Student s = dao.get(id);
        if (s == null) {
            System.out.println("❌ Student not found!");
            return;
        }

        s.setBalance(s.getBalance() + amount);
        dao.update(s);
        System.out.println("💰 Refund successful! New balance: " + s.getBalance());
    }
}

// ========================== CONFIGURATION (Simulated @Configuration) ==========================
class AppConfig {
    public StudentDAO studentDAO() {
        return new StudentDAO();
    }

    public FeeService feeService() {
        return new FeeService(studentDAO());
    }
}

// ========================== MAIN APPLICATION ==========================
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        AppConfig config = new AppConfig();
        StudentDAO dao = config.studentDAO();
        FeeService feeService = config.feeService();

        while (true) {
            System.out.println("\n=== 🎓 ONLINE STUDENT MANAGEMENT SYSTEM ===");
            System.out.println("1️⃣ Add Student");
            System.out.println("2️⃣ View All Students");
            System.out.println("3️⃣ Update Student");
            System.out.println("4️⃣ Delete Student");
            System.out.println("5️⃣ Pay Fees");
            System.out.println("6️⃣ Refund Fees");
            System.out.println("7️⃣ Exit");
            System.out.print("👉 Enter your choice: ");
            int ch = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (ch) {
                case 1 -> {
                    System.out.print("Enter ID: ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    System.out.print("Enter Name: ");
                    String name = sc.nextLine();
                    System.out.print("Enter Course Name: ");
                    String cname = sc.nextLine();
                    System.out.print("Enter Duration: ");
                    String dur = sc.nextLine();
                    System.out.print("Enter Balance: ");
                    double bal = sc.nextDouble();

                    Course c = new Course(id, cname, dur);
                    Student s = new Student(id, name, c, bal);
                    dao.save(s);
                }

                case 2 -> dao.listAll();

                case 3 -> {
                    System.out.print("Enter Student ID to Update: ");
                    int uid = sc.nextInt();
                    sc.nextLine();
                    Student existing = dao.get(uid);
                    if (existing == null) {
                        System.out.println("❌ Student not found!");
                        break;
                    }
                    System.out.print("Enter new name: ");
                    String newName = sc.nextLine();
                    existing.setName(newName);
                    dao.update(existing);
                }

                case 4 -> {
                    System.out.print("Enter ID to Delete: ");
                    int did = sc.nextInt();
                    dao.delete(did);
                }

                case 5 -> {
                    System.out.print("Enter Student ID for Fee Payment: ");
                    int pid = sc.nextInt();
                    System.out.print("Enter Amount to Pay: ");
                    double amt = sc.nextDouble();
                    feeService.payFees(pid, amt);
                }

                case 6 -> {
                    System.out.print("Enter Student ID for Refund: ");
                    int rid = sc.nextInt();
                    System.out.print("Enter Refund Amount: ");
                    double ramt = sc.nextDouble();
                    feeService.refund(rid, ramt);
                }

                case 7 -> {
                    System.out.println("👋 Exiting System... Thank You!");
                    sc.close();
                    return;
                }

                default -> System.out.println("⚠️ Invalid choice!");
            }
        }
    }
}
