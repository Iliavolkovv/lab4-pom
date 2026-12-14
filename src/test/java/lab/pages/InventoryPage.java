package lab.pages;

import java.net.URI;
import java.time.Duration;
import java.util.List;
import lab.service.IProductService;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.*;

public class InventoryPage extends StorePage implements IProductService {
    @FindBy(className = "inventory_item") protected List<WebElement> cards;
    @FindBy(className = "product_sort_container") private WebElement sort;
    @FindBy(className = "title") private WebElement heading;
    @FindBy(css = ".inventory_item_img img") private List<WebElement> images;
    @FindBy(css = "[data-test='social-x']") private WebElement social;

    InventoryPage(WebDriver driver) {
        super(driver);
    }

    InventoryPage awaitCatalog(int seconds) {
        new WebDriverWait(driver, Duration.ofSeconds(seconds)).until(d -> isPageLoaded());
        return this;
    }

    @Override
    public boolean isPageLoaded() {
        return driver.getCurrentUrl().endsWith("/inventory.html")
                && !cards.isEmpty() && cards.get(0).isDisplayed();
    }

    public void reload() {
        driver.navigate().refresh();
        awaitCatalog(10);
    }

    public String heading() {
        return heading.getText();
    }

    protected void activate(WebElement button) {
        clickElement(button);
    }

    public void addItemToCart(String itemName) {
        int before = header.count();
        activate(Item.named(cards, itemName).button("add-to-cart"));
        wait.until(d -> header.count() == before + 1);
    }

    @Override
    public void addToCart(String productName) {
        addItemToCart(productName);
    }

    @Override
    public List<String> getCartItems() {
        CartPage cart = header.goToCart();
        var result = cart.getCartItemNames();
        cart.continueShopping();
        return result;
    }

    @Override
    public double getProductPrice(String productName) {
        return Item.named(cards, productName).price();
    }

    public List<Double> getItemPrices() {
        return cards.stream().map(Item::new).map(Item::price).toList();
    }

    public List<String> names() {
        return cards.stream().map(Item::new).map(Item::name).toList();
    }

    public String getFirstItemName() {
        return new Item(cards.get(0)).name();
    }

    public List<String> imageSources() {
        return images.stream().map(img -> img.getDomProperty("src")).toList();
    }

    public void sortByPriceHighToLow() {
        new Select(sort).selectByValue("hilo");
    }

    public void sortByPriceLowToHigh() {
        new Select(sort).selectByValue("lohi");
    }

    public void sortNamesDescending() {
        new Select(sort).selectByValue("za");
    }

    public void inspectFirstItem() {
        WebElement button = new Item(cards.get(0)).button("add-to-cart");
        new Actions(driver).moveToElement(images.get(0)).contextClick(button).sendKeys(Keys.ESCAPE).perform();
    }

    public String socialHost() {
        String original = driver.getWindowHandle();
        var previous = driver.getWindowHandles();
        social.click();
        wait.until(ExpectedConditions.numberOfWindowsToBe(previous.size() + 1));
        String tab = driver.getWindowHandles().stream().filter(h -> !previous.contains(h)).findFirst().orElseThrow();
        driver.switchTo().window(tab);
        try {
            return wait.until(d -> URI.create(d.getCurrentUrl()).getHost());
        } finally {
            driver.close();
            driver.switchTo().window(original);
        }
    }
}
