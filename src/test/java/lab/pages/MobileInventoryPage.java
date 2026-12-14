package lab.pages;

import java.time.Duration;
import java.util.List;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.*;
import org.openqa.selenium.support.FindBy;

public final class MobileInventoryPage extends InventoryPage {
    @FindBy(css = "[data-test='inventory-item-name']") private WebElement firstName;

    MobileInventoryPage(WebDriver driver) {
        super(driver);
    }

    @Override
    public String getFirstItemName() {
        return firstName.getText();
    }

    @Override
    protected void activate(WebElement button) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'})", button);
        var finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        var tap = new Sequence(finger, 0)
                .addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.fromElement(button), 0, 0))
                .addAction(finger.createPointerDown(0)).addAction(finger.createPointerUp(0));
        ((Interactive) driver).perform(List.of(tap));
    }

    public long width() {
        return (Long) ((JavascriptExecutor) driver).executeScript("return window.innerWidth");
    }
}
