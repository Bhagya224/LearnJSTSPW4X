package base;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("WebDriver cannot be null");
        }
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    protected WebElement visible(By locator) {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        } catch (TimeoutException exception) {
            throw new IllegalStateException("Element not visible: " + locator, exception);
        }
    }

    protected WebElement clickable(By locator) {
        try {
            return wait.until(ExpectedConditions.elementToBeClickable(locator));
        } catch (TimeoutException exception) {
            throw new IllegalStateException("Element not clickable: " + locator, exception);
        }
    }

    protected void click(By locator) {
        try {
            clickable(locator).click();
        } catch (ElementClickInterceptedException exception) {
            throw new IllegalStateException("Click intercepted: " + locator, exception);
        }
    }

    protected void type(By locator, String value) {
        if (value == null) {
            throw new IllegalArgumentException("Input value cannot be null");
        }
        WebElement element = visible(locator);
        element.clear();
        element.sendKeys(value);
    }

    protected String text(By locator) {
        return visible(locator).getText().trim();
    }
}
