package grading.core;
import grading.exceptions.StudentNotFoundException;
import grading.exceptions.CourseNotFoundException;
import grading.exceptions.InstructorNotFoundException;
import grading.exceptions.InvalidMarkException;
import grading.exceptions.EnrollmentException;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

// Central repository & coordinator connecting the domain classes.
public class GradingSystem {
    private Map<String, Student> students = new LinkedHashMap<>();
    private Map<String, Instructor> instructors = new LinkedHashMap<>();
    private Map<String, Course> courses = new LinkedHashMap<>();
    private ArrayList<Enrollment> enrollments = new ArrayList<>();

    // Getters
    public Student getStudent(String id) throws StudentNotFoundException {
        id = Person.normalizeId(id);
        if (!students.containsKey(id)) throw new StudentNotFoundException("Student " + id + " not found.");
        return students.get(id);
    }

    public Instructor getInstructor(String id) throws InstructorNotFoundException {
        id = Person.normalizeId(id);
        if (!instructors.containsKey(id)) throw new InstructorNotFoundException("Instructor " + id + " not found.");
        return instructors.get(id);
    }

    public Course getCourse(String code) throws CourseNotFoundException {
        code = Person.normalizeId(code);
        if (!courses.containsKey(code)) throw new CourseNotFoundException("Course " + code + " not found.");
        return courses.get(code);
    }

    public ArrayList<Student> getAllStudents() { return new ArrayList<>(students.values()); }
    public ArrayList<Instructor> getAllInstructors() { return new ArrayList<>(instructors.values()); }
    public ArrayList<Course> getAllCourses() { return new ArrayList<>(courses.values()); }

    public ArrayList<Enrollment> getStudentEnrollments(String studentId) throws StudentNotFoundException {
        getStudent(studentId);
        ArrayList<Enrollment> result = new ArrayList<>();
        for (Enrollment e : enrollments)
            if (e.belongsToStudent(studentId)) result.add(e);
        return result;
    }

    // Add, Edit, Delete
    void addStudent(Student s) {
        if (s == null) throw new IllegalArgumentException("Student is required.");
        if (students.containsKey(s.getId())) throw new IllegalArgumentException("Student " + s.getId() + " already exists.");
        students.put(s.getId(), s);
    }

    void editStudent(String id, String name, String email, String phone) throws StudentNotFoundException {
        Student s = getStudent(id);
        name = Person.required(name, "Name");
        email = Person.validEmail(email);
        phone = Person.validPhone(phone);
        s.setName(name);
        s.setEmail(email);
        s.setPhone(phone);
    }

    void addInstructor(Instructor i) {
        if (i == null) throw new IllegalArgumentException("Instructor is required.");
        if (instructors.containsKey(i.getId())) throw new IllegalArgumentException("Instructor " + i.getId() + " already exists.");
        instructors.put(i.getId(), i);
    }

    void editInstructor(String id, String name, String email, String phone, AcademicTitle title, String department)
            throws InstructorNotFoundException {
        Instructor i = getInstructor(id);
        name = Person.required(name, "Name");
        email = Person.validEmail(email);
        phone = Person.validPhone(phone);
        department = Person.required(department, "Department");
        if (title == null) throw new IllegalArgumentException("Academic title is required.");
        i.setName(name);
        i.setEmail(email);
        i.setPhone(phone);
        i.setTitle(title);
        i.setDepartment(department);
    }

    void addCourse(Course c) {
        if (c == null) throw new IllegalArgumentException("Course is required.");
        if (courses.containsKey(c.getCode())) throw new IllegalArgumentException("Course " + c.getCode() + " already exists.");
        courses.put(c.getCode(), c);
    }

    void editCourse(String code, String title) throws CourseNotFoundException {
        getCourse(code).setTitle(title);
    }

