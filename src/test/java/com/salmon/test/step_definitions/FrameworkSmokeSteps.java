package com.salmon.test.step_definitions;

import com.salmon.test.framework.helpers.LoadProperties;
import com.salmon.test.framework.helpers.WebDriverHelper;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertNotNull;

public class FrameworkSmokeSteps {

    @Given("the framework can load browser configuration")
    public void frameworkCanLoadBrowserConfiguration() {
        assertNotNull(LoadProperties.getProperty("browser", null));
    }

    @Then("a browser is not started until a GUI scenario requests one")
    public void browserIsStartedOnlyForGuiScenarios() {
        assertFalse(WebDriverHelper.hasWebDriver());
    }
}
