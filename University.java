import java.util.*;
import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.GridLayout;

enum Position { LECTURER, RESEARCHER }

final class Staff {
    private final String name;
    private final Position position;
    private final Map<String,Integer> courses = new LinkedHashMap<>();
    private final Set<String> publications = new LinkedHashSet<>();

    Staff(String name, Position position) {
        this.name = University.required(name);
        this.position = Objects.requireNonNull(position);
    }

    int hours() {
        return courses.values().stream().mapToInt(Integer::intValue).sum();
    }

    void assign(String course, int hours) {
        if (position != Position.LECTURER)
            throw new IllegalArgumentException("Нагрузка доступна только преподавателю");
        String title = University.required(course);
        if (hours <= 0 || hours > 900 - hours())
            throw new IllegalArgumentException("Недопустимая нагрузка");
        if (courses.putIfAbsent(title, hours) != null)
            throw new IllegalArgumentException("Дисциплина уже назначена");
    }

    void publish(String title) {
        if (!publications.add(University.required(title)))
            throw new IllegalArgumentException("Публикация уже зарегистрирована");
    }

    String card() {
        String role = position == Position.LECTURER ? "Преподаватель" : "Научный сотрудник";
        StringBuilder text = new StringBuilder(name + "   ·   " + role + "\n");
        if (position == Position.LECTURER) {
            courses.forEach((course, value) -> text.append("  " + course + " — " + value + " ч\n"));
            text.append("  Всего часов за учебный год — " + hours() + "\n");
        }
        text.append("  Публикаций — " + publications.size() + "\n");
        for (String title : publications) text.append("  «" + title + "»\n");
        return text.toString();
    }
}

public final class University {
    private final Map<String,Staff> staff = new LinkedHashMap<>();

    static String required(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Заполните поле");
        return value.strip();
    }

    void register(String id, String name, Position position) {
        if (staff.putIfAbsent(required(id), new Staff(name, position)) != null)
            throw new IllegalArgumentException("Табельный номер уже занят");
    }

    Staff find(String id) {
        Staff member = staff.get(required(id));
        if (member == null) throw new IllegalArgumentException("Сотрудник не найден");
        return member;
    }

    void assignCourse(String id, String course, int hours) {
        find(id).assign(course, hours);
    }

    void addPublication(String id, String title) {
        find(id).publish(title);
    }

    String report() {
        StringBuilder result = new StringBuilder();
        staff.forEach((id, member) -> result.append("№ " + id + "   " + member.card() + "\n"));
        return result.toString();
    }

    public static void main(String[] args) {
        University university = new University();
        university.register("101", "Иванова Анна Павловна", Position.LECTURER);
        university.register("102", "Орлов Илья Олегович", Position.RESEARCHER);
        university.assignCourse("101", "Проектирование информационных систем", 72);
        university.assignCourse("101", "Базы данных", 108);
        university.addPublication("102", "Моделирование процессов разработки");
        SwingUtilities.invokeLater(() -> new StaffWindow(university).showWindow());
    }
}

final class StaffWindow {
    private final University university;
    private final JFrame frame = new JFrame("Университетская информационная система");
    private final JTextArea output = new JTextArea(15, 58);

    StaffWindow(University university) { this.university = university; }

    private String input(String label) {
        String value = JOptionPane.showInputDialog(frame, label);
        if (value == null) throw new java.util.concurrent.CancellationException();
        return value;
    }

    void execute(int action) {
        try {
            if (action == 4) {
                output.setText(university.report());
                return;
            }
            String id = input("Табельный номер");
            switch (action) {
                case 0 -> {
                    String name = input("ФИО сотрудника");
                    int role = JOptionPane.showOptionDialog(frame, "Должность", "Регистрация",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null,
                        new String[]{"Преподаватель", "Научный сотрудник"}, null);
                    if (role < 0) return;
                    university.register(id, name, Position.values()[role]);
                }
                case 1 -> university.assignCourse(id, input("Дисциплина"),
                    Integer.parseInt(input("Часы за учебный год").strip()));
                case 2 -> university.addPublication(id, input("Название публикации"));
                case 3 -> { }
                default -> throw new IllegalArgumentException("Нет такой операции");
            }
            output.setText(university.find(id).card());
        } catch (java.util.concurrent.CancellationException ignored) {
            // Отмена ввода оставляет карточку без изменений.
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(frame, ex instanceof NumberFormatException
                ? "Введите целое число часов" : ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    void showWindow() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JPanel panel = new JPanel(new BorderLayout(12, 14));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JLabel label = new JLabel("Научно-педагогический состав кафедры");
        label.setFont(label.getFont().deriveFont(20f));
        panel.add(label, BorderLayout.NORTH);
        JPanel controls = new JPanel(new GridLayout(5, 1, 0, 6));
        String[] names = {"Добавить сотрудника", "Назначить дисциплину",
            "Учесть публикацию", "Открыть карточку", "Отчёт кафедры"};
        for (int i = 0; i < names.length; i++) {
            int index = i;
            JButton button = new JButton(names[i]);
            button.addActionListener(event -> execute(index));
            controls.add(button);
        }
        output.setEditable(false);
        output.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 15));
        output.setMargin(new java.awt.Insets(12, 12, 12, 12));
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        panel.add(controls, BorderLayout.WEST);
        panel.add(new JScrollPane(output), BorderLayout.CENTER);
        frame.setContentPane(panel);
        execute(4);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
