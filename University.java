import java.time.LocalDate;
import java.util.*;
import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.GridLayout;

public class University {
    final String name;
    final Map<String,Faculty> faculties = new LinkedHashMap<>();
    final Map<Integer,Employee> employees = new LinkedHashMap<>();
    final Map<Integer,Course> courses = new LinkedHashMap<>();
    final Map<String,Project> projects = new LinkedHashMap<>();

    University(String name) { this.name = text(name); }

    static String text(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Заполните все поля");
        return value.strip();
    }

    static void check(boolean ok, String message) {
        if (!ok) throw new IllegalArgumentException(message);
    }

    int employeeCount() { return employees.size(); }

    void addFaculty(String faculty, String institute, String address, int code,
                    String fullName, String email, String field) {
        String key = text(faculty);
        check(!faculties.containsKey(key), "Факультет уже есть");
        check(!employees.containsKey(code), "Код декана занят");
        Institute unit = new Institute(institute, address);
        ResearchAssociate dean = new ResearchAssociate(code, fullName, email, field, unit);
        faculties.put(key, new Faculty(key, dean, unit));
        employees.put(code, dean);
    }

    Faculty faculty(String name) {
        Faculty result = faculties.get(text(name));
        check(result != null, "Факультет не найден");
        return result;
    }

    void addInstitute(String faculty, String title, String address, int code) {
        Faculty f = faculty(faculty);
        ResearchAssociate member = researcher(code);
        Institute unit = new Institute(title, address);
        check(!f.institutes.containsKey(unit.name), "Кафедра уже есть");
        f.institutes.put(unit.name, unit);
        member.attach(unit);
    }

    ResearchAssociate researcher(int code) {
        Employee e = employees.get(code);
        check(e instanceof ResearchAssociate, "Научный сотрудник не найден");
        return (ResearchAssociate) e;
    }

    void register(String faculty, String institute, int code, String fullName,
                  String email, String field, int courseId) {
        Institute unit = faculty(faculty).institute(institute);
        check(!employees.containsKey(code), "Социальный код занят");
        check(courseId == 0 || courses.containsKey(courseId), "Курс не найден");
        ResearchAssociate member = courseId == 0
            ? new ResearchAssociate(code, fullName, email, field, unit)
            : new Lecturer(code, fullName, email, field, unit, courses.get(courseId));
        employees.put(code, member);
    }

    void attach(int code, String faculty, String institute) {
        researcher(code).attach(faculty(faculty).institute(institute));
    }

    void newCourse(int id, String title, float hours, int code) {
        check(!courses.containsKey(id), "Номер курса занят");
        Course course = new Course(id, title, hours);
        teachCourse(code, course);
        courses.put(id, course);
    }

    void teachCourse(int code, Course course) {
        ResearchAssociate member = researcher(code);
        if (member instanceof Lecturer teacher) {
            teacher.teach(course);
        } else {
            Lecturer teacher = new Lecturer(member, course);
            for (Institute unit : member.institutes) {
                unit.staff.remove(member);
                unit.staff.add(teacher);
            }
            for (Project p : projects.values()) p.replace(member, teacher);
            for (Faculty f : faculties.values()) if (f.dean == member) f.dean = teacher;
            employees.put(code, teacher);
        }
    }

    void assign(int code, int courseId) {
        check(courses.containsKey(courseId), "Курс не найден");
        teachCourse(code, courses.get(courseId));
    }

    void newProject(String title, LocalDate start, LocalDate end, int code, int hours) {
        String key = text(title);
        check(!projects.containsKey(key), "Проект уже есть");
        Project project = new Project(key, start, end);
        project.add(researcher(code), hours);
        projects.put(key, project);
    }

    void participate(int code, String title, int hours) {
        ResearchAssociate member = researcher(code);
        Project project = projects.get(text(title));
        check(project != null, "Проект не найден");
        project.add(member, hours);
    }

    String report() {
        StringBuilder out = new StringBuilder(name + "   |   Сотрудников: " + employeeCount() + "\n");
        for (Faculty f : faculties.values()) {
            out.append("\nФакультет: " + f.name + "   ·   Декан: " + f.dean.name + "\n");
            for (Institute unit : f.institutes.values()) {
                out.append("Кафедра: " + unit.name + "   ·   " + unit.address + "\n");
                for (ResearchAssociate r : unit.staff) {
                    out.append("  " + r.ssNo + "  " + r.name + "  |  " + r.email + "  |  " + r.fieldOfStudy + "\n");
                    if (r instanceof Lecturer teacher)
                        for (Course c : teacher.courses)
                            out.append("       Курс №" + c.id + "  " + c.name + " — " + c.hours + " ч/нед.\n");
                }
            }
        }
        for (Project p : projects.values()) {
            out.append("\nПроект: " + p.name + "   ·   " + p.start + " — " + p.end + "\n");
            for (Participation item : p.team.values())
                out.append("  " + item.researcher.name + " — " + item.hours + " ч\n");
        }
        return out.toString();
    }

