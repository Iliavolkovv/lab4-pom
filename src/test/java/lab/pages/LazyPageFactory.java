package lab.pages;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.pagefactory.Annotations;

public final class LazyPageFactory {
    private LazyPageFactory() {}

    // Deliberately limited to single @FindBy elements. Never cache a DOM node.
    public static void initElements(SearchContext context, Object page) {
        for (Class<?> type = page.getClass(); type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!field.isAnnotationPresent(FindBy.class) || field.getType() != WebElement.class) continue;
                By by = new Annotations(field).buildBy();
                WebElement proxy = (WebElement) Proxy.newProxyInstance(
                        WebElement.class.getClassLoader(), new Class<?>[]{WebElement.class},
                        (self, method, args) -> {
                            if (method.getDeclaringClass() == Object.class) {
                                return switch (method.getName()) {
                                    case "toString" -> "Lazy(" + by + ")";
                                    case "equals" -> self == args[0];
                                    default -> System.identityHashCode(self);
                                };
                            }
                            try {
                                return method.invoke(context.findElement(by), args);
                            } catch (InvocationTargetException e) {
                                throw e.getCause();
                            }
                        });
                try {
                    field.setAccessible(true);
                    field.set(page, proxy);
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException(field.getName(), e);
                }
            }
        }
    }
}
