import java.time.LocalDate;

public class UniversityTest {
    static int passed;

    static void verify(boolean condition) {
        if (!condition) throw new AssertionError("Проверка " + (passed + 1));
        passed++;
    }

    static void reject(Runnable command) {
        try {
            command.run();
            throw new AssertionError("Ожидался отказ");
        } catch (IllegalArgumentException expected) {
            passed++;
        }
    }

    public static void main(String[] args) {
        University u = University.demo();
        verify(u.employeeCount() == 3 && Employee.counter == 3);
        verify(u.faculties.size() == 2 && u.faculty("Математика").dean == u.researcher(201));
        String title = "Анализ графов";
        Project p = u.projects.get(title);
        u.participate(102, title, 36);
        verify(p.team.get(u.researcher(102)).hours == 36);
        reject(() -> u.participate(102, title, 20));
        reject(() -> u.participate(101, title, 0));
        reject(() -> u.participate(111, title, 10));
        reject(() -> u.participate(101, "Нет проекта", 10));
        reject(() -> u.newProject("Тест", p.end, p.start, 101, 2));
        reject(() -> u.newProject("Тест", p.start, p.end, 101, -5));
        verify(u.projects.size() == 1 && p.team.size() == 2);
        u.addInstitute("Математика", "Статистика", "Учебная ул., 3", 102);
        u.attach(102, "Математика", "Алгебра");
        reject(() -> u.attach(102, "Математика", "Алгебра"));
        reject(() -> u.newCourse(21, "Графы", 4, 102));
        reject(() -> u.newCourse(22, "Графы", Float.NaN, 102));
        reject(() -> u.newCourse(22, "Графы", -1, 102));
        u.assign(102, 11);
        Lecturer member = (Lecturer) u.researcher(102);
        verify(member.institutes.size() == 3 && member.institutes.stream().allMatch(i -> i.staff.contains(member)));
        verify(p.team.get(member).hours == 36 && p.team.size() == 2);
        verify(u.courses.get(11).lecturers.size() == 2 && member.courses.size() == 1);
        reject(() -> u.assign(102, 11));
        reject(() -> u.assign(102, 99));
        u.newCourse(22, "Графы", 2.5f, 102);
        verify(member.courses.size() == 2 && u.courses.get(22).hours == 2.5f);
        reject(() -> u.register("Математика", "Алгебра", 101, "Иванов", "i@example.org", "Анализ", 0));
        reject(() -> u.register("Математика", "Нет", 202, "Иванов", "i@example.org", "Анализ", 0));
        reject(() -> u.register("Математика", "Алгебра", 202, "Иванов", "ошибка", "Анализ", 0));
        u.register("Математика", "Алгебра", 202, "Иванов", "i@example.org", "Анализ", 21);
        verify(u.employeeCount() == 4 && Employee.counter == 4 && u.researcher(202) instanceof Lecturer);
        verify(u.report().contains("Орлов И. О. — 36 ч"));
        System.out.println("Пройдено проверок: " + passed);
    }
}
