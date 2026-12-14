package lab.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public final class LoginPage extends BasePage {
    @FindBy(id = "user-name") private WebElement user;
    @FindBy(id = "password") private WebElement password;
    @FindBy(id = "login-button") private WebElement submit;
    @FindBy(css = "[data-test='error']") private WebElement error;

    LoginPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public boolean isPageLoaded() {
        return visible(user);
    }

    public void submitCredentials(String username, String secret) {
        typeText(user, username);
        typeText(password, secret);
        clickElement(submit);
    }

    public InventoryPage login(String username, String password) {
        return login(username, password, 10);
    }

    public InventoryPage login(String username, String password, int seconds) {
        submitCredentials(username, password);
        return pages().getInventoryPage().awaitCatalog(seconds);
    }

    public boolean isErrorDisplayed() {
        return visible(error);
    }

    public String getErrorMessage() {
        return error.getText();
    }
}
