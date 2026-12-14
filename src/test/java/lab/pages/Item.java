package lab.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

record Item(WebElement root) {
    String name() {
        return root.findElement(By.className("inventory_item_name")).getText();
    }

    double price() {
        String text = root.findElement(By.className("inventory_item_price")).getText();
        return Double.parseDouble(text.replace("$", ""));
    }

    WebElement button(String action) {
        return root.findElement(By.cssSelector("button[data-test^='" + action + "']"));
    }

    static Item named(List<WebElement> rows, String name) {
        return rows.stream().map(Item::new).filter(item -> name.equals(item.name()))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Unknown item: " + name));
    }
}
