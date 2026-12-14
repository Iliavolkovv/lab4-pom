package lab.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.util.List;
import java.util.Map;
import static io.restassured.RestAssured.given;

public final class ProductAPIService implements IProductService {
    private static final ObjectMapper JSON = new ObjectMapper();
    private final String base;

    public ProductAPIService(String base) {
        this.base = base;
    }

    private RequestSpecification request() {
        return given().baseUri(base).accept("application/json");
    }

    private <T> T read(Response response, Class<T> type) {
        if (response.statusCode() != 200) {
            throw new IllegalStateException("HTTP " + response.statusCode() + ": " + response.asString());
        }
        try {
            return JSON.readValue(response.asString(), type);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Invalid product response", e);
        }
    }

    @Override
    public void addToCart(String productName) {
        Response result = request().contentType("application/json")
                .body(Map.of("name", productName)).post("/cart");
        read(result, String[].class);
    }

    @Override
    public List<String> getCartItems() {
        return List.of(read(request().get("/cart"), String[].class));
    }

    @Override
    public double getProductPrice(String productName) {
        return read(request().get("/products/{name}", productName), Double.class);
    }
}
