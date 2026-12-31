package com.salmon.test.step_definitions.gui.securebank;

import com.salmon.test.framework.helpers.LoadProperties;
import com.salmon.test.page_objects.SecureBankDashboardPage;
import com.salmon.test.page_objects.SecureBankLoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

public class SecureBankSmokeSteps {
    private static final String SUSPENDED_ACCOUNT_MESSAGE =
        "Your account has been suspended. Please contact support.";

    private final SecureBankLoginPage loginPage;
    private final SecureBankDashboardPage dashboardPage;

    public SecureBankSmokeSteps(SecureBankLoginPage loginPage, SecureBankDashboardPage dashboardPage) {
        this.loginPage = loginPage;
        this.dashboardPage = dashboardPage;
    }

    @Given("I open the SecureBank sign-in page")
    public void openSignInPage() {
        loginPage.open();
    }

    @When("I sign in with the full-access demo account")
    public void signInWithFullAccessAccount() {
        loginPage.signIn(
            requiredProperty("bank.username"),
            requiredProperty("bank.password")
        );
    }

    @Then("the full-access account reaches its dashboard")
    public void fullAccessAccountReachesDashboard() {
        Assert.assertTrue(dashboardPage.isDisplayed(), "The SecureBank dashboard should be displayed.");
        Assert.assertEquals(
            dashboardPage.getSignedInUsername(),
            requiredProperty("bank.username"),
            "The authenticated username should be shown in the navigation."
        );
        Assert.assertTrue(
            dashboardPage.getWelcomeMessage().startsWith("Welcome back,"),
            "The dashboard should greet the authenticated user."
        );
    }

    @When("I sign in with the locked demo account")
    public void signInWithLockedAccount() {
        loginPage.signIn(
            requiredProperty("bank.locked.username"),
            requiredProperty("bank.password")
        );
    }

    @Then("the locked account is denied with a suspension message")
    public void lockedAccountIsDenied() {
        Assert.assertTrue(loginPage.isSignInFormDisplayed(), "The user should remain on the sign-in form.");
        Assert.assertTrue(
            loginPage.getAuthenticationAlert().contains(SUSPENDED_ACCOUNT_MESSAGE),
            "The locked account should receive the suspension message."
        );
    }

    private static String requiredProperty(String key) {
        String value = LoadProperties.getProperty(key, null);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Required configuration property is missing: " + key);
        }
        return value;
    }
}
