package ru.bsuedu.cad.lab;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component
public final class ResourceFileReader implements Reader, InitializingBean {
    private final Resource resource;

    public ResourceFileReader(@Value("#{@environment.getRequiredProperty('products.csv')}") String filename) {
        this.resource = new ClassPathResource(filename);
    }

    @Override
    public void afterPropertiesSet() {
        if (!resource.isReadable()) {
            throw new IllegalStateException("CSV-ресурс недоступен: " + resource.getDescription());
        }
        System.out.println("ResourceFileReader инициализирован: "
                + OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
    }

    @Override
    public String read() {
        try (var stream = resource.getInputStream()) {
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException("Не удалось прочитать " + resource.getDescription(), exception);
        }
    }
}
