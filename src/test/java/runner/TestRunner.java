package runner;

import org.junit.platform.suite.api.*;


@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")     // scans features/ folder on classpath
@ConfigurationParameter(
    key = "cucumber.glue",
    value = "steps,support"              // where step defs and hooks live
)
@ConfigurationParameter(
    key = "cucumber.plugin",
    value = "pretty," +
            "html:target/cucumber-reports/cucumber.html," +
            "json:target/cucumber-reports/cucumber.json"
)
@ConfigurationParameter(
    key = "cucumber.publish.quiet",
    value = "true"
)
public class TestRunner {
    // JUnit 5 Suite - no body needed
}
