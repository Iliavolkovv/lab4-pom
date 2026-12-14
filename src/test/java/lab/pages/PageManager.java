package lab.pages;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import org.openqa.selenium.WebDriver;

public class PageManager {
    private static final ThreadLocal<PageManager> CURRENT = new ThreadLocal<>();
    private final Map<Class<?>, BasePage> cache = new HashMap<>();
    private final WebDriver driver;

    private PageManager(WebDriver driver) {
        this.driver = driver;
    }

    public static PageManager getInstance(WebDriver driver) {
        return getInstance(driver, false);
    }

    public static PageManager getInstance(WebDriver driver, boolean mobile) {
        PageManager manager = CURRENT.get();
        if (manager == null || manager.driver != driver) {
            manager = mobile ? new MobileManager(driver) : new PageManager(driver);
            CURRENT.set(manager);
        }
        return manager;
    }

    public static void release() {
        CURRENT.remove();
    }

    private <T extends BasePage> T page(Class<T> type, Supplier<T> factory) {
        return type.cast(cache.computeIfAbsent(type, ignored -> factory.get()));
    }

    protected InventoryPage createInventory() {
        return new InventoryPage(driver);
    }

    private static final class MobileManager extends PageManager {
        private MobileManager(WebDriver driver) {
            super(driver);
        }

        @Override
        protected InventoryPage createInventory() {
            return new MobileInventoryPage(super.driver);
        }
    }

    public LoginPage getLoginPage() {
        return page(LoginPage.class, () -> new LoginPage(driver));
    }

    public InventoryPage getInventoryPage() {
        return page(InventoryPage.class, this::createInventory);
    }

    public CartPage getCartPage() {
        return page(CartPage.class, () -> new CartPage(driver));
    }

    public CheckoutPage getCheckoutPage() {
        return page(CheckoutPage.class, () -> new CheckoutPage(driver));
    }
}
