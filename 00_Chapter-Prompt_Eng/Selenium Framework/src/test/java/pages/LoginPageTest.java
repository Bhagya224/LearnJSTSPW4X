package pages;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;
import support.RecordingWebDriver;

public class LoginPageTest {
    @Test
    public void constructorRejectsNullDriver() {
        Assert.expectThrows(IllegalArgumentException.class, () -> new LoginPage(null));
    }

    @Test
    public void reportsLoadedWhenLoginControlsAreDisplayed() {
        LoginPage page = new LoginPage(new RecordingWebDriver().create());

        Assert.assertTrue(page.isLoaded());
    }

    @Test
    public void loginEntersCredentialsSubmitsAndReturnsCurrentUrl() {
        RecordingWebDriver recordingDriver = new RecordingWebDriver();
        recordingDriver.setCurrentUrl("https://example.test/home");
        WebDriver driver = recordingDriver.create();
        LoginPage page = new LoginPage(driver);

        String currentUrl = page.login("user", "password");

        Assert.assertEquals(recordingDriver.typedValues(), java.util.List.of("user", "password"));
        Assert.assertEquals(recordingDriver.clickCount(), 1);
        Assert.assertEquals(currentUrl, "https://example.test/home");
    }

    @Test
    public void rememberMeSelectsCheckboxWhenNotSelected() {
        RecordingWebDriver recordingDriver = new RecordingWebDriver();
        LoginPage page = new LoginPage(recordingDriver.create());

        page.setRememberMe(true);

        Assert.assertTrue(recordingDriver.selected());
        Assert.assertEquals(recordingDriver.clickCount(), 1);
    }

    @Test
    public void rememberMeDoesNotToggleAlreadySelectedCheckbox() {
        RecordingWebDriver recordingDriver = new RecordingWebDriver();
        recordingDriver.setSelected(true);
        LoginPage page = new LoginPage(recordingDriver.create());

        page.setRememberMe(true);

        Assert.assertTrue(recordingDriver.selected());
        Assert.assertEquals(recordingDriver.clickCount(), 0);
    }

    @Test
    public void exposesLoginErrorStateAndTrimmedMessage() {
        RecordingWebDriver recordingDriver = new RecordingWebDriver();
        recordingDriver.setText("  Invalid credentials  ");
        LoginPage page = new LoginPage(recordingDriver.create());

        Assert.assertTrue(page.isLoginErrorDisplayed());
        Assert.assertEquals(page.getLoginError(), "Invalid credentials");
    }
}