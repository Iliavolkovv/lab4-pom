package lab;

import java.io.IOException;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class ShopTest extends BaseTest {
    private final AtomicInteger attempts = new AtomicInteger();

    @Test(groups = {"smoke", "regression"}, priority = 1, retryAnalyzer = Retry.class)
    public void signIn() {
        assertTrue(pages().getLoginPage().isPageLoaded());
        var catalog = login();
        assertSame(catalog, pages().getInventoryPage());
        assertTrue(catalog.header.isLogoDisplayed());
        assertEquals(catalog.getPageTitle(), "Swag Labs");
        String mode = System.getProperty("demo", "off");
        boolean inject = mode.equals("fail") || (mode.equals("retry") && attempts.getAndIncrement() == 0);
        assertEquals(catalog.heading(), inject ? "Broken title" : "Products");
    }

    @Test(groups = {"smoke", "regression"}, priority = 2, retryAnalyzer = Retry.class)
    public void addBackpack() throws IOException {
        var cart = cartWithBag();
        assertTrue(cart.isPageLoaded());
        assertEquals(cart.getCartItemNames(), List.of(BAG));
        assertEquals(cart.header.count(), 1);
        snapshot("cart");
        assertTrue(cart.continueShopping().isPageLoaded());
    }

    @Test(groups = "regression", priority = 3, retryAnalyzer = Retry.class)
    public void removeBackpack() {
        var cart = cartWithBag();
        cart.removeItem(BAG);
        assertTrue(cart.getCartItemNames().isEmpty());
        assertEquals(cart.header.count(), 0);
    }

    @Test(groups = "regression", priority = 4, retryAnalyzer = Retry.class)
    public void sortByPrice() throws IOException {
        var catalog = login();
        var prices = catalog.getItemPrices();
        assertTrue(prices.size() >= 3);
        assertEquals(catalog.names().size(), prices.size());
        catalog.sortByPriceLowToHigh();
        assertEquals(catalog.getItemPrices(), prices.stream().sorted().toList());
        catalog.sortByPriceHighToLow();
        assertEquals(catalog.getItemPrices(), prices.stream().sorted(Comparator.reverseOrder()).toList());
        snapshot("sorted");
    }

    @Test(groups = "regression", priority = 5, retryAnalyzer = Retry.class)
    public void logout() {
        assertTrue(login().header.logout().isPageLoaded());
    }

    @Test(groups = "regression", priority = 6, dataProvider = "accounts",
            dataProviderClass = Users.class, retryAnalyzer = Retry.class)
    public void accountLogin(String user, int timeout, String expected) throws IOException {
        var page = pages().getLoginPage();
        if ("locked".equals(expected)) {
            page.submitCredentials(user, PASSWORD);
            assertTrue(page.isErrorDisplayed());
            assertEquals(page.getErrorMessage(), "Epic sadface: Sorry, this user has been locked out.");
            assertTrue(page.isPageLoaded());
            snapshot("locked");
            return;
        }
        var catalog = page.login(user, PASSWORD, timeout);
        assertTrue(catalog.isPageLoaded());
        if ("images".equals(expected)) {
            var images = catalog.imageSources();
            assertTrue(images.size() > 1);
            assertEquals(images.stream().distinct().count(), 1L);
        }
    }
}
