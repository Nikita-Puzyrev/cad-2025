package ru.bsuedu.cad.lab;

import java.net.URI;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public final class HTMLTableRenderer {
    private static final DateTimeFormatter DATE = DateTimeFormatter.ISO_LOCAL_DATE.withZone(ZoneOffset.UTC);

    private final ProductProvider provider;
    public HTMLTableRenderer(ProductProvider provider) {
        this.provider = provider;
    }

    public String renderPage() {
        return page(provider.getProducts());
    }

    private static String page(List<Product> products) {
        var html = new StringBuilder("""
                <!DOCTYPE html>
                <html lang="ru">
                <head>
                  <meta charset="utf-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                  <title>Каталог зоотоваров</title>
                  <style>
                    :root { color-scheme: light; font: 15px/1.5 system-ui, sans-serif; color: #182b26; background: #f2f5ef; }
                    body { margin: 0; }
                    main { max-width: 1280px; margin: 0 auto; padding: clamp(20px, 5vw, 76px) clamp(16px, 4vw, 50px); }
                    h1 { margin: 0; font-size: clamp(28px, 4vw, 52px); font-weight: 700; line-height: 1.1; letter-spacing: -.04em; }
                    p { margin: .65rem 0 1.5rem; color: #435b52; }
                    .table-wrap { overflow-x: auto; border: 1px solid #cddbd2; border-radius: 12px; background: #fff; }
                    .table-wrap:focus-visible { outline: 2px solid #23614f; outline-offset: 3px; }
                    table { border-collapse: collapse; min-width: 1020px; width: 100%%; }
                    th, td { text-align: left; padding: .82rem .9rem; vertical-align: top; }
                    th { background: #1c4538; color: #fff; white-space: nowrap; font-weight: 600; }
                    td { border-bottom: 1px solid #e0e9e3; }
                    tr:last-child td { border-bottom: 0; }
                    tbody tr:nth-child(even) { background: #f7faf6; }
                    td:nth-child(2) { min-width: 12rem; font-weight: 600; }
                    td:nth-child(3) { min-width: 14rem; white-space: pre-line; }
                    td:nth-child(n+8) { white-space: nowrap; }
                    .number { text-align: right; font-variant-numeric: tabular-nums; }
                    a { color: #20604d; text-underline-offset: 3px; }
                  </style>
                </head>
                <body>
                <main>
                  <h1 id="catalog-title">Каталог зоотоваров</h1>
                  <p>Всего товаров: %d</p>
                  <div class="table-wrap" role="region" aria-labelledby="catalog-title" tabindex="0">
                    <table>
                      <thead><tr>
                        <th scope="col" class="number">ID</th>
                        <th scope="col">Название</th>
                        <th scope="col">Описание</th>
                        <th scope="col" class="number">Категория</th>
                        <th scope="col" class="number">Цена</th>
                        <th scope="col" class="number">Остаток</th>
                        <th scope="col">Изображение</th>
                        <th scope="col">Создан</th>
                        <th scope="col">Обновлён</th>
                      </tr></thead>
                      <tbody>
                """.formatted(products.size()));
        for (Product product : products) {
            html.append("        <tr>\n")
                    .append(number(product.productId()))
                    .append(cell(product.name()))
                    .append(cell(product.description()))
                    .append(number(product.categoryId()))
                    .append(number(product.price().toPlainString()))
                    .append(number(product.stockQuantity()))
                    .append("          <td>").append(imageLink(product.imageUrl())).append("</td>\n")
                    .append(cell(DATE.format(product.createdAt().toInstant())))
                    .append(cell(DATE.format(product.updatedAt().toInstant())))
                    .append("        </tr>\n");
        }
        return html.append("""
                      </tbody>
                    </table>
                  </div>
                </main>
                </body>
                </html>
                """).toString();
    }

    private static String imageLink(String value) {
        String escaped = escape(value);
        try {
            URI uri = URI.create(value);
            if (uri.getHost() != null && ("https".equalsIgnoreCase(uri.getScheme())
                    || "http".equalsIgnoreCase(uri.getScheme()))) {
                return "<a href=\"" + escaped + "\" title=\"" + escaped + "\">Открыть</a>";
            }
        } catch (IllegalArgumentException ignored) {
            // Show a malformed URL as text so the rest of the row still renders.
        }
        return escaped;
    }

    private static String cell(String value) {
        return "          <td>" + escape(value) + "</td>\n";
    }

    private static String number(Object value) {
        return "          <td class=\"number\">" + escape(value.toString()) + "</td>\n";
    }

    private static String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
