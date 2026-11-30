package ru.rasconsole.ui.table;

import java.util.Locale;

/**
 * Условие отбора в таблице: колонка, оператор и значение.
 * <p>
 * Не зависит от JavaFX: проверка совпадения вынесена сюда, поэтому её можно тестировать
 * без запуска интерфейса. Текстовые условия сравнивают то, что видно в ячейке; числовые —
 * исходное значение строки (например, «Время вызова (тек.), мс» больше 60000).
 */
public final class FilterRule {

    /** Оператор сравнения. */
    public enum Op {
        EQ("равно"),
        NE("не равно"),
        CONTAINS("содержит"),
        NOT_CONTAINS("не содержит"),
        STARTS("начинается с"),
        GT("больше"),
        GE("больше или равно"),
        LT("меньше"),
        LE("меньше или равно");

        private final String label;

        Op(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }

        /** Числовое сравнение по исходному значению, а не по тексту ячейки. */
        public boolean numeric() {
            return this == GT || this == GE || this == LT || this == LE;
        }

        /** Как условие выглядит в подписи отбора. */
        public String sign() {
            return switch (this) {
                case EQ -> "=";
                case NE -> "≠";
                case CONTAINS -> "содержит";
                case NOT_CONTAINS -> "не содержит";
                case STARTS -> "начинается с";
                case GT -> ">";
                case GE -> "≥";
                case LT -> "<";
                case LE -> "≤";
            };
        }

        @Override
        public String toString() {
            return label;
        }
    }

    /** Разделитель внутри сохранённого условия (в ui.properties попадает как \\u001f). */
    private static final char SEP = '\u001f';

    private final String column;
    private final Op op;
    private final String value;

    public FilterRule(String column, Op op, String value) {
        this.column = column == null ? "" : column.replace(SEP, ' ');
        this.op = op == null ? Op.EQ : op;
        this.value = value == null ? "" : value.replace(SEP, ' ');
    }

    public static FilterRule of(String column, Op op, String value) {
        return new FilterRule(column, op, value);
    }

    public String column() {
        return column;
    }

    public Op op() {
        return op;
    }

    public String value() {
        return value;
    }

    /** Подпись для строки состояния и значка отбора: «Пользователь = Иванов». */
    public String describe() {
        return column + " " + op.sign() + " " + (value.isEmpty() ? "(пусто)" : value);
    }

    /** Совпадает ли строка с условием. {@code raw} — исходное значение колонки, {@code text} — как в ячейке. */
    public boolean matches(Object raw, String text) {
        String cell = text == null ? "" : text;
        switch (op) {
            case EQ:
                return equalsCell(raw, cell);
            case NE:
                return !equalsCell(raw, cell);
            case CONTAINS:
                return low(cell).contains(low(value));
            case NOT_CONTAINS:
                return !low(cell).contains(low(value));
            case STARTS:
                return low(cell).startsWith(low(value));
            default:
                Double a = num(raw);
                Double b = num(value);
                return a != null && b != null && compare(a, b);
        }
    }

    private boolean compare(double a, double b) {
        return switch (op) {
            case GT -> a > b;
            case GE -> a >= b;
            case LT -> a < b;
            case LE -> a <= b;
            default -> false;
        };
    }

    /** Равенство: по тексту ячейки без учёта регистра, а для чисел — ещё и по значению («5» = «5,0»). */
    private boolean equalsCell(Object raw, String cell) {
        if (cell.trim().equalsIgnoreCase(value.trim())) return true;
        Double a = num(raw);
        Double b = num(value);
        return a != null && b != null && Double.compare(a, b) == 0;
    }

    private static String low(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT);
    }

    /** Число из значения строки, числа или текста; null — не число. */
    public static Double num(Object v) {
        if (v instanceof Number n) return n.doubleValue();
        if (v instanceof String s) return num(s);
        return null;
    }

    /** Число из текста: пробелы-разделители тысяч и запятая как десятичный знак. */
    public static Double num(String s) {
        if (s == null) return null;
        String t = s.trim().replace('\u00a0', ' ').replace(" ", "").replace(',', '.');
        if (t.isEmpty()) return null;
        try {
            return Double.valueOf(t);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Можно ли сравнить введённое значение как число (для числовых операторов). */
    public static boolean isNumber(String s) {
        return num(s) != null;
    }

    /** Сохранение в ui.properties: колонка, оператор и значение через разделитель. */
    public String encode() {
        return column + SEP + op.name() + SEP + value;
    }

    /** Разбор сохранённого условия; null — строка не похожа на условие. */
    public static FilterRule decode(String s) {
        if (s == null) return null;
        int a = s.indexOf(SEP);
        int b = a < 0 ? -1 : s.indexOf(SEP, a + 1);
        if (a < 0 || b < 0) return null;
        String column = s.substring(0, a);
        String opName = s.substring(a + 1, b);
        String value = s.substring(b + 1);
        try {
            return new FilterRule(column, Op.valueOf(opName), value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    @Override
    public String toString() {
        return describe();
    }
}
