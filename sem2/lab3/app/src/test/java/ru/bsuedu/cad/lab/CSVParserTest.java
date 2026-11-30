package ru.bsuedu.cad.lab;

import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CSVParserTest {
    private static final String HEADER = "product_id,name,description,category_id,price,"
            + "stock_quantity,image_url,created_at,updated_at";

    @Test
    void handlesQuotedCommasNewlinesAndLiteralQuotesInTheCourseCsvDialect() {
        String input = "\uFEFF" + HEADER + "\r\n"
                + "2,Игрушка для кошек \"Мышка\",\"Мягкая, с надписью \"\"Мышка\"\"\r\nОписание\","
                + "3,300.50,200,,2025-01-16,2025-02-01";

        var products = new CSVParser().parse(input);
        assertEquals(1, products.size());
        var product = products.get(0);
        assertEquals("Игрушка для кошек \"Мышка\"", product.name());
        assertEquals("Мягкая, с надписью \"Мышка\"\r\nОписание", product.description());
        assertEquals(new BigDecimal("300.50"), product.price());
        assertEquals("", product.imageUrl());
        assertEquals(Instant.parse("2025-01-16T00:00:00Z"), product.createdAt().toInstant());
    }

    @Test
    void reportsTheRecordNumberForMalformedCsv() {
        var parser = new CSVParser();
        var malformed = assertThrows(IllegalArgumentException.class,
                () -> parser.parse(HEADER + "\n2,\"незакрытое поле"));
        assertTrue(malformed.getMessage().contains("Запись CSV 2"));

        var missing = assertThrows(IllegalArgumentException.class,
                () -> parser.parse(HEADER + "\n2,Товар"));
        assertTrue(missing.getMessage().contains("получено 2"));
    }

    @Test
    void acceptsAnEmptyCatalogWithAHeader() {
        assertTrue(new CSVParser().parse(HEADER + "\n\n").isEmpty());
    }
}
