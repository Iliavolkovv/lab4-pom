package lab;

import io.github.bonigarcia.wdm.WebDriverManager;
import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.lang.reflect.Method;
import java.util.Arrays;
import lab.pages.*;
import java.time.Instant;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.Test;
import org.testng.ITestResult;
import org.testng.annotations.*;

public abstract class BaseTest {
    private static final Properties CONFIG = new Properties();
    private static final Path SHOTS = Path.of("target", "screenshots");
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    @BeforeSuite(alwaysRun = true)
    public void configure() throws IOException {
        try (var stream = BaseTest.class.getResourceAsStream("/config.properties")) {
            CONFIG.load(stream);
        }
        Files.createDirectories(SHOTS);
        if (System.getProperty("webdriver.chrome.driver") == null) {
            WebDriverManager.chromedriver().setup();
        }
    }

    @BeforeMethod(alwaysRun = true)
    public void start(Method method) {
        boolean mobile = Arrays.asList(method.getAnnotation(Test.class).groups()).contains("mobile");
        var options = new ChromeOptions();
        options.addArguments("--window-size=1440,1000", "--incognito", "--disable-dev-shm-usage");
        if (!Boolean.getBoolean("headed")) options.addArguments("--headless=new");
        options.setExperimentalOption("prefs", Map.of("credentials_enable_service", false,
                "profile.password_manager_enabled", false));
        if (mobile) {
            // iPhone 12 viewport in CSS pixels. Avoid dependence on Chrome's named device list.
            options.setExperimentalOption("mobileEmulation", Map.of(
                    "deviceMetrics", Map.of("width", 390, "height", 844, "pixelRatio", 3, "touch", true, "mobile", true),
                    "userAgent", "Mozilla/5.0 (iPhone; CPU iPhone OS 16_0 like Mac OS X) AppleWebKit/605.1.15 Mobile/15E148 Safari/604.1"));
        }
        var browser = new ChromeDriver(options);
        PageManager.getInstance(browser, mobile);
        DRIVER.set(browser);
        System.out.printf("%s START thread=%d session=%s%n", Instant.now(),
                Thread.currentThread().getId(), browser.getSessionId());
        browser.get(CONFIG.getProperty("url"));
    }

    @AfterMethod(alwaysRun = true)
    public void finish(ITestResult result) {
        if (driver() == null) return;
        try {
            if (result.getThrowable() != null || result.getStatus() == ITestResult.FAILURE) {
                byte[] png = ((TakesScreenshot) driver()).getScreenshotAs(OutputType.BYTES);
                String name = result.getName() + "-" + UUID.randomUUID() + ".png";
                Files.write(SHOTS.resolve(name), png);
                Allure.addAttachment(name, "image/png", new ByteArrayInputStream(png), ".png");
            }
        } catch (IOException | WebDriverException e) {
            System.err.println("Screenshot failed: " + e);
        } finally {
            try {
                System.out.printf("%s STOP session=%s%n", Instant.now(), ((ChromeDriver) driver()).getSessionId());
                driver().quit();
            } finally {
                PageManager.release();
                DRIVER.remove();
            }
        }
    }

    protected WebDriver driver() {
        return DRIVER.get();
    }

    protected static final String BAG = "Sauce Labs Backpack";
    protected static final String PASSWORD = "secret_sauce";

    protected PageManager pages() {
        return PageManager.getInstance(driver());
    }

    protected InventoryPage login() {
        return pages().getLoginPage().login("standard_user", PASSWORD);
    }

    protected CartPage cartWithBag() {
        var inventory = login();
        inventory.addItemToCart(BAG);
        return inventory.header.goToCart();
    }

    protected void snapshot(String name) throws IOException {
        byte[] png = ((TakesScreenshot) driver()).getScreenshotAs(OutputType.BYTES);
        Files.write(SHOTS.resolve(name + ".png"), png);
        Allure.addAttachment(name, "image/png", new ByteArrayInputStream(png), ".png");
    }
}
