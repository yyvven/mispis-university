public final class UniversityTest {
    private static void reject(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Ожидался отказ");
        } catch (IllegalArgumentException expected) {
            // Отказ предусмотрен сценарием.
        }
    }

    public static void main(String[] args) {
        University u = new University();
        u.register("1", "Иванова", Position.LECTURER);
        u.register("2", "Орлов", Position.RESEARCHER);
        reject(() -> u.register("1", "Орлов", Position.RESEARCHER));
        reject(() -> u.find("3"));
        reject(() -> u.register(" ", "Орлов", Position.LECTURER));
        u.assignCourse("1", "Базы данных", 108);
        reject(() -> u.assignCourse("1", "Базы данных", 72));
        reject(() -> u.assignCourse("2", "Логика", 72));
        reject(() -> u.assignCourse("1", "Логика", 0));
        reject(() -> u.assignCourse("1", "Логика", 793));
        u.assignCourse("1", "Практика", 792);
        u.addPublication("2", "Моделирование");
        reject(() -> u.addPublication("2", " Моделирование "));
        reject(() -> u.addPublication("2", " "));
        if (u.find("1").hours() != 900 || !u.report().contains("Моделирование")
                || !u.find("2").card().contains("Публикаций — 1"))
            throw new AssertionError("Ошибка в отчёте");
        u.register("101", "Иванова Анна Павловна", Position.LECTURER);
        u.assignCourse("101", "Проектирование информационных систем", 72);
        u.assignCourse("101", "Базы данных", 108);
        u.assignCourse("101", "Алгоритмы", 36);
        reject(() -> u.assignCourse("101", "Алгоритмы", 36));
        if (u.find("101").hours() != 216) throw new AssertionError("Ошибка назначения");
        System.out.println("Все проверки пройдены");
    }
}
