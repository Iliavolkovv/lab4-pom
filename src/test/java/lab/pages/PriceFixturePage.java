package lab.pages;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import com.sun.net.httpserver.HttpServer;
import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeDriver;

// Isolated fixture for the DevTools exercise from lab 2.
public final class PriceFixturePage extends BasePage implements AutoCloseable {
    private final HttpServer server;
    private final ChromeDriver chrome;
    private final String origin;
    private String scriptId;

    public PriceFixturePage(ChromeDriver chrome) throws IOException {
        super(chrome);
        this.chrome = chrome;
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        origin = "http://127.0.0.1:" + server.getAddress().getPort();
        server.createContext("/", exchange -> {
            boolean api = exchange.getRequestURI().getPath().equals("/api/products");
            String html = """
                    <main id="product"></main>
                    <script>fetch('/api/products').then(r=>r.json()).then(data=>{
                      document.querySelector('#product').textContent='Backpack $'+data.price.toFixed(2);
                    });</script>
                    """;
            byte[] data = (api ? "{\"price\":29.99}" : html).getBytes(StandardCharsets.UTF_8);
            try (exchange) {
                exchange.getResponseHeaders().set("Content-Type", api ? "application/json" : "text/html");
                exchange.sendResponseHeaders(200, data.length);
                exchange.getResponseBody().write(data);
            }
        });
        server.start();
    }

    public void open() {
        driver.get(origin);
    }

    @Override
    public boolean isPageLoaded() {
        return !priceLabel().isBlank();
    }

    public String priceLabel() {
        return waitForElementVisible(By.id("product")).getText();
    }

    public void overridePrice() {
        String source = """
                if (location.origin === '%s') {
                  const original = window.fetch.bind(window);
                  window.fetch = (url, opts) => url === '/api/products'
                    ? Promise.resolve(Response.json({price:0.01})) : original(url, opts);
                }
                """.formatted(origin);
        scriptId = (String) chrome.executeCdpCommand("Page.addScriptToEvaluateOnNewDocument",
                Map.of("source", source)).get("identifier");
        driver.navigate().refresh();
    }

    @Override
    public void close() {
        server.stop(0);
        if (scriptId != null) chrome.executeCdpCommand("Page.removeScriptToEvaluateOnNewDocument",
                Map.of("identifier", scriptId));
    }
}
