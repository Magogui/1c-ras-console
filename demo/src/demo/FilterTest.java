package demo;

import ru.rasconsole.ui.table.FilterRule;
import ru.rasconsole.ui.table.FilterRule.Op;

/** Проверка условий отбора без интерфейса: текстовые и числовые операторы, сохранение и разбор. */
public final class FilterTest {

    private static int checks;
    private static int failed;

    public static void main(String[] args) {
        FilterRule eq = FilterRule.of("Пользователь", Op.EQ, " Иванов ");
        expect("равенство без учёта регистра и пробелов", eq.matches("Иванов", "иванов"), true);
        expect("равенство — другое значение", eq.matches("Петрова", "Петрова"), false);
        expect("не равно — совпало", FilterRule.of("Пользователь", Op.NE, "Иванов").matches("Иванов", "Иванов"), false);
        expect("не равно — не совпало", FilterRule.of("Пользователь", Op.NE, "Иванов").matches("Петрова", "Петрова"), true);
        expect("содержит без учёта регистра", FilterRule.of("ИБ", Op.CONTAINS, "UH").matches("buh", "buh"), true);
        expect("не содержит", FilterRule.of("ИБ", Op.NOT_CONTAINS, "UH").matches("buh", "buh"), false);
        expect("начинается с", FilterRule.of("ИБ", Op.STARTS, "bu").matches("buh", "buh"), true);
        expect("начинается с — мимо", FilterRule.of("ИБ", Op.STARTS, "uh").matches("buh", "buh"), false);
        expect("число больше", FilterRule.of("Вызов", Op.GT, "5000").matches(95_000, "95000"), true);
        expect("число не больше", FilterRule.of("Вызов", Op.GT, "5000").matches(4_200, "4200"), false);
        expect("число меньше", FilterRule.of("Вызов", Op.LT, "5000").matches(4_200, "4200"), true);
        expect("больше или равно", FilterRule.of("Вызов", Op.GE, "5000").matches(5_000, "5000"), true);
        expect("меньше или равно", FilterRule.of("Вызов", Op.LE, "5000").matches(5_001, "5001"), false);
        expect("числовое условие и текст без числа", FilterRule.of("Вызов", Op.GT, "5000").matches("нет", "нет"), false);
        expect("значение не число", FilterRule.of("Вызов", Op.GT, "пять").matches(95_000, "95000"), false);
        expect("запятая как десятичный знак", FilterRule.of("Память", Op.GT, "5,5").matches(6.0, "6"), true);
        expect("число из текста ячейки", FilterRule.of("Сеанс", Op.EQ, "5").matches(5, "5"), true);
        expect("5 = 5,0", FilterRule.of("Сеанс", Op.EQ, "5,0").matches(5, "5"), true);
        expect("пустое значение", FilterRule.of("ИБ", Op.EQ, "").matches(null, ""), true);
        expect("подпись условия", FilterRule.of("Пользователь", Op.NE, "Сидоров").describe(), "Пользователь ≠ Сидоров");
        expect("подпись числового условия", FilterRule.of("Вызов", Op.GE, "5000").describe(), "Вызов ≥ 5000");
        FilterRule saved = FilterRule.of("Пользователь", Op.NE, "Сидоров; Иванов");
        FilterRule decoded = FilterRule.decode(saved.encode());
        expect("сохранение и разбор", decoded != null && decoded.column().equals("Пользователь")
            && decoded.op() == Op.NE && decoded.value().equals("Сидоров; Иванов"), true);
        expect("разбор мусора", FilterRule.decode("просто текст"), null);
        expect("разбор неизвестного оператора", FilterRule.decode("Колонка\u001fНЕТ\u001fзначение"), null);

        System.out.println(failed == 0
            ? "FilterTest: OK, checks: " + checks
            : "FilterTest: FAILED " + failed + " of " + checks);
        System.exit(failed == 0 ? 0 : 1);
    }

    private static void expect(String what, Object actual, Object expected) {
        checks++;
        boolean ok = actual == null ? expected == null : actual.equals(expected);
        if (!ok) {
            failed++;
            System.out.println("  ОШИБКА: " + what + " — получено «" + actual + "», ожидалось «" + expected + "»");
        }
    }
}
