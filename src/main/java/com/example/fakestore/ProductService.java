package com.example.fakestore;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductService {
    private final ProductRepository repo;
    public ProductService(ProductRepository repo) { this.repo = repo; }
    public Page<Product> list(int page, int size) {
        if (page < 0 || size < 1 || size > 100) throw new IllegalArgumentException("page must be non-negative and size must be 1..100");
        return repo.findAll(PageRequest.of(page, size, Sort.by("id")));
    }
    public Product get(Long id) { return repo.findById(id).orElseThrow(() -> new ProductNotFoundException(id)); }
    public Product create(ProductInput input) { Product p = new Product(); apply(p, input); return repo.save(p); }
    public Product update(Long id, ProductInput input) { Product p = get(id); apply(p, input); return repo.save(p); }
    public void delete(Long id) { repo.delete(get(id)); }
    private void apply(Product p, ProductInput i) {
        p.title = i.title(); p.price = i.price(); p.description = i.description();
        p.category = i.category(); p.image = i.image();
        Product.Rating r = new Product.Rating(); r.rate = i.rating().rate(); r.count = i.rating().count(); p.rating = r;
    }
    public Product upsertExternal(Long externalId, ProductInput input) {
        Product p = repo.findByFakeStoreId(externalId).orElseGet(Product::new);
        p.fakeStoreId = externalId; apply(p, input); return repo.save(p);
    }
}
