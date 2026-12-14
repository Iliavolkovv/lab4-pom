package lab.pages;

import org.openqa.selenium.WebDriver;

public abstract class StorePage extends BasePage {
    public final HeaderComponent header;

    StorePage(WebDriver driver) {
        super(driver);
        header = new HeaderComponent(driver);
    }
}
