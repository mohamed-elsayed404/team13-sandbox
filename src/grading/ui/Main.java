package grading.ui;
import grading.core.*;
import grading.exceptions.EnrollmentException;

import java.util.*;
import java.nio.file.*;

public class Main {
    private static boolean safeToSave = true;
    private static final GradingSystem system = new GradingSystem();
    private static final Administrator ADMIN = new Administrator("A001", "Admin",
            "admin@sbme.edu.eg", "01000000000");

    static { ADMIN.setPassword("admin123"); }

    // Main and main menu
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        safeToSave = true;
        Path dataDir = Paths.get("data");
        boolean hasSavedFiles = Files.exists(dataDir.resolve(".save-in-progress"))
                || Files.exists(dataDir.resolve("students.csv"))
                || Files.exists(dataDir.resolve("instructors.csv"))
                || Files.exists(dataDir.resolve("courses.csv"))
                || Files.exists(dataDir.resolve("enrollments.csv"));
        try {
            if (hasSavedFiles) {
                system.loadFromFile("data");
                System.out.println("Data loaded.");
            } else {
                system.loadSampleData();
                System.out.println("Sample data loaded.");
            }
        } catch (Exception e) {
            safeToSave = false;
            System.out.println("Could not load saved data. Files were not overwritten: " + e.getMessage());
        }
        try {
            showMainMenu(sc);
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Goodbye!");
        }
        if (safeToSave) {
            try {
                system.saveToFile("data");
                System.out.println("Data saved.");
            } catch (Exception e) {
                System.out.println("Could not save the data: " + e.getMessage());
            }
        }
    }

    private static void showMainMenu(Scanner sc) {
        while (true) {
            System.out.println("\n1. Student   2. Instructor   3. Administrator   0. Exit");
            int role = readInt(sc, "Login as: ");
            if (role < 0 || role > 3) {
                System.out.println("Invalid choice!.");
                continue;
            }
            if (role == 0) return;
            try {
                String id = login(sc, role);
                if (role == 1) {
                    Student student = system.getStudent(id);
                    System.out.println("Welcome, " + student.getName() + " | ID: " + student.getId());
                    studentMenu(sc, student);
                } else if (role == 2) {
                    Instructor instructor = system.getInstructor(id);
                    System.out.println("Welcome, " + instructor.getName() + " | ID: " + instructor.getId()
                            + " | Academic title: " + instructor.getTitle());
                    instructorMenu(sc, instructor);
                } else {
                    System.out.println("Welcome, " + ADMIN.getName() + " | ID: " + ADMIN.getId());
                    adminMenu(sc, ADMIN);
                }
            } catch (NoSuchElementException e) {
                throw e;
            } catch (Exception e) {
                System.out.println("Error: " + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
            }
        }
    }

    // Login and input helpers
    private static int readInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static double readDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(sc.nextLine().trim());
                if (!Double.isFinite(value)) throw new NumberFormatException();
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Please enter a finite number.");
            }
        }
    }

    private static String readLine(Scanner sc, String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static <T extends Enum<T>> T parseEnum(Class<T> type, String value) {
        try {
            return Enum.valueOf(type, value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid choice. Use one of " + Arrays.toString(type.getEnumConstants()) + ".");
        }
    }

    private static String login(Scanner sc, int role) throws Exception {
        String id = readLine(sc, "Enter your ID: ");
        String password = readLine(sc, "Enter your password: ");
        Person person;
        if (role == 1) person = system.getStudent(id);
        else if (role == 2) person = system.getInstructor(id);
        else if (role == 3 && ADMIN.getId().equalsIgnoreCase(id)) person = ADMIN;
        else throw new Exception("Invalid role or ID.");
        Role expected = role == 1 ? Role.STUDENT : role == 2 ? Role.INSTRUCTOR : Role.ADMIN;
        if (person.getRole() != expected) throw new Exception("Invalid role or ID.");
        if (!person.checkPassword(password)) throw new Exception("Invalid password.");
        return person.getId();
    }

    // Student Menu (operations routed through Student)
    private static void studentMenu(Scanner sc, Student student) {
        while (true) {
            System.out.println("\n1.My ID  2.Total/average/GPA  3.Course grade  4.Transcript  5.Register  6.Withdraw  7.My courses  8.Assessment grades  0.Logout");
            int choice = readInt(sc, "Choose: ");
            if (choice == 0) return;
            try {
                switch (choice) {
                    case 1: System.out.println("Your ID: " + student.getId()); break;
                    case 2: System.out.printf(Locale.US, "Total: %.2f   Average: %.2f%n",
                            student.getTotalGrades(system), student.getAverageGrade(system));
                            double gpa = student.getGPA(system);
                            System.out.println("GPA: " + (Double.isNaN(gpa) ? "Not graded yet"
                                    : String.format(Locale.US, "%.2f / 4.00", gpa))); break;
                    case 3:
                        try {
                            System.out.printf(Locale.US, "Grade: %.2f%n",
                                    student.getCourseGrade(system, readLine(sc, "Course code: ")));
                        } catch (EnrollmentException e) {
                            if ("Not graded yet.".equals(e.getMessage())) System.out.println("Grade: Not graded yet");
                            else throw e;
                        }
                        break;
                    case 4: System.out.println(student.getTranscript(system)); break;
                    case 5: showCourses(system.getAllCourses());
                            student.registerCourse(system, readLine(sc, "Course code: "));
                            System.out.println("Registered."); break;
                    case 6: student.withdrawFromCourse(system, readLine(sc, "Course code: "));
                            System.out.println("Withdrawn."); break;
                    case 7: showCourses(student.getCourses(system)); break;
                    case 8:
                        for (Enrollment e : student.getEnrollments(system)) {
                            Course c = system.getCourse(e.getCourseCode());
                            System.out.println(c.getCode() + " - " + c.getTitle());
                            if (!c.hasAssessments()) System.out.println("  No assessments.");
                            for (Assessment a : c.getAssessments()) {
                                Double mark = e.getMark(a.getName());
                                System.out.println("  " + a.getName() + ": "
                                        + (mark == null ? "Not graded" : mark + "/" + a.getMaxScore()));
                            }
                        }
                        break;
                    default: System.out.println("Invalid choice.");
                }
            } catch (NoSuchElementException e) {
                throw e;
            } catch (Exception e) {
                System.out.println("Error: " + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
            }
        }
    }

    // Admin Menu (operations routed through Administrator)
    private static void adminMenu(Scanner sc, Administrator admin) {
        while (true) {
            System.out.println("\n1.Courses info  2.Add course  3.Delete course  4.Assign instructor  5.Students at risk  6.Add student  7.Add instructor  8.List people  9.Add assessment  10.Register student  11.Save  12.Load  13.Edit student  14.Edit instructor  15.Edit course  16.Sort students by name  17.Sort students by average  0.Logout");
            int choice = readInt(sc, "Choose: ");
            if (choice == 0) return;
            try {
                switch (choice) {
                    case 1: System.out.println(admin.getAllCoursesInfo(system)); break;
                    case 2:
                        Course newCourse = new Course(readLine(sc, "Course code: "), readLine(sc, "Title: "));
                        admin.addCourse(system, newCourse);
                        System.out.println("Course added.");
                        if (!admin.getAllInstructors(system).isEmpty()
                                && readLine(sc, "Assign an instructor now? (y/n): ").equalsIgnoreCase("y")) {
                            showInstructors(admin.getAllInstructors(system));
                            admin.assignInstructor(system, readLine(sc, "Instructor ID: "), newCourse.getCode());
                        }
                        break;
                    case 3: admin.deleteCourse(system, readLine(sc, "Course code: "));
                            System.out.println("Course deleted."); break;
                    case 4: admin.assignInstructor(system, readLine(sc, "Instructor ID: "), readLine(sc, "Course code: "));
                            System.out.println("Instructor assigned."); break;
                    case 5: showStudents(admin.getStudentsAtRisk(system)); break;
                    case 6:
                        Student newStudent = new Student(readLine(sc, "Student ID: "), readLine(sc, "Name: "),
                                readLine(sc, "Email: "), readLine(sc, "Phone: "));
                        newStudent.setPassword(readLine(sc, "Password: "));
                        admin.addStudent(system, newStudent);
                        System.out.println("Student added."); break;
                    case 7:
                        String instructorId = readLine(sc, "Instructor ID: ");
                        String instructorName = readLine(sc, "Name: ");
                        String instructorEmail = readLine(sc, "Email: ");
                        String instructorPhone = readLine(sc, "Phone: ");
                        String titleText = readLine(sc, "Academic title " + Arrays.toString(AcademicTitle.values()) + ": ");
                        AcademicTitle academicTitle = parseEnum(AcademicTitle.class, titleText);
                        String department = readLine(sc, "Department: ");
                        Instructor newInstructor = new Instructor(instructorId, instructorName, instructorEmail,
                                instructorPhone, academicTitle, department);
                        newInstructor.setPassword(readLine(sc, "Password: "));
                        admin.addInstructor(system, newInstructor);
                        System.out.println("Instructor added."); break;
                    case 8:
                        showPeople(admin); break;
                    case 9:
                        String courseCode = readLine(sc, "Course code: ");
                        system.getCourse(courseCode);
                        System.out.println("Assessment types: " + Arrays.toString(AssessmentType.values()));
                        AssessmentType type = parseEnum(AssessmentType.class, readLine(sc, "Type: "));
                        String assessmentName = readLine(sc, "Assessment name: ");
                        double max = readDouble(sc, "Maximum mark: ");
                        double weight = readDouble(sc, "Weight (%): ");
                        admin.addAssessment(system, courseCode, new Assessment(assessmentName, type, max, weight));
                        System.out.println("Assessment added."); break;
                    case 10:
                        admin.registerStudentInCourse(system, readLine(sc, "Student ID: "), readLine(sc, "Course code: "));
                        System.out.println("Student registered."); break;
                    case 11:
                        if (!safeToSave) throw new IllegalStateException("Save blocked because saved data could not be loaded. Load valid data first.");
                        admin.saveData(system, "data"); System.out.println("Saved in folder 'data'."); break;
                    case 12:
                        admin.loadData(system, "data"); safeToSave = true;
                        System.out.println("Loaded from folder 'data'."); break;
                    case 13:
                        String studentEditId = readLine(sc, "Student ID: ");
                        admin.editStudent(system, studentEditId, readLine(sc, "New name: "),
                                readLine(sc, "New email: "), readLine(sc, "New phone: "));
                        System.out.println("Student updated."); break;
                    case 14:
                        String instructorEditId = readLine(sc, "Instructor ID: ");
                        System.out.println("Academic titles: " + Arrays.toString(AcademicTitle.values()));
                        AcademicTitle newTitle = parseEnum(AcademicTitle.class,
                                readLine(sc, "New academic title: "));
                        admin.editInstructor(system, instructorEditId, readLine(sc, "New name: "),
                                readLine(sc, "New email: "), readLine(sc, "New phone: "), newTitle,
                                readLine(sc, "New department: "));
                        System.out.println("Instructor updated."); break;
                    case 15:
                        admin.editCourse(system, readLine(sc, "Course code: "), readLine(sc, "New course title: "));
                        System.out.println("Course updated."); break;
                    case 16: showStudents(admin.getStudentsSortedByName(system)); break;
                    case 17: showStudents(admin.getStudentsSortedByAverage(system)); break;
                    default: System.out.println("Invalid choice.");
                }
            } catch (NoSuchElementException e) {
                throw e;
            } catch (Exception e) {
                System.out.println("Error: " + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
            }
        }
    }

    // Instructor Menu (operations routed through Instructor)
    private static void instructorMenu(Scanner sc, Instructor instructor) {
        while (true) {
            System.out.println("\n1.My courses  2.Students in course  3.Set course grade  4.Set assessment mark  5.Statistics  6.Top students  0.Logout");
            int choice = readInt(sc, "Choose: ");
            if (choice == 0) return;
            try {
                if (choice == 1) {
                    List<Course> assigned = instructor.getAssignedCourses(system);
                    showCourses(assigned);
                    if (assigned.isEmpty()) System.out.println("You are not assigned to any courses.");
                    continue;
                }
                if (choice < 1 || choice > 6) {
                    System.out.println("Invalid choice.");
                    continue;
                }
                String code = readLine(sc, "Course code: ");
                if (!instructor.teachesCourse(system, code)) throw new Exception("You do not teach " + code + ".");
                switch (choice) {
                    case 2: showStudentDetails(instructor.getStudentsInCourse(system, code), code); break;
                    case 3: instructor.setCourseGrade(system, readLine(sc, "Student ID: "), code, readDouble(sc, "Grade (0-100): "));
                            System.out.println("Saved."); break;
                    case 4:
                        Course selectedCourse = system.getCourse(code);
                        if (!selectedCourse.hasAssessments()) {
                            System.out.println("This course has no assessments. Ask the administrator to add them.");
                            break;
                        }
                        List<Assessment> assessments = selectedCourse.getAssessments();
                        for (int i = 0; i < assessments.size(); i++)
                            System.out.println((i + 1) + ". " + assessments.get(i).getName()
                                    + " (" + assessments.get(i).getType() + ", max "
                                    + assessments.get(i).getMaxScore() + ")");
                        int assessmentChoice = readInt(sc, "Choose assessment: ");
                        if (assessmentChoice < 1 || assessmentChoice > assessments.size())
                            throw new Exception("Invalid assessment choice.");
                        Assessment selected = assessments.get(assessmentChoice - 1);
                        instructor.recordAssessmentMark(system, readLine(sc, "Student ID: "), code,
                                selected.getName(), readDouble(sc, "Mark: "));
                        System.out.println("Saved."); break;
                    case 5: CourseStatistics stats = instructor.getCourseStatistics(system, code);
                            System.out.println(stats);
                            System.out.println(stats.getHistogram()); break;
                    case 6: showStudents(instructor.getTopStudents(system, code, readInt(sc, "How many? "))); break;
                }
            } catch (NoSuchElementException e) {
                throw e;
            } catch (Exception e) {
                System.out.println("Error: " + (e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage()));
            }
        }
    }

    // Print Code with its Title (For Courses and Students)
    private static void showCourses(List<Course> list) {
        for (Course c : list) System.out.println("  " + c.getCode() + " - " + c.getTitle());
    }

    private static void showStudents(List<Student> list) {
        for (Student s : list) System.out.println("  " + s.getId() + " - " + s.getName());
    }

    private static void showStudentDetails(List<Student> list, String courseCode) {
        for (Student student : list) {
            System.out.println(student.getId() + " | " + student.getName() + " | "
                    + student.getEmail() + " | " + student.getPhone());
            try {
                Enrollment enrollment = null;
                for (Enrollment item : student.getEnrollments(system))
                    if (item.belongsToCourse(courseCode)) enrollment = item;
                if (enrollment == null || !enrollment.isGraded(system.getCourse(courseCode)))
                    System.out.println("  Grade: Not graded yet");
                else System.out.printf(Locale.US, "  Grade in %s: %.2f%n",
                        courseCode, student.getCourseGrade(system, courseCode));
            } catch (Exception e) {
                System.out.println("  Grade: " + e.getMessage());
            }
        }
    }

    private static void showInstructors(List<Instructor> list) {
        for (Instructor i : list)
            System.out.println("  " + i.getId() + " - " + i.getName() + " (" + i.getTitle() + ")");
    }

    private static void showPeople(Administrator admin) {
        System.out.println("STUDENTS");
        for (Student s : admin.getAllStudents(system)) {
            System.out.println(s.getId() + " | " + s.getName() + " | " + s.getEmail()
                    + " | " + s.getPhone() + " | Courses: " + s.getRegisteredCourses());
            try { System.out.println(s.getTranscript(system)); }
            catch (Exception e) { System.out.println("Grades unavailable: " + e.getMessage()); }
        }
        System.out.println("INSTRUCTORS");
        for (Instructor i : admin.getAllInstructors(system)) {
            System.out.println(i.getId() + " | " + i.getName() + " | " + i.getEmail()
                    + " | " + i.getPhone() + " | " + i.getTitle() + " | " + i.getDepartment());
            try { showCourses(i.getAssignedCourses(system)); }
            catch (Exception e) { System.out.println("Courses unavailable: " + e.getMessage()); }
        }
    }
}