    void deleteCourse(String code) throws CourseNotFoundException {
        Course c = getCourse(code);
        code = c.getCode();
        for (int i = enrollments.size() - 1; i >= 0; i--) {
            Enrollment e = enrollments.get(i);
            if (e.belongsToCourse(code)) {
                enrollments.remove(i);
            }
        }
        for (Student student : students.values()) student.forgetDeletedCourse(code);
        if (c.hasInstructor()) c.getInstructor().removeCourse(code);
        c.setInstructor(null);
        courses.remove(code);
    }

    // ---------- registration ----------
    void assignInstructor(String instructorId, String courseCode)
            throws InstructorNotFoundException, CourseNotFoundException {
        Instructor inst = getInstructor(instructorId);
        Course c = getCourse(courseCode);
        courseCode = c.getCode();
        if (c.hasInstructor()) c.getInstructor().removeCourse(courseCode); // take it from the old one
        c.setInstructor(inst);
        inst.addCourse(courseCode);
    }

    void enrollStudent(String studentId, String courseCode)
            throws StudentNotFoundException, CourseNotFoundException, EnrollmentException {
        Student s = getStudent(studentId);
        studentId = s.getId();
        courseCode = getCourse(courseCode).getCode();
        if (s.hasWithdrawn(courseCode))
            throw new EnrollmentException("This course was withdrawn. Ask the administrator to register you again.");
        if (!s.canRegisterMoreCourses())
            throw new EnrollmentException("A student cannot register for more than " + Student.MAX_REGISTERED_COURSES + " courses.");
        if (findEnrollment(studentId, courseCode) != null)
            throw new EnrollmentException("Student " + studentId + " is already registered in " + courseCode + ".");
        enrollments.add(new Enrollment(studentId, courseCode));
        s.addCourse(courseCode);
    }

    void enrollStudentByAdmin(String studentId, String courseCode)
            throws StudentNotFoundException, CourseNotFoundException, EnrollmentException {
        Student s = getStudent(studentId);
        studentId = s.getId();
        courseCode = getCourse(courseCode).getCode();
        if (findEnrollment(studentId, courseCode) != null)
            throw new EnrollmentException("Student is already registered in this course.");
        if (!s.canRegisterMoreCourses())
            throw new EnrollmentException("A student cannot register for more than " + Student.MAX_REGISTERED_COURSES + " courses.");
        enrollments.add(new Enrollment(studentId, courseCode));
        s.addCourse(courseCode);
    }

    void withdrawStudent(String studentId, String courseCode)
            throws StudentNotFoundException, CourseNotFoundException, EnrollmentException {
        Student s = getStudent(studentId);
        Course c = getCourse(courseCode);
        courseCode = c.getCode();
        Enrollment e = requireEnrollment(studentId, courseCode);
        if (s.getRegisteredCourses().size() < Student.MIN_COURSES_FOR_WITHDRAWAL)
            throw new EnrollmentException("Withdrawal is allowed only when you are registered in at least " + Student.MIN_COURSES_FOR_WITHDRAWAL + " courses.");
        if (s.getWithdrawalCount() >= Student.MAX_WITHDRAWALS)
            throw new EnrollmentException("You can withdraw from only one course.");
        if (!c.canWithdraw())
            throw new EnrollmentException("The deadline to withdraw from " + courseCode + " (" + c.getWithdrawDeadline() + ") has passed.");
        enrollments.remove(e);
        s.withdrawCourse(courseCode);
    }

    void addAssessment(String courseCode, Assessment assessment) throws CourseNotFoundException {
        getCourse(courseCode).addAssessment(assessment);
    }

    // ---------- grades ----------
    void recordMark(String studentId, String courseCode, double mark) throws StudentNotFoundException,
            CourseNotFoundException, InvalidMarkException, EnrollmentException {
        getStudent(studentId);
        getCourse(courseCode);
        requireEnrollment(studentId, courseCode).setOverallGrade(mark);
    }

    void recordMark(String studentId, String courseCode, String assessmentName, double mark)
            throws StudentNotFoundException, CourseNotFoundException, InvalidMarkException, EnrollmentException {
        getStudent(studentId);
        Course course = getCourse(courseCode);
        requireEnrollment(studentId, courseCode).setMark(course, assessmentName, mark);
    }

