package com.example.fakestore;
import java.net.URI;
import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService products;
    private final FakeStoreImporter importer;
    public ProductController(ProductService products, FakeStoreImporter importer) { this.products = products; this.importer = importer; }
    @GetMapping
    public Page<Product> list(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="10") int size) { return products.list(page, size); }
    @GetMapping("/{id}")
    public Product get(@PathVariable Long id) { return products.get(id); }
    @PostMapping
    public ResponseEntity<Product> create(@Valid @RequestBody ProductInput input) {
        Product p = products.create(input);
        return ResponseEntity.created(URI.create("/api/products/" + p.id)).body(p);
    }
    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @Valid @RequestBody ProductInput input) { return products.update(id, input); }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) { products.delete(id); return ResponseEntity.noContent().build(); }
    @PostMapping("/import")
    public Map<String, Integer> importProducts() { return Map.of("imported", importer.importProducts()); }
}
