package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.WebElement;

public class LoginPage extends BasePage {
    @FindBy(xpath = "//input[@id='username']")
    private WebElement username;

    @FindBy(xpath = "//input[@id='password']")
    private WebElement password;

    @FindBy(xpath = "//input[@id='Login']")
    private WebElement loginButton;

    @FindBy(xpath = "//input[@id='rememberUn']")
    private WebElement rememberMe;

    @FindBy(xpath = "//div[@id='error']")
    private WebElement loginError;

    private final By usernameLocator = By.xpath("//input[@id='username']");
    private final By passwordLocator = By.xpath("//input[@id='password']");
    private final By loginButtonLocator = By.xpath("//input[@id='Login']");
    private final By rememberMeLocator = By.xpath("//input[@id='rememberUn']");
    private final By loginErrorLocator = By.xpath("//div[@id='error']");

    public LoginPage(WebDriver driver) {
        super(driver);
        PageFactory.initElements(driver, this);
    }

    public boolean isLoaded() {
        try {
            return visible(usernameLocator).isDisplayed()
                    && visible(passwordLocator).isDisplayed()
                    && visible(loginButtonLocator).isDisplayed();
        } catch (IllegalStateException exception) {
            return false;
        }
    }

    public void enterUsername(String usernameValue) {
        type(usernameLocator, usernameValue);
    }

    public void enterPassword(String passwordValue) {
        type(passwordLocator, passwordValue);
    }

    public void setRememberMe(boolean selected) {
        try {
            WebElement checkbox = visible(rememberMeLocator);
            if (checkbox.isSelected() != selected) {
                click(rememberMeLocator);
            }
        } catch (IllegalStateException exception) {
            throw new IllegalStateException("Unable to update Remember Me", exception);
        }
    }

    public void submit() {
        click(loginButtonLocator);
    }

    public String login(String usernameValue, String passwordValue) {
        enterUsername(usernameValue);
        enterPassword(passwordValue);
        submit();
        return getCurrentUrl();
    }

    public String getLoginError() {
        try {
            return text(loginErrorLocator);
        } catch (IllegalStateException exception) {
            throw new IllegalStateException("Login error was not displayed", exception);
        }
    }

    public boolean isLoginErrorDisplayed() {
        try {
            return visible(loginErrorLocator).isDisplayed();
        } catch (IllegalStateException exception) {
            return false;
        }
    }

    public String getCurrentUrl() {
        try {
            return driver.getCurrentUrl();
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to read current URL", exception);
        }
    }
}