    public double getCourseGrade(String studentId, String courseCode)
            throws StudentNotFoundException, CourseNotFoundException, EnrollmentException {
        getStudent(studentId);
        Course c = getCourse(courseCode);
        Enrollment enrollment = requireEnrollment(studentId, courseCode);
        if (!enrollment.isGraded(c)) throw new EnrollmentException("Not graded yet.");
        return enrollment.getFinalScore(c);
    }

    public double getTotalGrades(String studentId) throws StudentNotFoundException {
        getStudent(studentId);
        return StudentQueryManager.getTotalGrades(studentId, courses, enrollments);
    }

    public double getAverageGrade(String studentId) throws StudentNotFoundException {
        getStudent(studentId);
        return StudentQueryManager.getAverageGrade(studentId, courses, enrollments);
    }

    public double getGPA(String studentId) throws StudentNotFoundException {
        getStudent(studentId);
        return StudentQueryManager.calculateGPA(studentId, courses, enrollments);
    }

    public ArrayList<Course> getStudentCourses(String studentId) throws StudentNotFoundException {
        getStudent(studentId);
        ArrayList<Course> list = new ArrayList<>();
        for (Enrollment e : enrollments)
            if (e.belongsToStudent(studentId)) list.add(courses.get(e.getCourseCode()));
        return list;
    }

    public String getStudentTranscript(String studentId) throws StudentNotFoundException {
        String text = "Transcript of " + getStudent(studentId).getName() + " (ID: " + getStudent(studentId).getId() + ")\n";
        for (Enrollment e : enrollments) {
            if (!e.belongsToStudent(studentId)) continue;
            Course c = courses.get(e.getCourseCode());
            text += c.getCode() + "  " + c.getTitle() + ": ";
            text += e.isGraded(c) ? format2(e.getFinalScore(c)) + " (" + e.getLetterGrade(c) + ")" : "not graded yet";
            text += "\n";
        }
        double gpa = getGPA(studentId);
        return text + "Total: " + format2(getTotalGrades(studentId)) + "   Average: " + format2(getAverageGrade(studentId)) + "\n"
                + "GPA: " + (Double.isNaN(gpa) ? "Not graded yet" : format2(gpa) + " / 4.00") + "\n";
    }

    // ---------- statistics and queries ----------
    public CourseStatistics getCourseStatistics(String courseCode) throws CourseNotFoundException {
        return getCourse(courseCode).calculateStatistics(enrollments);
    }

    public ArrayList<Student> getTopStudents(String courseCode, int n) throws CourseNotFoundException {
        getCourse(courseCode);
        return StudentQueryManager.getTopStudents(courseCode, n, courses, enrollments, students);
    }

    public ArrayList<Student> getStudentsAtRisk() {
        return StudentQueryManager.getStudentsAtRisk(courses, enrollments, students);
    }

    public ArrayList<Student> getStudentsInCourse(String courseCode) throws CourseNotFoundException {
        getCourse(courseCode);
        return StudentQueryManager.getStudentsInCourse(courseCode, enrollments, students);
    }

    public ArrayList<Course> getCoursesOfInstructor(String instructorId) throws InstructorNotFoundException {
        getInstructor(instructorId);
        return StudentQueryManager.getCoursesOfInstructor(instructorId, courses);
    }

    public boolean isInstructorOf(String instructorId, String courseCode) {
        return StudentQueryManager.isInstructorOf(instructorId, courseCode, courses);
    }

    public String getAllCoursesInfo() {
        return StudentQueryManager.getAllCoursesInfo(courses, enrollments);
    }

    public ArrayList<Student> getStudentsSortedByName() {
        return StudentQueryManager.sortByName(students);
    }

    public ArrayList<Student> getStudentsSortedByAverage() {
        return StudentQueryManager.sortByAverage(students, courses, enrollments);
    }

    // Sample data
    public void loadSampleData() {
        students.clear();
        instructors.clear();
        courses.clear();
        enrollments.clear();
        SampleDataFactory.loadSampleData(this);
    }

