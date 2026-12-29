package com.example.fakestore;
import java.math.BigDecimal;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class FakeStoreImporter {
    private final ProductService products;
    private final Validator validator;
    public FakeStoreImporter(ProductService products, Validator validator) { this.products = products; this.validator = validator; }
    public record Item(Long id, String title, BigDecimal price, String description, String category, String image, ProductInput.RatingInput rating) {}
    @Transactional
    public int importProducts() {
        Item[] items;
        try { items = RestClient.create("https://fakestoreapi.com").get().uri("/products").retrieve().body(Item[].class); }
        catch (RestClientException ex) { throw new UpstreamFailure("Could not fetch FakeStore products", ex); }
        if (items == null) throw new UpstreamFailure("FakeStore returned an empty response");
        for (Item item : items) {
            if (item == null || item.id() == null || item.id() < 1) throw new UpstreamFailure("Invalid FakeStore item ID");
            ProductInput input = new ProductInput(item.title(), item.price(), item.description(), item.category(), item.image(), item.rating());
            if (!validator.validate(input).isEmpty()) throw new UpstreamFailure("Invalid FakeStore item: " + item.id());
            products.upsertExternal(item.id(), input);
        }
        return items.length;
    }
}
