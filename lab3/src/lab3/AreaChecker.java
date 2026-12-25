package lab3;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Валидация параметров и проверка попадания точки в область.
 *
 * Область (вариант):
 *  - II четверть: четверть круга радиуса R с центром в начале координат;
 *  - III четверть: квадрат -R <= x <= 0, -R <= y <= 0;
 *  - I четверть: треугольник (0,0), (R/2,0), (0,R/2);
 *  - IV четверть: пусто.
 *
 * Вся арифметика на BigDecimal, поэтому границы проверяются без ошибок округления.
 */
public final class AreaChecker {

    public static final BigDecimal X_MIN = new BigDecimal("-4");
    public static final BigDecimal X_MAX = new BigDecimal("4");
    public static final BigDecimal Y_MIN = new BigDecimal("-5");
    public static final BigDecimal Y_MAX = new BigDecimal("3");

    /** Допустимые значения радиуса (как в Select). */
    public static final List<String> R_VALUES =
            Collections.unmodifiableList(Arrays.asList("1", "1.5", "2", "2.5", "3"));

    public static final int MAX_X_COUNT = 20;
    private static final int MAX_NUMBER_LENGTH = 50;
    private static final Pattern NUMBER = Pattern.compile("^-?\\d+(\\.\\d+)?$");

    private AreaChecker() {
    }

    /** Ошибка валидации входных данных. */
    public static class ValidationException extends Exception {
        private static final long serialVersionUID = 1L;

        public ValidationException(String message) {
            super(message);
        }
    }

    public static BigDecimal parseX(String raw) throws ValidationException {
        BigDecimal value = parseNumber(raw, "X");
        if (value.compareTo(X_MIN) < 0 || value.compareTo(X_MAX) > 0) {
            throw new ValidationException("X должен быть в диапазоне от " + X_MIN + " до " + X_MAX);
        }
        return value;
    }

    public static BigDecimal parseY(String raw) throws ValidationException {
        BigDecimal value = parseNumber(raw, "Y");
        if (value.compareTo(Y_MIN) < 0 || value.compareTo(Y_MAX) > 0) {
            throw new ValidationException("Y должен быть в диапазоне от " + Y_MIN + " до " + Y_MAX);
        }
        return value;
    }

    public static BigDecimal parseR(String raw) throws ValidationException {
        BigDecimal value = parseNumber(raw, "R");
        for (String allowed : R_VALUES) {
            if (value.compareTo(new BigDecimal(allowed)) == 0) {
                return value;
            }
        }
        throw new ValidationException("R должен быть одним из значений: " + String.join(", ", R_VALUES));
    }

    private static BigDecimal parseNumber(String raw, String name) throws ValidationException {
        if (raw == null || raw.trim().isEmpty()) {
            throw new ValidationException("Не передан параметр " + name);
        }
        String s = raw.trim().replace(',', '.');
        if (s.length() > MAX_NUMBER_LENGTH) {
            throw new ValidationException("Значение " + name + " слишком длинное");
        }
        if (!NUMBER.matcher(s).matches()) {
            throw new ValidationException(name + " должен быть числом");
        }
        return new BigDecimal(s);
    }

    public static boolean isHit(BigDecimal x, BigDecimal y, BigDecimal r) {
        int xs = x.signum();
        int ys = y.signum();
        BigDecimal negR = r.negate();

        // I четверть: треугольник x >= 0, y >= 0, x + y <= R/2  (то же, что 2(x + y) <= R)
        if (xs >= 0 && ys >= 0 && x.add(y).multiply(BigDecimal.valueOf(2)).compareTo(r) <= 0) {
            return true;
        }
        // II четверть: четверть круга радиуса R: x <= 0, y >= 0, x^2 + y^2 <= R^2
        if (xs <= 0 && ys >= 0 && x.multiply(x).add(y.multiply(y)).compareTo(r.multiply(r)) <= 0) {
            return true;
        }
        // III четверть: квадрат -R <= x <= 0, -R <= y <= 0
        return xs <= 0 && ys <= 0 && x.compareTo(negR) >= 0 && y.compareTo(negR) >= 0;
    }

    /** Число без лишних нулей и без экспоненты: 1.50 -> 1.5, 0.0 -> 0. */
    public static String format(BigDecimal value) {
        BigDecimal stripped = value.stripTrailingZeros();
        return stripped.signum() == 0 ? "0" : stripped.toPlainString();
    }
}
