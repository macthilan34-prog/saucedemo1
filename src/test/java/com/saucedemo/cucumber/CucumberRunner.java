package com.saucedemo.cucumber;

import io.cucumber.testng.*;
import org.testng.annotations.*;

@CucumberOptions(
    features = "src/test/resources/features",
    glue     = "com.saucedemo.cucumber",
    plugin   = {
        "pretty",
        "html:target/cucumber-report.html",
        "json:target/cucumber-report.json",
        "timeline:target/timeline"
    },
    tags    = "not @wip",
    monochrome = true
)
public class CucumberRunner extends AbstractTestNGCucumberTests {

    @BeforeClass
    public void before() {
        // Cucumber + TestNG will use Hooks for browser lifecycle
    }
}
