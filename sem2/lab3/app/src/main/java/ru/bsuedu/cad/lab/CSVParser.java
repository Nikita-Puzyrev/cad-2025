package ru.bsuedu.cad.lab;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public final class CSVParser implements Parser {
    private static final List<String> HEADER = List.of(
            "product_id", "name", "description", "category_id", "price",
            "stock_quantity", "image_url", "created_at", "updated_at");

    // Only a quote at the start opens a quoted field. The supplied CSV has
    // literal quotes in the middle of an unquoted product name.
    private static final Pattern FIELD = Pattern.compile(
            "(?:\"((?:\"\"|[^\"])*+)\"|((?:[^\",\\r\\n][^,\\r\\n]*+)?))(,|\\r\\n|\\n|\\r|\\z)");

    @Override
    public List<Product> parse(String content) {
        List<Product> products = new ArrayList<>();
        List<String> row = new ArrayList<>();
        boolean hasHeader = false;
        boolean afterComma = false;
        int record = 1;
        int offset = content.startsWith("\uFEFF") ? 1 : 0;
        var matcher = FIELD.matcher(content);
        while (offset < content.length() || afterComma) {
            if (!matcher.region(offset, content.length()).lookingAt()) {
                throw invalid(record, "некорректное поле в кавычках");
            }
            String quoted = matcher.group(1);
            if (row.isEmpty() && "".equals(matcher.group(2)) && !",".equals(matcher.group(3))) {
                offset = matcher.end();
                record++;
                continue;
            }
            row.add(quoted == null ? matcher.group(2) : quoted.replace("\"\"", "\""));
            offset = matcher.end();
            afterComma = ",".equals(matcher.group(3));
            if (afterComma) {
                continue;
            }
            if (!hasHeader) {
                if (!HEADER.equals(row)) {
                    throw invalid(record, "неожиданный заголовок файла");
                }
                hasHeader = true;
            } else {
                products.add(toProduct(row, record));
            }
            row.clear();
            record++;
        }
        if (!hasHeader) {
            throw invalid(1, "отсутствует заголовок файла");
        }
        return List.copyOf(products);
    }

    private Product toProduct(List<String> row, int record) {
        if (row.size() != HEADER.size()) {
            throw invalid(record, "ожидалось " + HEADER.size() + " полей, получено " + row.size());
        }
        try {
            return new Product(Long.parseLong(row.get(0).strip()), row.get(1), row.get(2),
                    Integer.parseInt(row.get(3).strip()), new BigDecimal(row.get(4).strip()),
                    Integer.parseInt(row.get(5).strip()), row.get(6), date(row.get(7)), date(row.get(8)));
        } catch (NumberFormatException | DateTimeParseException exception) {
            throw new IllegalArgumentException("Запись CSV " + record + ": неверное число или дата", exception);
        }
    }

    private static Date date(String value) {
        return Date.from(LocalDate.parse(value.strip()).atStartOfDay(ZoneOffset.UTC).toInstant());
    }

    private static IllegalArgumentException invalid(int record, String reason) {
        return new IllegalArgumentException("Запись CSV " + record + ": " + reason);
    }
}
