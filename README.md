# Fake Store Backend

A Spring Boot REST API for managing products. It supports CRUD, paging, input validation, consistent error responses and importing products from FakeStore.

## What was built

Java 21, Spring Boot 4.2.1, Spring Data JPA, Bean Validation and file-backed H2 power the API.

## Request flow
![Fake Store API request flow](api-request-flow.png)

`Client -> ProductController -> validation -> ProductService -> ProductRepository -> H2 -> response`

The controller routes requests. POST and PUT validate ProductInput; the service applies the operation and the repository reads or writes H2. Errors go to ApiExceptionHandler.

## API calls and results

Base URL: `http://localhost:8080`. All paths below start with `/api/products`.

| Request | What happens and result |
| --- | --- |
| `GET /api/products?page=0&size=10` | Reads a page sorted by local ID; 200 with content and page metadata. |
| `GET /api/products/{id}` | Finds one product; 200 with product JSON, or 404 if absent. |
| `POST /api/products` | Validates the JSON and saves a new product; 201 with product JSON and a Location header. |
| `PUT /api/products/{id}` | Validates the JSON and replaces the fields of an existing product; 200 with product JSON, or 404 if absent. |
| `DELETE /api/products/{id}` | Deletes an existing product; 204 with no body, or 404 if absent. |
| `POST /api/products/import` | Fetches FakeStore products and creates or updates them by external ID; 200 with the processed count. |

## Import flow

`Client -> POST /api/products/import -> FakeStore API -> map products -> upsert by fakeStoreId -> H2 -> count`

Each external product is matched by its FakeStore ID. Re-importing updates matched records rather than creating another copy. The response is `{"imported": n}`, where n is the number processed, not necessarily the number newly created.

## Example create and read

Send `POST /api/products` with `Content-Type: application/json` and this body:

```json
{"title":"Notebook","price":29.99,"description":"A notebook","category":"stationery","image":"https://example.com/notebook.jpg","rating":{"rate":4.5,"count":12}}
```

On success the API returns 201 and the saved product with its generated local `id`. Use that ID in `GET /api/products/{id}` to get the same product, or in PUT and DELETE. IDs depend on existing data.

## Validation and errors

`Invalid request -> validation failure -> ApiExceptionHandler -> 400 error JSON`

Title must be nonblank (at most 200 characters); price must be at least 0.01 with at most two decimal places. Rating is required: rate is 0 to 5 and count is nonnegative. Description, category and image have length limits.

Pages start at 0; size must be 1 to 100. Invalid paging or product input gives 400; a missing product gives 404; an upstream import failure gives 502; unexpected errors give 500. Error JSON includes status, message and field details when applicable.

## Run and try it

With Java 21 and Maven installed, run `mvn spring-boot:run` from the project root. The API listens on `http://localhost:8080`. The file-backed H2 database retains data across restarts.

Import `FakeStore.postman_collection.json` into Postman, set `baseUrl` to `http://localhost:8080`, and run the requests. Use a returned local ID for the ID-specific calls.

Run `mvn test` to execute the HTTP integration test for CRUD, pagination, validation and missing products.
