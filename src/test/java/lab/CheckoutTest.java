package lab;

import java.util.Comparator;
import java.util.List;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class CheckoutTest extends BaseTest {
    @Test(groups = "regression", priority = 7, retryAnalyzer = Retry.class)
    public void sortNamesDescending() {
        var catalog = login();
        var names = catalog.names();
        assertTrue(names.size() > 1);
        catalog.sortNamesDescending();
        assertEquals(catalog.names(), names.stream().sorted(Comparator.reverseOrder()).toList());
    }

    @Test(groups = "regression", priority = 8, retryAnalyzer = Retry.class)
    public void checkout() {
        var order = cartWithBag().proceedToCheckout();
        assertTrue(order.isPageLoaded());
        order.fillCheckoutInfo("Test", "Buyer", "12345");
        assertEquals(order.orderItems(), List.of(BAG));
        order.submitOrder();
        assertEquals(order.getOrderConfirmationMessage(), "Thank you for your order!");
        assertEquals(order.header.count(), 0);
    }
}
