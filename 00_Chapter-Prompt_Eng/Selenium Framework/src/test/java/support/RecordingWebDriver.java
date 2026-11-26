package support;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

public final class RecordingWebDriver {
    private final List<String> typedValues = new ArrayList<>();
    private String text = "  sample text  ";
    private String currentUrl = "https://example.test/";
    private boolean displayed = true;
    private boolean selected;
    private boolean interceptClicks;
    private int clearCount;
    private int clickCount;

    public WebDriver create() {
        WebElement element = (WebElement) Proxy.newProxyInstance(
                WebElement.class.getClassLoader(),
                new Class<?>[] {WebElement.class},
                (proxy, method, arguments) -> switch (method.getName()) {
                    case "isDisplayed", "isEnabled" -> displayed;
                    case "isSelected" -> selected;
                    case "getText" -> text;
                    case "clear" -> {
                        clearCount++;
                        yield null;
                    }
                    case "sendKeys" -> {
                        if (arguments != null && arguments.length > 0) {
                            typedValues.add(String.join("", (CharSequence[]) arguments[0]));
                        }
                        yield null;
                    }
                    case "click" -> {
                        if (interceptClicks) {
                            throw new org.openqa.selenium.ElementClickInterceptedException("intercepted");
                        }
                        clickCount++;
                        selected = !selected;
                        yield null;
                    }
                    case "toString" -> "RecordingWebElement";
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == arguments[0];
                    default -> defaultValue(method.getReturnType());
                });

        return (WebDriver) Proxy.newProxyInstance(
                WebDriver.class.getClassLoader(),
                new Class<?>[] {WebDriver.class},
                (proxy, method, arguments) -> switch (method.getName()) {
                    case "findElement" -> element;
                    case "getCurrentUrl" -> currentUrl;
                    case "toString" -> "RecordingWebDriver";
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == arguments[0];
                    default -> defaultValue(method.getReturnType());
                });
    }

    public List<String> typedValues() {
        return typedValues;
    }

    public boolean selected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public void setInterceptClicks(boolean interceptClicks) {
        this.interceptClicks = interceptClicks;
    }

    public int clearCount() {
        return clearCount;
    }

    public int clickCount() {
        return clickCount;
    }

    public void setText(String text) {
        this.text = text;
    }

    public void setCurrentUrl(String currentUrl) {
        this.currentUrl = currentUrl;
    }

    public void setDisplayed(boolean displayed) {
        this.displayed = displayed;
    }

    private static Object defaultValue(Class<?> returnType) {
        if (!returnType.isPrimitive() || returnType == void.class) {
            return null;
        }
        if (returnType == boolean.class) {
            return false;
        }
        if (returnType == char.class) {
            return '\0';
        }
        return 0;
    }
}