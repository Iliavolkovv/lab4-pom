package lab;

import java.io.IOException;
import java.util.List;
import lab.pages.MobileInventoryPage;
import lab.pages.PriceFixturePage;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class BrowserTest extends BaseTest {
    @Test(groups = {"regression", "mobile"}, retryAnalyzer = Retry.class)
    public void iphone12() throws IOException {
        var catalog = (MobileInventoryPage) login();
        assertEquals(catalog.width(), 390L);
        assertEquals(catalog.getFirstItemName(), BAG);
        catalog.addItemToCart(BAG);
        snapshot("iphone12");
        assertEquals(catalog.header.goToCart().getCartItemNames(), List.of(BAG));
    }

    @Test(groups = "regression", retryAnalyzer = Retry.class)
    public void mouseAndTabs() {
        var catalog = login();
        catalog.inspectFirstItem();
        assertTrue(catalog.socialHost().matches("(^|.*\\.)(twitter|x)\\.com"));
        assertTrue(catalog.isPageLoaded());
    }

    @Test(groups = {"regression", "devtools"})
    public void localPriceOverride() throws IOException {
        try (var page = new PriceFixturePage((ChromeDriver) driver())) {
            page.open();
            assertEquals(page.priceLabel(), "Backpack $29.99");
            page.overridePrice();
            assertEquals(page.priceLabel(), "Backpack $0.01");
            snapshot("mock-price");
        }
    }
}
