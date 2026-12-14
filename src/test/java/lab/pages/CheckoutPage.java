package lab.pages;

import java.util.List;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

public final class CheckoutPage extends StorePage {
    @FindBy(id = "first-name") private WebElement first;
    @FindBy(id = "last-name") private WebElement last;
    @FindBy(id = "postal-code") private WebElement postal;
    @FindBy(id = "continue") private WebElement next;
    @FindBy(id = "finish") private WebElement finish;
    @FindBy(className = "cart_item") private List<WebElement> items;
    @FindBy(className = "complete-header") private WebElement confirmation;

    CheckoutPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public boolean isPageLoaded() {
        return visible(first);
    }

    public void fillCheckoutInfo(String firstName, String lastName, String zip) {
        typeText(first, firstName);
        typeText(last, lastName);
        typeText(postal, zip);
        clickElement(next);
        wait.until(ExpectedConditions.visibilityOf(finish));
    }

    public List<String> orderItems() {
        return items.stream().map(Item::new).map(Item::name).toList();
    }

    public void submitOrder() {
        clickElement(finish);
    }

    public String getOrderConfirmationMessage() {
        return wait.until(ExpectedConditions.visibilityOf(confirmation)).getText();
    }
}