    static University demo() {
        University u = new University("Университетская информационная система");
        u.addFaculty("Компьютерные науки", "Информационные системы", "Университетская пл., 1",
                     101, "Иванова А. П.", "ivanova@example.org", "Моделирование");
        u.newCourse(11, "Проектирование ИС", 4, 101);
        u.register("Компьютерные науки", "Информационные системы", 102,
                   "Орлов И. О.", "orlov@example.org", "Анализ данных", 0);
        u.addFaculty("Математика", "Алгебра", "Учебная ул., 2",
                     201, "Соколова Е. В.", "sokolova@example.org", "Теория графов");
        u.newCourse(21, "Дискретная математика", 3, 201);
        u.newProject("Анализ графов", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 5, 31), 201, 80);
        return u;
    }

    String[] input(String title, String labels) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        String[] fields = labels.split(";");
        JTextField[] values = new JTextField[fields.length];
        for (int i = 0; i < fields.length; i++) {
            panel.add(new JLabel(fields[i]));
            values[i] = new JTextField(22);
            panel.add(values[i]);
        }
        if (JOptionPane.showConfirmDialog(null, panel, title, JOptionPane.OK_CANCEL_OPTION)
                != JOptionPane.OK_OPTION) return null;
        return Arrays.stream(values).map(v -> text(v.getText())).toArray(String[]::new);
    }

    void execute(int action, String title, JTextArea output) {
        String person = "Факультет;Кафедра;";
        String data = "Социальный код;Имя;Электронная почта;Область исследований";
        String[] prompts = {
            person + "Адрес;" + data,
            person + "Адрес;Код первого сотрудника",
            person + data + ";Номер курса (0 — без курса)",
            "Код сотрудника;Факультет;Кафедра",
            "Номер курса;Название;Часов в неделю;Код сотрудника",
            "Код сотрудника;Номер курса",
            "Проект;Начало (ГГГГ-ММ-ДД);Конец (ГГГГ-ММ-ДД);Код первого участника;Часы",
            "Код сотрудника;Проект;Часы"
        };
        try {
            if (action < prompts.length) {
                String[] x = input(title, prompts[action]);
                if (x == null) return;
                switch (action) {
                    case 0 -> addFaculty(x[0], x[1], x[2], Integer.parseInt(x[3]), x[4], x[5], x[6]);
                    case 1 -> addInstitute(x[0], x[1], x[2], Integer.parseInt(x[3]));
                    case 2 -> register(x[0], x[1], Integer.parseInt(x[2]), x[3], x[4], x[5], Integer.parseInt(x[6]));
                    case 3 -> attach(Integer.parseInt(x[0]), x[1], x[2]);
                    case 4 -> newCourse(Integer.parseInt(x[0]), x[1], Float.parseFloat(x[2].replace(',', '.')), Integer.parseInt(x[3]));
                    case 5 -> assign(Integer.parseInt(x[0]), Integer.parseInt(x[1]));
                    case 6 -> newProject(x[0], LocalDate.parse(x[1]), LocalDate.parse(x[2]), Integer.parseInt(x[3]), Integer.parseInt(x[4]));
                    case 7 -> participate(Integer.parseInt(x[0]), x[1], Integer.parseInt(x[2]));
                }
            }
            output.setText(report());
            output.setCaretPosition(0);
        } catch (NumberFormatException | java.time.DateTimeException ex) {
            JOptionPane.showMessageDialog(null, "Проверьте числа и даты");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage());
        }
    }

    void showWindow() {
        JFrame frame = new JFrame(name);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel root = new JPanel(new BorderLayout(14, 14));
        root.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JLabel label = new JLabel("Научно-педагогический состав университета");
        label.setFont(label.getFont().deriveFont(20f));
        root.add(label, BorderLayout.NORTH);
        JTextArea out = new JTextArea(20, 67);
        out.setFont(new java.awt.Font("SansSerif", 0, 15));
        out.setMargin(new java.awt.Insets(12, 12, 12, 12));
        out.setEditable(false);
        JPanel controls = new JPanel(new GridLayout(0, 1, 0, 4));
        String[] names = {"Создать факультет", "Добавить кафедру", "Принять сотрудника",
            "Прикрепить к кафедре", "Открыть курс", "Назначить преподавателя",
            "Создать проект", "Добавить участника", "Сводка университета"};
        for (int i = 0; i < names.length; i++) {
            int index = i;
            JButton button = new JButton(names[i]);
            button.addActionListener(event -> execute(index, names[index], out));
            controls.add(button);
        }
        root.add(controls, BorderLayout.WEST);
        root.add(new JScrollPane(out), BorderLayout.CENTER);
        execute(8, names[8], out);
        frame.setContentPane(root);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public static void main(String[] args) {
        University u = demo();
        SwingUtilities.invokeLater(u::showWindow);
    }
}

