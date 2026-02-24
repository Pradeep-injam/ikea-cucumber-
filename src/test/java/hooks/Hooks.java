package hooks;
import factory.DriverFactory;
import org.testng.Assert;
import utils.ExcelManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import java.io.InputStream;
import java.util.Properties;
public class Hooks {
    private static boolean initialized = false;
    @Before(order = 0)
    public void beforeScenario() {
        try {
            if (!initialized) {
                Properties props = new Properties();
                try (InputStream in = getClass().getClassLoader().getResourceAsStream("config/config.properties")) {
                    if (in == null) throw new RuntimeException("config/config.properties not found on classpath");
                    props.load(in);
                }
                DriverFactory.setProps(props);
                ExcelManager.initialize(props);
                initialized = true;
            }
            DriverFactory.initDriver();
        } catch (Exception e) {
            Assert.fail("Failed to initialize test context: " + e.getMessage(), e);
        }
    }
    @After(order = 0)
    public void afterScenario() {
        DriverFactory.quitDriver();
    }
}
