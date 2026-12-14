package lab.pages;

import java.util.List;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;

public final class CartPage extends StorePage {
    @FindBy(className = "cart_item") private List<WebElement> rows;
    @FindBy(id = "checkout") private WebElement checkout;
    @FindBy(id = "continue-shopping") private WebElement back;

    CartPage(WebDriver driver) {
        super(driver);
    }

    CartPage awaitItems(int expected) {
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.visibilityOf(checkout));
        wait.until(d -> rows.size() == expected);
        return this;
    }

    @Override
    public boolean isPageLoaded() {
        return visible(checkout);
    }

    public List<String> getCartItemNames() {
        waitForElementVisible(By.className("cart_list"));
        return rows.stream().map(Item::new).map(Item::name).toList();
    }

    public void removeItem(String itemName) {
        clickElement(Item.named(rows, itemName).button("remove"));
        wait.until(d -> !getCartItemNames().contains(itemName));
    }

    public CheckoutPage proceedToCheckout() {
        clickElement(checkout);
        return pages().getCheckoutPage();
    }

    public InventoryPage continueShopping() {
        clickElement(back);
        return pages().getInventoryPage().awaitCatalog(10);
    }
}
