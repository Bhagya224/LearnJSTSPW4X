package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.LoginPage;

public class InvalidLoginTest extends BaseTest {
    @DataProvider(name = "invalidCredentials", parallel = true)
    public Object[][] invalidCredentials() {
        return new Object[][] {
                {"invalid.user@example.com", "WrongPassword123!"},
                {"", "Password123!"},
                {"invalid.user@example.com", ""},
                {"invalid.user@example.com", "Invalid@Password"}
        };
    }

    @Test(dataProvider = "invalidCredentials", description = "Verify invalid Salesforce login scenarios")
    public void invalidLoginShouldDisplayError(String username, String password) {
        LoginPage loginPage = new LoginPage(getDriver());

        try {
            Assert.assertTrue(loginPage.isLoaded(), "Salesforce login page did not load");
            loginPage.enterUsername(username);
            loginPage.enterPassword(password);
            loginPage.submit();

            Assert.assertTrue(loginPage.isLoginErrorDisplayed(),
                    "Invalid login did not display an authentication error");
            Assert.assertTrue(loginPage.getLoginError().length() > 0,
                    "Invalid login error message was empty");
            Assert.assertEquals(loginPage.getCurrentUrl(), getProperty("base.url"),
                    "Invalid login unexpectedly navigated away");
        } catch (AssertionError | IllegalStateException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Invalid login test failed unexpectedly", exception);
        }
    }
}
