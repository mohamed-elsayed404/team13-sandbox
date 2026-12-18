package grading.core;
import java.time.LocalDate;

public class SampleDataFactory {
    private SampleDataFactory() { }

    public static void loadSampleData(GradingSystem system) {
        //  10 Students
        system.addStudent(new Student("9126000001", "Ahmed Hassan", "ahmed.hassan@eng.cu.edu.eg", "01012345601"));
        system.addStudent(new Student("9126000002", "Sara Mahmoud", "sara.mahmoud@eng.cu.edu.eg", "01123456702"));
        system.addStudent(new Student("9126000003", "Omar Khaled", "omar.khaled@eng.cu.edu.eg", "01234567803"));
        system.addStudent(new Student("9126000004", "Mariam Adel", "mariam.adel@eng.cu.edu.eg", "01098765404"));
        system.addStudent(new Student("9126000005", "Youssef Tarek", "youssef.tarek@eng.cu.edu.eg", "01187654305"));
        system.addStudent(new Student("9126000006", "Nourhan Ali", "nourhan.ali@eng.cu.edu.eg", "01276543206"));
        system.addStudent(new Student("9126000007", "Karim Mostafa", "karim.mostafa@eng.cu.edu.eg", "01055443307"));
        system.addStudent(new Student("9126000008", "Salma Ibrahim", "salma.ibrahim@eng.cu.edu.eg", "01166554408"));
        system.addStudent(new Student("9126000009", "Ziad Amr", "ziad.amr@eng.cu.edu.eg", "01288776609"));
        system.addStudent(new Student("9126000010", "Hana Sherif", "hana.sherif@eng.cu.edu.eg", "01033221110"));

        //  3 Instructors
        system.addInstructor(new Instructor("INS01", "Dr. Christeen Ramsis", "christeen.ramsis@eng.cu.edu.eg",
                "01022334455", AcademicTitle.PROFESSOR, "SBME"));
        system.addInstructor(new Instructor("INS02", "Dr. Tamer Nabil", "tamer.nabil@eng.cu.edu.eg",
                "01133445566", AcademicTitle.LECTURER, "SBME"));
        system.addInstructor(new Instructor("INS03", "Eng. Layla Fouad", "layla.fouad@eng.cu.edu.eg",
                "01244556677", AcademicTitle.TEACHING_ASSISTANT, "SBME"));

        // Demo login passwords (not used for new accounts).
        for (Student student : system.getAllStudents()) student.setPassword("student123");
        for (Instructor instructor : system.getAllInstructors()) instructor.setPassword("instructor123");

        //  3 Courses with Assessments totaling 100% weight each
        Course oop = new Course("SBEG107", "Object-Oriented Programming", LocalDate.now().plusDays(20));
        oop.addAssessment(new Assessment("Midterm Exam", AssessmentType.EXAM, 40.0, 40.0));
        oop.addAssessment(new Assessment("Lab Assignment", AssessmentType.ASSIGNMENT, 20.0, 20.0));
        oop.addAssessment(new Assessment("Java Project", AssessmentType.PROJECT, 40.0, 40.0));

        Course circuits = new Course("SBEG102", "Electric Circuits", LocalDate.now().plusDays(15));
        circuits.addAssessment(new Assessment("Midterm Exam", AssessmentType.EXAM, 50.0, 50.0));
        circuits.addAssessment(new Assessment("Tutorial Assignment", AssessmentType.ASSIGNMENT, 20.0, 20.0));
        circuits.addAssessment(new Assessment("Hardware Project", AssessmentType.PROJECT, 30.0, 30.0));

        Course physiology = new Course("SBEG105", "Human Physiology", LocalDate.now().minusDays(2)); // Expired deadline to test canWithdraw()
        physiology.addAssessment(new Assessment("Final Exam", AssessmentType.EXAM, 50.0, 50.0));
        physiology.addAssessment(new Assessment("Case Study Assignment", AssessmentType.ASSIGNMENT, 25.0, 25.0));
        physiology.addAssessment(new Assessment("Research Project", AssessmentType.PROJECT, 25.0, 25.0));

        system.addCourse(oop);
        system.addCourse(circuits);
        system.addCourse(physiology);

        // 4. Assign Instructors, Enroll All 10 Students in All 3 Courses, and Record Sample Marks
        try {
            system.assignInstructor("INS01", "SBEG107");
            system.assignInstructor("INS02", "SBEG102");
            system.assignInstructor("INS03", "SBEG105");

            // Enroll all 10 students in all 3 courses
            String[] allStudents = {
                "9126000001", "9126000002", "9126000003", "9126000004", "9126000005",
                "9126000006", "9126000007", "9126000008", "9126000009", "9126000010"
            };
            for (String id : allStudents) {
                system.enrollStudent(id, "SBEG107");
                system.enrollStudent(id, "SBEG102");
                system.enrollStudent(id, "SBEG105");
            }

            //  Student 1 (9126000001)
            system.recordMark("9126000001", "SBEG107", "Midterm Exam", 38.0);
            system.recordMark("9126000001", "SBEG107", "Lab Assignment", 19.0);
            system.recordMark("9126000001", "SBEG107", "Java Project", 37.0); // Total: 94 (A)

            system.recordMark("9126000001", "SBEG102", "Midterm Exam", 45.0);
            system.recordMark("9126000001", "SBEG102", "Tutorial Assignment", 19.0);
            system.recordMark("9126000001", "SBEG102", "Hardware Project", 28.0); // Total: 92 (A)

            system.recordMark("9126000001", "SBEG105", "Final Exam", 46.0);
            system.recordMark("9126000001", "SBEG105", "Case Study Assignment", 23.0);
            system.recordMark("9126000001", "SBEG105", "Research Project", 22.0); // Total: 91 (A)

            //  Student 2 (9126000002)
            system.recordMark("9126000002", "SBEG107", "Midterm Exam", 32.0);
            system.recordMark("9126000002", "SBEG107", "Lab Assignment", 16.0);
            system.recordMark("9126000002", "SBEG107", "Java Project", 33.0); // Total: 81 (B)

            system.recordMark("9126000002", "SBEG102", "Midterm Exam", 38.0);
            system.recordMark("9126000002", "SBEG102", "Tutorial Assignment", 16.0);
            system.recordMark("9126000002", "SBEG102", "Hardware Project", 24.0); // Total: 78 (B)

            system.recordMark("9126000002", "SBEG105", "Final Exam", 40.0);
            system.recordMark("9126000002", "SBEG105", "Case Study Assignment", 20.0);
            system.recordMark("9126000002", "SBEG105", "Research Project", 21.0); // Total: 81 (B)

            //  Student 3 (9126000003 - At Risk <= 50)
            system.recordMark("9126000003", "SBEG107", "Midterm Exam", 18.0);
            system.recordMark("9126000003", "SBEG107", "Lab Assignment", 9.0);
            system.recordMark("9126000003", "SBEG107", "Java Project", 18.0); // Total: 45 (F)

            system.recordMark("9126000003", "SBEG102", "Midterm Exam", 22.0);
            system.recordMark("9126000003", "SBEG102", "Tutorial Assignment", 8.0);
            system.recordMark("9126000003", "SBEG102", "Hardware Project", 14.0); // Total: 44 (F)

            system.recordMark("9126000003", "SBEG105", "Final Exam", 20.0);
            system.recordMark("9126000003", "SBEG105", "Case Study Assignment", 10.0);
            system.recordMark("9126000003", "SBEG105", "Research Project", 12.0); // Total: 42 (F)

            //  Student 4 (9126000004)
            system.recordMark("9126000004", "SBEG107", "Midterm Exam", 36.0);
            system.recordMark("9126000004", "SBEG107", "Lab Assignment", 18.0);
            system.recordMark("9126000004", "SBEG107", "Java Project", 36.0); // Total: 90 (A)

            system.recordMark("9126000004", "SBEG102", "Midterm Exam", 43.0);
            system.recordMark("9126000004", "SBEG102", "Tutorial Assignment", 17.0);
            system.recordMark("9126000004", "SBEG102", "Hardware Project", 26.0); // Total: 86 (B)

            system.recordMark("9126000004", "SBEG105", "Final Exam", 44.0);
            system.recordMark("9126000004", "SBEG105", "Case Study Assignment", 22.0);
            system.recordMark("9126000004", "SBEG105", "Research Project", 23.0); // Total: 89 (A)

            //  Student 5 (9126000005)
            system.recordMark("9126000005", "SBEG107", "Midterm Exam", 28.0);
            system.recordMark("9126000005", "SBEG107", "Lab Assignment", 14.0);
            system.recordMark("9126000005", "SBEG107", "Java Project", 29.0); // Total: 71 (C)

            system.recordMark("9126000005", "SBEG102", "Midterm Exam", 34.0);
            system.recordMark("9126000005", "SBEG102", "Tutorial Assignment", 14.0);
            system.recordMark("9126000005", "SBEG102", "Hardware Project", 21.0); // Total: 69 (C)

            system.recordMark("9126000005", "SBEG105", "Final Exam", 35.0);
            system.recordMark("9126000005", "SBEG105", "Case Study Assignment", 17.0);
            system.recordMark("9126000005", "SBEG105", "Research Project", 18.0); // Total: 70 (C)

            //  Student 6 (9126000006)
            system.recordMark("9126000006", "SBEG107", "Midterm Exam", 34.0);
            system.recordMark("9126000006", "SBEG107", "Lab Assignment", 17.0);
            system.recordMark("9126000006", "SBEG107", "Java Project", 34.0); // Total: 85 (B)

            system.recordMark("9126000006", "SBEG102", "Midterm Exam", 44.0);
            system.recordMark("9126000006", "SBEG102", "Tutorial Assignment", 18.0);
            system.recordMark("9126000006", "SBEG102", "Hardware Project", 26.0); // Total: 88 (B)

            system.recordMark("9126000006", "SBEG105", "Final Exam", 42.0);
            system.recordMark("9126000006", "SBEG105", "Case Study Assignment", 21.0);
            system.recordMark("9126000006", "SBEG105", "Research Project", 20.0); // Total: 83 (B)

            //  Student 7 (9126000007)
            system.recordMark("9126000007", "SBEG107", "Midterm Exam", 22.0);
            system.recordMark("9126000007", "SBEG107", "Lab Assignment", 12.0);
            system.recordMark("9126000007", "SBEG107", "Java Project", 24.0); // Total: 58 (D)

            system.recordMark("9126000007", "SBEG102", "Midterm Exam", 28.0);
            system.recordMark("9126000007", "SBEG102", "Tutorial Assignment", 11.0);
            system.recordMark("9126000007", "SBEG102", "Hardware Project", 17.0); // Total: 56 (D)

            system.recordMark("9126000007", "SBEG105", "Final Exam", 30.0);
            system.recordMark("9126000007", "SBEG105", "Case Study Assignment", 14.0);
            system.recordMark("9126000007", "SBEG105", "Research Project", 15.0); // Total: 59 (D)

            //  Student 8 (9126000008)
            system.recordMark("9126000008", "SBEG107", "Midterm Exam", 30.0);
            system.recordMark("9126000008", "SBEG107", "Lab Assignment", 15.0);
            system.recordMark("9126000008", "SBEG107", "Java Project", 31.0); // Total: 76 (B)

            system.recordMark("9126000008", "SBEG102", "Midterm Exam", 37.0);
            system.recordMark("9126000008", "SBEG102", "Tutorial Assignment", 15.0);
            system.recordMark("9126000008", "SBEG102", "Hardware Project", 23.0); // Total: 75 (C)

            system.recordMark("9126000008", "SBEG105", "Final Exam", 40.0);
            system.recordMark("9126000008", "SBEG105", "Case Study Assignment", 20.0);
            system.recordMark("9126000008", "SBEG105", "Research Project", 21.0); // Total: 81 (B)

            // Student 9 (9126000009 - At Risk <= 50)
            system.recordMark("9126000009", "SBEG107", "Midterm Exam", 16.0);
            system.recordMark("9126000009", "SBEG107", "Lab Assignment", 8.0);
            system.recordMark("9126000009", "SBEG107", "Java Project", 16.0); // Total: 40 (F)

            system.recordMark("9126000009", "SBEG102", "Midterm Exam", 20.0);
            system.recordMark("9126000009", "SBEG102", "Tutorial Assignment", 9.0);
            system.recordMark("9126000009", "SBEG102", "Hardware Project", 13.0); // Total: 42 (F)

            system.recordMark("9126000009", "SBEG105", "Final Exam", 23.0);
            system.recordMark("9126000009", "SBEG105", "Case Study Assignment", 11.0);
            system.recordMark("9126000009", "SBEG105", "Research Project", 11.0); // Total: 45 (F)

            //  Student 10 (9126000010)
            system.recordMark("9126000010", "SBEG107", "Midterm Exam", 35.0);
            system.recordMark("9126000010", "SBEG107", "Lab Assignment", 18.0);
            system.recordMark("9126000010", "SBEG107", "Java Project", 35.0); // Total: 88 (B)

            system.recordMark("9126000010", "SBEG102", "Midterm Exam", 46.0);
            system.recordMark("9126000010", "SBEG102", "Tutorial Assignment", 18.0);
            system.recordMark("9126000010", "SBEG102", "Hardware Project", 27.0); // Total: 91 (A)

            system.recordMark("9126000010", "SBEG105", "Final Exam", 45.0);
            system.recordMark("9126000010", "SBEG105", "Case Study Assignment", 22.0);
            system.recordMark("9126000010", "SBEG105", "Research Project", 23.0); // Total: 90 (A)

        } catch (Exception e) {
            System.out.println("Error loading sample data: " + e.getMessage());
        }
    }
}
