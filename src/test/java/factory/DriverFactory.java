package factory;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import java.time.Duration;
import java.util.Objects;
import java.util.Properties;
public class DriverFactory {
    private static final ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();
    private static Properties props;
    public static void setProps(Properties properties) {
        props = properties;
    }
    public static void initDriver() {
        if (Objects.nonNull(getDriver())) return;
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        String headlessProp = System.getProperty("headless", props != null ? props.getProperty("headless", "false") : "true");
        boolean headless = Boolean.parseBoolean(headlessProp);
        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--disable-gpu");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--window-size=1920,1080");
        }

        WebDriver driver = new ChromeDriver(options);
        if (!headless) {
            driver.manage().window().maximize();
        }

        int implicitSecs = Integer.parseInt(props.getProperty("implicit.wait.seconds", "10"));
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitSecs));

        tlDriver.set(driver);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                WebDriver d = tlDriver.get();
                if (d != null) { d.quit(); tlDriver.remove(); }
            } catch (Exception ignored) {}
        }));
    }
    public static WebDriver getDriver() { return tlDriver.get(); }
    public static void quitDriver() {
        WebDriver d = tlDriver.get();
        if (d != null) { d.quit(); tlDriver.remove(); }
    }
}
