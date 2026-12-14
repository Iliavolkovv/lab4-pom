package lab;

import java.io.IOException;
import java.util.List;
import lab.service.*;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class IntegrationTest extends BaseTest {
    @Test(groups = {"regression", "api"})
    public void sharedBasket() throws IOException {
        IProductService ui = login();
        try (CartBridge bridge = new CartBridge(driver())) {
            IProductService api = new ProductAPIService(bridge.url());
            assertEquals(api.getProductPrice(BAG), 29.99, 0.001);
            assertEquals(ui.getProductPrice(BAG), api.getProductPrice(BAG), 0.001);
            assertTrue(api.getCartItems().isEmpty());
            ui.addToCart(BAG);
            assertEquals(api.getCartItems(), List.of(BAG));
            assertEquals(ui.getCartItems(), List.of(BAG));

            String light = "Sauce Labs Bike Light";
            api.addToCart(light);
            assertEquals(api.getCartItems(), List.of(BAG, light));
            pages().getInventoryPage().reload();
            assertEquals(ui.getCartItems(), List.of(BAG, light));
            var cart = pages().getInventoryPage().header.goToCart();
            cart.removeItem(BAG);
            assertEquals(api.getCartItems(), List.of(light));
        }
    }
}
