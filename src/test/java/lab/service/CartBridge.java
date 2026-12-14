package lab.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.*;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

// Local test adapter. HTTP calls and UI actions alternate, never run concurrently.
public final class CartBridge implements AutoCloseable {
    private static final ObjectMapper JSON = new ObjectMapper();
    private record Product(int id, String name, double price) {}
    private static final List<Product> CATALOG = List.of(
            new Product(0, "Sauce Labs Bike Light", 9.99),
            new Product(1, "Sauce Labs Bolt T-Shirt", 15.99),
            new Product(2, "Sauce Labs Onesie", 7.99),
            new Product(3, "Test.allTheThings() T-Shirt (Red)", 15.99),
            new Product(4, "Sauce Labs Backpack", 29.99),
            new Product(5, "Sauce Labs Fleece Jacket", 49.99));
    private final HttpServer server;
    private final JavascriptExecutor browser;
    private final String prefix = "/" + UUID.randomUUID();

    public CartBridge(WebDriver driver) throws IOException {
        browser = (JavascriptExecutor) driver;
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext(prefix + "/", this::handle);
        server.start();
    }

    public String url() {
        return "http://127.0.0.1:" + server.getAddress().getPort() + prefix;
    }

    private Product product(String name) {
        return CATALOG.stream().filter(p -> p.name().equals(name)).findFirst().orElseThrow();
    }

    private List<Integer> ids() throws IOException {
        String raw = (String) browser.executeScript("return localStorage.getItem('cart-contents') || '[]'");
        return new ArrayList<>(Arrays.asList(JSON.readValue(raw, Integer[].class)));
    }

    private void handle(HttpExchange exchange) throws IOException {
        try (exchange) {
            String path = exchange.getRequestURI().getPath().substring(prefix.length());
            String method = exchange.getRequestMethod();
            try {
                if (path.startsWith("/products/") && method.equals("GET")) {
                    reply(exchange, 200, product(path.substring("/products/".length())).price());
                } else if (path.equals("/cart") && (method.equals("GET") || method.equals("POST"))) {
                    var cart = ids();
                    if (method.equals("POST")) {
                        String name = JSON.readTree(exchange.getRequestBody()).path("name").asText();
                        int id = product(name).id();
                        if (!cart.contains(id)) cart.add(id);
                        browser.executeScript("localStorage.setItem('cart-contents', arguments[0])",
                                JSON.writeValueAsString(cart));
                    }
                    reply(exchange, 200, cart.stream().map(id -> CATALOG.stream()
                            .filter(p -> p.id() == id).findFirst().orElseThrow().name()).toList());
                } else {
                    reply(exchange, 404, "Unknown route");
                }
            } catch (NoSuchElementException e) {
                reply(exchange, 404, "Unknown product");
            } catch (RuntimeException e) {
                reply(exchange, 500, e.toString());
            }
        }
    }

    private void reply(HttpExchange exchange, int status, Object result) throws IOException {
        byte[] bytes = JSON.writeValueAsBytes(result);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
    }

    @Override
    public void close() {
        server.stop(0);
    }
}
