package lab.pages;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.*;
import org.openqa.selenium.support.*;
import org.openqa.selenium.support.ui.*;

public final class HeaderComponent {
    @FindBy(className = "app_logo") private WebElement logo;
    @FindBy(className = "shopping_cart_link") private WebElement cart;
    @FindBy(id = "react-burger-menu-btn") private WebElement menu;
    @FindBy(id = "logout_sidebar_link") private WebElement exit;
    @FindBy(className = "shopping_cart_badge") private List<WebElement> badge;
    private final WebDriver driver;
    private final WebDriverWait wait;

    HeaderComponent(WebDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }

    public CartPage goToCart() {
        int expected = count();
        wait.until(ExpectedConditions.elementToBeClickable(cart)).click();
        wait.until(ExpectedConditions.urlContains("/cart.html"));
        return PageManager.getInstance(driver).getCartPage().awaitItems(expected);
    }

    public boolean isLogoDisplayed() {
        return logo.isDisplayed();
    }

    public int count() {
        return badge.isEmpty() ? 0 : Integer.parseInt(badge.get(0).getText());
    }

    public void openMenu() {
        menu.click();
        wait.until(ExpectedConditions.elementToBeClickable(exit));
    }

    public LoginPage logout() {
        openMenu();
        exit.click();
        return PageManager.getInstance(driver).getLoginPage();
    }
}
