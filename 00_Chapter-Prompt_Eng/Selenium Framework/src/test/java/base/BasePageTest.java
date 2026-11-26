package base;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;
import support.RecordingWebDriver;

public class BasePageTest {
    private static final By FIELD = By.id("field");

    @Test
    public void constructorRejectsNullDriver() {
        Assert.expectThrows(IllegalArgumentException.class, () -> new TestPage(null));
    }

    @Test
    public void visibleReturnsDisplayedElement() {
        RecordingWebDriver recordingDriver = new RecordingWebDriver();
        TestPage page = new TestPage(recordingDriver.create());

        Assert.assertNotNull(page.visibleElement(FIELD));
    }

    @Test
    public void clickableReturnsEnabledElement() {
        RecordingWebDriver recordingDriver = new RecordingWebDriver();
        TestPage page = new TestPage(recordingDriver.create());

        Assert.assertNotNull(page.clickableElement(FIELD));
    }

    @Test
    public void clickInvokesElementClick() {
        RecordingWebDriver recordingDriver = new RecordingWebDriver();
        TestPage page = new TestPage(recordingDriver.create());

        page.clickElement(FIELD);

        Assert.assertEquals(recordingDriver.clickCount(), 1);
    }

    @Test
    public void clickWrapsInterceptedClick() {
        RecordingWebDriver recordingDriver = new RecordingWebDriver();
        recordingDriver.setInterceptClicks(true);
        TestPage page = new TestPage(recordingDriver.create());

        IllegalStateException exception = Assert.expectThrows(
                IllegalStateException.class, () -> page.clickElement(FIELD));

        Assert.assertTrue(exception.getCause() instanceof ElementClickInterceptedException);
    }

    @Test
    public void typeClearsFieldAndSendsValue() {
        RecordingWebDriver recordingDriver = new RecordingWebDriver();
        TestPage page = new TestPage(recordingDriver.create());

        page.typeInto(FIELD, "input value");

        Assert.assertEquals(recordingDriver.clearCount(), 1);
        Assert.assertEquals(recordingDriver.typedValues(), java.util.List.of("input value"));
    }

    @Test
    public void typeRejectsNullValue() {
        RecordingWebDriver recordingDriver = new RecordingWebDriver();
        TestPage page = new TestPage(recordingDriver.create());

        Assert.expectThrows(IllegalArgumentException.class, () -> page.typeInto(FIELD, null));
    }

    @Test
    public void textTrimsElementText() {
        RecordingWebDriver recordingDriver = new RecordingWebDriver();
        TestPage page = new TestPage(recordingDriver.create());

        Assert.assertEquals(page.textFrom(FIELD), "sample text");
    }

    private static final class TestPage extends BasePage {
        private TestPage(WebDriver driver) {
            super(driver);
        }

        private WebElement visibleElement(By locator) {
            return visible(locator);
        }

        private WebElement clickableElement(By locator) {
            return clickable(locator);
        }

        private void clickElement(By locator) {
            click(locator);
        }

        private void typeInto(By locator, String value) {
            type(locator, value);
        }

        private String textFrom(By locator) {
            return text(locator);
        }
    }
}