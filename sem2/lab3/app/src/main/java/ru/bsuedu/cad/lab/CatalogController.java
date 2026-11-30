package ru.bsuedu.cad.lab;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/catalog")
public class CatalogController {
    private final ProductProvider products;
    private final HTMLTableRenderer renderer;

    public CatalogController(ProductProvider products, HTMLTableRenderer renderer) {
        this.products = products;
        this.renderer = renderer;
    }

    @GetMapping
    public String index(Model model, Principal user) {
        model.addAttribute("products", products.getProducts());
        model.addAttribute("username", user.getName());
        return "catalog";
    }

    @GetMapping("/html")
    public ResponseEntity<byte[]> download() {
        byte[] html = renderer.renderPage().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename("products.html").build().toString())
                .contentType(new MediaType("text", "html", StandardCharsets.UTF_8))
                .body(html);
    }
}