    // Save / load
    public void saveToFile(String path) throws IOException {
        Path dir = Paths.get(path);
        Files.createDirectories(dir);
        List<String> st = new ArrayList<>(), in = new ArrayList<>(), co = new ArrayList<>(), en = new ArrayList<>();

        st.add(row("student_id", "name", "email", "phone", "password_hash"));
        in.add(row("instructor_id", "name", "email", "phone", "academic_title", "department", "password_hash"));
        co.add(row("record_type", "course_code", "title", "withdraw_deadline", "instructor_id",
                "assessment_name", "assessment_type", "max_score", "weight"));
        en.add(row("record_type", "student_id", "course_code", "overall_grade", "enroll_date",
                "assessment_name", "mark", "withdrawal_count"));
        for (Student s : students.values()) st.add(row(s.getId(), s.getName(), s.getEmail(), s.getPhone(), s.getPasswordHash()));
        for (Instructor i : instructors.values())
            in.add(row(i.getId(), i.getName(), i.getEmail(), i.getPhone(), "" + i.getTitle(), i.getDepartment(), i.getPasswordHash()));
        for (Course c : courses.values()) {
            co.add(row("COURSE", c.getCode(), c.getTitle(), c.getWithdrawDeadline() == null ? "" : "" + c.getWithdrawDeadline(),
                    !c.hasInstructor() ? "" : c.getInstructor().getId(), "", "", "", ""));
            for (Assessment a : c.getAssessments())
                co.add(row("ASSESSMENT", c.getCode(), "", "", "", a.getName(), "" + a.getType(), "" + a.getMaxScore(), "" + a.getWeight()));
        }
        for (Student student : students.values()) {
            for (String code : student.getWithdrawnCourses())
                en.add(row("WITHDRAWN", student.getId(), code, "", "", "", "", ""));
            en.add(row("WITHDRAWAL_COUNT", student.getId(), "", "", "", "", "", "" + student.getWithdrawalCount()));
        }
        for (Enrollment e : enrollments) {
            Double overall = e.getOverallGrade();
            en.add(row("ENROLLMENT", e.getStudentId(), e.getCourseCode(), overall == null ? "" : "" + overall, "" + e.getEnrollDate(), "", "", ""));
            for (Assessment a : courses.get(e.getCourseCode()).getAssessments())
                if (e.getMark(a.getName()) != null)
                    en.add(row("MARK", e.getStudentId(), e.getCourseCode(), "", "", a.getName(), "" + e.getMark(a.getName()), ""));
        }
        // Stage every CSV before replacing any existing data.
        Path marker = dir.resolve(".save-in-progress");
        if (Files.exists(marker)) throw new IOException("An interrupted save must be recovered first.");
        Path staged = Files.createTempDirectory(dir, "save-");
        String[] names = {"students.csv", "instructors.csv", "courses.csv", "enrollments.csv"};
        boolean replacing = false;
        try {
            Files.write(staged.resolve(names[0]), st);
            Files.write(staged.resolve(names[1]), in);
            Files.write(staged.resolve(names[2]), co);
            Files.write(staged.resolve(names[3]), en);
            for (String name : names) {
                if (Files.exists(dir.resolve(name)))
                    Files.copy(dir.resolve(name), staged.resolve(name + ".bak"));
            }
            Files.write(marker, Collections.singletonList(staged.getFileName().toString()), StandardOpenOption.CREATE_NEW);
            replacing = true;
            for (String name : names) {
                try {
                    Files.move(staged.resolve(name), dir.resolve(name), StandardCopyOption.REPLACE_EXISTING,
                            StandardCopyOption.ATOMIC_MOVE);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(staged.resolve(name), dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
                }
            }
            Files.delete(marker);
        } catch (IOException e) {
            if (replacing) {
                // Leave the marker and backups if rollback itself fails.
                for (String name : names) {
                    Path backup = staged.resolve(name + ".bak");
                    if (Files.exists(backup)) Files.copy(backup, dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
                    else Files.deleteIfExists(dir.resolve(name));
                }
                Files.delete(marker);
            }
            throw e;
        } finally {
            if (!Files.exists(marker)) {
                for (String name : names) {
                    Files.deleteIfExists(staged.resolve(name));
                    Files.deleteIfExists(staged.resolve(name + ".bak"));
                }
                Files.deleteIfExists(staged);
            }
        }
    }

    // If anything is wrong in the files, the old data is put back and an IOException is thrown.
    public void loadFromFile(String path) throws IOException {
        Path dir = Paths.get(path);
        if (Files.exists(dir.resolve(".save-in-progress")))
            throw new IOException("Interrupted save detected. Recover the backups before loading.");
        Map<String, Student> oldStudents = students;
        Map<String, Instructor> oldInstructors = instructors;
        Map<String, Course> oldCourses = courses;
        ArrayList<Enrollment> oldEnrollments = enrollments;
        students = new LinkedHashMap<>();
        instructors = new LinkedHashMap<>();
        courses = new LinkedHashMap<>();
        enrollments = new ArrayList<>();

        String file = "";
        try {
            file = "students.csv";
            for (String[] f : rows(dir, file)) {
                if (f.length != 4 && f.length != 5) throw new IOException("Invalid student row.");
                Student student = new Student(f[0], f[1], f[2], f[3]);
                if (f.length == 5) student.restorePasswordHash(f[4]);
                addStudent(student);
            }

            file = "instructors.csv";
            for (String[] f : rows(dir, file)) {
                if (f.length != 6 && f.length != 7) throw new IOException("Invalid instructor row.");
                Instructor instructor = new Instructor(f[0], f[1], f[2], f[3],
                        AcademicTitle.valueOf(f[4].trim().toUpperCase(Locale.ROOT)), f[5]);
                if (f.length == 7) instructor.restorePasswordHash(f[6]);
                addInstructor(instructor);
            }

            file = "courses.csv";
            for (String[] f : rows(dir, file)) {
                if (f.length == 0) throw new IOException("Empty course row.");
                if (f[0].equals("COURSE")) {
                    if (f.length != 5) throw new IOException("Invalid course row.");
                    addCourse(new Course(f[1], f[2], f[3].isEmpty() ? null : LocalDate.parse(f[3])));
                    if (!f[4].isEmpty()) assignInstructor(f[4], f[1]);
                } else if (f[0].equals("ASSESSMENT")) {
                    if (f.length != 6) throw new IOException("Invalid assessment row.");
                    getCourse(f[1]).addAssessment(new Assessment(f[2],
                            AssessmentType.valueOf(f[3].trim().toUpperCase(Locale.ROOT)),
                            Double.parseDouble(f[4]), Double.parseDouble(f[5])));
                } else throw new IOException("Unknown course record: " + f[0]);
            }

            file = "enrollments.csv";
            List<String[]> enrollmentRows = rows(dir, file);
            for (String[] f : enrollmentRows) {
                if (f.length == 0) throw new IOException("Empty enrollment row.");
                if (f[0].equals("ENROLLMENT")) {
                    if (f.length < 4 || f.length > 5) throw new IOException("Invalid enrollment row.");
                    enrollStudentByAdmin(f[1], f[2]);
                    if (f.length > 4 && !f[4].isEmpty())
                        findEnrollment(f[1], f[2]).setEnrollDate(LocalDate.parse(f[4]));
                } else if (f[0].equals("MARK")) {
                    if (f.length != 5) throw new IOException("Invalid mark row.");
                    recordMark(f[1], f[2], f[3], Double.parseDouble(f[4]));
                } else if (f[0].equals("WITHDRAWN")) {
                    if (f.length != 3) throw new IOException("Invalid withdrawn row.");
                    getStudent(f[1]).withdrawCourse(getCourse(f[2]).getCode());
                } else if (f[0].equals("WITHDRAWAL_COUNT")) {
                    if (f.length != 3) throw new IOException("Invalid withdrawal count row.");
                    getStudent(f[1]).setWithdrawalCount(Integer.parseInt(f[2]));
                } else throw new IOException("Unknown enrollment record: " + f[0]);
            }
            // Restore direct grades last: assessment rows must not erase them.
            for (String[] f : enrollmentRows) {
                if (f[0].equals("ENROLLMENT") && !f[3].isEmpty())
                    recordMark(f[1], f[2], Double.parseDouble(f[3]));
            }
        } catch (Exception e) {
            students = oldStudents;
            instructors = oldInstructors;
            courses = oldCourses;
            enrollments = oldEnrollments;
            throw new IOException("Problem in " + file + ": " + e.getMessage(), e);
        }
    }

    // ---------- small helpers ----------
    private Enrollment findEnrollment(String studentId, String courseCode) {
        for (Enrollment e : enrollments)
            if (e.matches(studentId, courseCode)) return e;
        return null;
    }

    private Enrollment requireEnrollment(String studentId, String courseCode) throws EnrollmentException {
        Enrollment e = findEnrollment(studentId, courseCode);
        if (e == null) throw new EnrollmentException("Student " + studentId + " is not registered in " + courseCode + ".");
        return e;
    }

    private static String format2(double number) {
        return String.format(Locale.US, "%.2f", number);
    }

    private static String row(String... fields) {
        for (int i = 0; i < fields.length; i++) {
            String value = fields[i] == null ? "" : fields[i].replace("\r", " ").replace("\n", " ");
            fields[i] = "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return String.join(",", fields);
    }

    private static List<String[]> rows(Path dir, String file) throws IOException {
        List<String[]> result = new ArrayList<>();
        boolean firstRow = true;
        boolean hasHeader = false;
        for (String line : Files.readAllLines(dir.resolve(file))) {
            if (firstRow && line.startsWith("\uFEFF")) line = line.substring(1);
            if (line.trim().isEmpty()) continue;
            List<String> fields = new ArrayList<>();
            StringBuilder value = new StringBuilder();
            boolean quoted = false;
            for (int i = 0; i < line.length(); i++) {
                char ch = line.charAt(i);
                if (ch == '"') {
                    if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                        value.append('"');
                        i++;
                    } else quoted = !quoted;
                } else if (ch == ',' && !quoted) {
                    fields.add(value.toString());
                    value.setLength(0);
                } else value.append(ch);
            }
            if (quoted) throw new IOException("Unclosed quote in " + file);
            fields.add(value.toString());
            String[] f = fields.toArray(new String[0]);
            if (firstRow) {
                firstRow = false;
                if (f[0].equals("student_id") || f[0].equals("instructor_id") || f[0].equals("record_type")) {
                    hasHeader = true;
                    continue;
                }
            }
            if (hasHeader) f = readFormattedRow(file, f);
            result.add(f);
        }
        return result;
    }

    // Convert the new fixed-column CSV layout to the existing record format.
    // Old headerless files can still be read without conversion.
    private static String[] readFormattedRow(String file, String[] f) throws IOException {
        if (file.equals("students.csv") && f.length == 5) return f;
        if (file.equals("instructors.csv") && f.length == 7) return f;
        if (file.equals("courses.csv") && f.length == 9) {
            if (f[0].equals("COURSE")) return Arrays.copyOf(f, 5);
            if (f[0].equals("ASSESSMENT")) return new String[]{f[0], f[1], f[5], f[6], f[7], f[8]};
        }
        if (file.equals("enrollments.csv") && f.length == 8) {
            if (f[0].equals("ENROLLMENT")) return Arrays.copyOf(f, 5);
            if (f[0].equals("MARK")) return new String[]{f[0], f[1], f[2], f[5], f[6]};
            if (f[0].equals("WITHDRAWN")) return Arrays.copyOf(f, 3);
            if (f[0].equals("WITHDRAWAL_COUNT")) return new String[]{f[0], f[1], f[7]};
        }
        throw new IOException("Invalid formatted row in " + file);
    }
}
