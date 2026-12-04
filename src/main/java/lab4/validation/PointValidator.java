package lab4.validation;

import lab4.model.Point;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

public final class PointValidator {
    private static final Set<String> FORM_X = Set.of("-4", "-3", "-2", "-1", "0", "1", "2", "3", "4");
    public static final Set<String> RADII = Set.of("1", "2", "3", "4", "5");
    private static final Pattern DECIMAL = Pattern.compile("[-+]?(?:[0-9]+(?:[.,][0-9]+)?|[.,][0-9]+)");
    private static final BigDecimal MIN_Y = BigDecimal.valueOf(-5);
    private static final BigDecimal MAX_Y = BigDecimal.valueOf(3);
    private static final BigDecimal GRAPH_LIMIT = new BigDecimal("6.25");

    public static Point validate(Map<String, String[]> parameters, boolean graph) {
        String xText = singleParameter(parameters, "x");
        String yText = singleParameter(parameters, "y");
        String rText = singleParameter(parameters, "r");

        if (!RADII.contains(rText)) {
            throw new IllegalArgumentException("Выберите R от 1 до 5");
        }
        if (!graph && !FORM_X.contains(xText)) {
            throw new IllegalArgumentException("Выберите X из списка");
        }

        BigDecimal x = decimal(xText, "X");
        BigDecimal y = decimal(yText, "Y");
        BigDecimal r = new BigDecimal(rText);

        if (graph) {
            if (x.abs().compareTo(GRAPH_LIMIT) > 0 || y.abs().compareTo(GRAPH_LIMIT) > 0) {
                throw new IllegalArgumentException("Точка находится за пределами графика");
            }
        } else if (y.compareTo(MIN_Y) <= 0 || y.compareTo(MAX_Y) >= 0) {
            throw new IllegalArgumentException("Y должен быть между -5 и 3, не включая границы");
        }

        return new Point(x, y, r);
    }

    private static String singleParameter(Map<String, String[]> parameters, String name) {
        String[] values = parameters.get(name);
        if (values == null || values.length != 1) {
            throw new IllegalArgumentException("Передайте X, Y и R по одному разу");
        }
        return values[0].strip();
    }

    private static BigDecimal decimal(String value, String label) {
        if (value.length() > 15 || !DECIMAL.matcher(value).matches()) {
            throw new IllegalArgumentException(label + " должен быть десятичным числом длиной до 15 символов");
        }
        return new BigDecimal(value.replace(',', '.'));
    }
}
