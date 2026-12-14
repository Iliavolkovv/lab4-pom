package lab;

import lab.pages.LazyPageFactory;
import org.openqa.selenium.*;
import org.openqa.selenium.support.*;
import org.testng.annotations.Test;
import static org.testng.Assert.*;

public class ProxyTest extends BaseTest {
    private static class Probe {
        @FindBy(id = "login-button") WebElement current;
        @CacheLookup @FindBy(id = "login-button") WebElement cached;
        @FindBy(id = "missing-lab4") WebElement absent;
    }

    @Test(groups = {"regression", "proxy"})
    public void lazyLookup() {
        assertTrue(pages().getLoginPage().isPageLoaded());
        Probe standard = new Probe();
        Probe custom = new Probe();
        PageFactory.initElements(driver(), standard);
        LazyPageFactory.initElements(driver(), custom);
        assertNotNull(custom.absent);
        expectThrows(NoSuchElementException.class, () -> custom.absent.isDisplayed());
        expectThrows(NoSuchElementException.class, () -> standard.absent.isDisplayed());
        assertTrue(standard.cached.isDisplayed());
        assertTrue(standard.current.isDisplayed());
        assertTrue(custom.current.isDisplayed());
        driver().navigate().refresh();
        assertTrue(pages().getLoginPage().isPageLoaded());
        assertTrue(custom.current.isDisplayed());
        assertTrue(standard.current.isDisplayed());
        expectThrows(StaleElementReferenceException.class, () -> standard.cached.isDisplayed());
    }
}
