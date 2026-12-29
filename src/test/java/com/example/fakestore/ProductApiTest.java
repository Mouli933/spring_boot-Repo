package com.example.fakestore;
import static org.junit.jupiter.api.Assertions.*;
import java.net.URI;
import java.net.http.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT, properties={"spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1", "spring.jpa.hibernate.ddl-auto=create-drop"})
class ProductApiTest {
    @LocalServerPort int port;
    private final HttpClient client = HttpClient.newHttpClient();
    private URI url(String path) { return URI.create("http://localhost:" + port + path); }
    private HttpResponse<String> call(String method, URI uri, String body) throws Exception {
        var request = HttpRequest.newBuilder(uri).header("Content-Type", "application/json").method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body)).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
    @Test void crudPaginationAndValidation() throws Exception {
        String valid = "{\"title\":\"Test\",\"price\":12.50,\"description\":\"Example\",\"category\":\"demo\",\"image\":\"https://example.test/image.png\",\"rating\":{\"rate\":4.2,\"count\":3}}";
        URI base = url("/api/products");
        var created = call("POST", base, valid);
        assertEquals(201, created.statusCode());
        URI item = base.resolve(created.headers().firstValue("Location").orElseThrow());
        assertEquals(200, call("GET", item, null).statusCode());
        assertEquals(200, call("PUT", item, valid.replace("Test", "Updated")).statusCode());
        assertTrue(call("GET", item, null).body().contains("Updated"));
        var page = call("GET", url("/api/products?page=0&size=1"), null);
        assertEquals(200, page.statusCode());
        assertTrue(page.body().contains("content"));
        assertEquals(400, call("GET", url("/api/products?size=0"), null).statusCode());
        assertEquals(400, call("POST", base, "{}").statusCode());
        assertEquals(204, call("DELETE", item, null).statusCode());
        assertEquals(404, call("GET", item, null).statusCode());
    }
}
