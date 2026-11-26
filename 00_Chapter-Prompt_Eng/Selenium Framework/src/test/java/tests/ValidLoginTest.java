package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPage;

public class ValidLoginTest extends BaseTest {
    @Test(description = "Verify valid Salesforce login")
    public void validLoginShouldAuthenticateUser() {
        LoginPage loginPage = new LoginPage(getDriver());

        try {
            Assert.assertTrue(loginPage.isLoaded(), "Salesforce login page did not load");

            String username = System.getenv("SALESFORCE_USERNAME");
            String password = System.getenv("SALESFORCE_PASSWORD");
            if (username == null || username.isBlank() || password == null || password.isBlank()) {
                throw new IllegalStateException("Set SALESFORCE_USERNAME and SALESFORCE_PASSWORD environment variables");
            }

            loginPage.enterUsername(username);
            loginPage.enterPassword(password);
            loginPage.setRememberMe(true);
            loginPage.submit();

            Assert.assertFalse(loginPage.isLoginErrorDisplayed(), "Valid login displayed an authentication error");
            Assert.assertNotEquals(loginPage.getCurrentUrl(), getProperty("base.url"),
                    "Valid login did not leave the login page");
        } catch (AssertionError | IllegalStateException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Valid login test failed unexpectedly", exception);
        }
    }
}
