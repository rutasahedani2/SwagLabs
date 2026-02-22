package runner;

import org.junit.platform.suite.api.*;


@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")     // scans features/ folder on classpath
@ConfigurationParameter(
    key = "cucumber.glue",
    value = "steps,support"              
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
}