abstract class Employee {
    final int ssNo;
    final String name;
    final String email;
    static int counter;

    Employee(int code, String fullName, String mail) {
        University.check(code > 0, "Нужен положительный код");
        ssNo = code;
        name = University.text(fullName);
        email = University.text(mail);
        University.check(email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"), "Неверная почта");
    }

    Employee(Employee source) {
        ssNo = source.ssNo;
        name = source.name;
        email = source.email;
    }
}

class AdministrativeEmployee extends Employee {

    AdministrativeEmployee(int code, String name, String email) {
        super(code, name, email);
        counter++;
    }
}

class ResearchAssociate extends Employee {
    final String fieldOfStudy;
    final Set<Institute> institutes = new LinkedHashSet<>();

    ResearchAssociate(int code, String name, String email, String field, Institute unit) {
        super(code, name, email);
        fieldOfStudy = University.text(field);
        attach(unit);
        counter++;
    }

    ResearchAssociate(ResearchAssociate source) {
        super(source);
        fieldOfStudy = source.fieldOfStudy;
        institutes.addAll(source.institutes);
    }

    void attach(Institute unit) {
        University.check(institutes.add(unit), "Сотрудник уже на этой кафедре");
        unit.staff.add(this);
    }
}

class Lecturer extends ResearchAssociate {
    final Set<Course> courses = new LinkedHashSet<>();

    Lecturer(int code, String name, String email, String field, Institute unit, Course course) {
        super(code, name, email, field, unit);
        teach(course);
    }

    Lecturer(ResearchAssociate source, Course course) {
        super(source);
        teach(course);
    }

    void teach(Course course) {
        University.check(courses.add(course), "Курс уже назначен");
        course.lecturers.add(this);
    }
}

class Faculty {
    final String name;
    Employee dean;
    final Map<String,Institute> institutes = new LinkedHashMap<>();

    Faculty(String name, Employee dean, Institute first) {
        this.name = name;
        this.dean = dean;
        institutes.put(first.name, first);
    }

    Institute institute(String title) {
        Institute unit = institutes.get(University.text(title));
        University.check(unit != null, "Кафедра не найдена");
        return unit;
    }
}

class Institute {
    final String name;
    final String address;
    final Set<ResearchAssociate> staff = new LinkedHashSet<>();

    Institute(String name, String address) {
        this.name = University.text(name);
        this.address = University.text(address);
    }
}

class Course {
    final int id;
    final String name;
    final float hours;
    final Set<Lecturer> lecturers = new LinkedHashSet<>();

    Course(int id, String title, float hours) {
        University.check(id > 0 && Float.isFinite(hours) && hours > 0 && hours <= 168,
                         "Проверьте номер курса и часы в неделю");
        this.id = id;
        name = University.text(title);
        this.hours = hours;
    }
}

class Project {
    final String name;
    final LocalDate start;
    final LocalDate end;
    final Map<ResearchAssociate,Participation> team = new LinkedHashMap<>();

    Project(String name, LocalDate start, LocalDate end) {
        University.check(start != null && end != null && !end.isBefore(start), "Неверные даты");
        this.name = name;
        this.start = start;
        this.end = end;
    }

    void add(ResearchAssociate member, int hours) {
        University.check(!team.containsKey(member), "Участник уже в проекте");
        team.put(member, new Participation(member, this, hours));
    }

    void replace(ResearchAssociate previous, ResearchAssociate next) {
        Participation old = team.remove(previous);
        if (old != null) add(next, old.hours);
    }
}

class Participation {
    final ResearchAssociate researcher;
    final Project project;
    final int hours;

    Participation(ResearchAssociate member, Project project, int hours) {
        University.check(hours > 0, "Укажите положительное число часов");
        researcher = member;
        this.project = project;
        this.hours = hours;
    }
}

