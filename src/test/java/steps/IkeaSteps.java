package steps;
import factory.DriverFactory;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.*;
import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicReference;
import org.openqa.selenium.*;
import org.testng.Assert;
import pages.CategoryPage;
import pages.HomePage;
import pages.MegaMenuPage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public class IkeaSteps {

    private final Properties cfg;
    private final String baseUrl;
    private final int explicitWaitSecs;
    private final String containerId;
    // Keep track of the latest screenshot saved by the step (absolute path)
    private static final AtomicReference<Path> LAST_SCREENSHOT = new AtomicReference<>(null);

    public IkeaSteps() {
        cfg = new Properties();
        try (InputStream in = getClass().getClassLoader().getResourceAsStream("config/config.properties")) {
            if (in == null) throw new RuntimeException("config/config.properties not found on classpath");
            cfg.load(in);
        } catch (IOException e) { throw new RuntimeException("Failed to load config.properties", e); }
        baseUrl = cfg.getProperty("base.url", "https://www.ikea.com/in/en/");
        explicitWaitSecs = Integer.parseInt(cfg.getProperty("explicit.wait.seconds", "12"));
        containerId = cfg.getProperty("home.container.id");
    }

    @Given("I open the IKEA India site")
    public void i_open_the_ikea_india_site() { new HomePage(baseUrl, explicitWaitSecs).open(); }

    @And("I accept cookies if present")
    public void i_accept_cookies_if_present() { new HomePage(baseUrl, explicitWaitSecs).acceptCookiesIfPresent(); }

    @When("I set the postal code {string}")
    public void i_set_the_postal_code(String code) {
        HomePage home = new HomePage(baseUrl, explicitWaitSecs);
        home.clickEnterPostalCode();
        home.enterPostalCode(code);
        home.clickPostalSubmit();
    }

    @Then("I should see a non-empty toast message")
    public void i_should_see_a_non_empty_toast_message() {
        HomePage home = new HomePage(baseUrl, explicitWaitSecs);
        String msg = home.getToastMessage();
        System.out.println("[Postal] Toast: " + msg);
        Assert.assertTrue(msg != null && !msg.isBlank(), "Expected toast message to be non-empty");
    }

    @When("I open the Products mega menu")
    public void i_open_the_products_mega_menu() { new HomePage(baseUrl, explicitWaitSecs).openProductsMenu(); }

    @Then("I scrape the following mega menu categories into Excel:")
    public void i_scrape_megamenu_categories(DataTable table) {
        MegaMenuPage mm = new MegaMenuPage(explicitWaitSecs);
        List<Map<String, String>> rows = table.asMaps(String.class, String.class);
        for (Map<String, String> row : rows) {
            String buttonText = row.get("buttonText");
            String sheetName = row.get("sheetName");
            mm.clickCategoryButtonByText(buttonText);
            List<String> items = mm.readAllCategoryItemsVisible();
            Assert.assertTrue(items.size() > 0, "No items captured for category: " + buttonText);
            mm.writeItemsToSheet(sheetName, items);
        }
    }

    @When("I scrape home categories from container {string} into Excel:")
    public void i_scrape_home_categories_into_excel(String contIdFromStep, DataTable table) {
        String contId = (contIdFromStep == null || contIdFromStep.isBlank()) ? containerId : contIdFromStep;
        CategoryPage cat = new CategoryPage(explicitWaitSecs);
        List<Map<String, String>> rows = table.asMaps(String.class, String.class);
        for (Map<String, String> row : rows) {
            int index = Integer.parseInt(row.get("index"));
            String sheetName = row.get("sheetName");
            cat.openCategoryByIndex(contId, index);
            List<String> cards = cat.readCarouselCardsText();
            cat.writeCarouselToSheet(sheetName, cards);
            cat.backToHome();
        }
    }

    @When("I navigate to the gift card page")
    public void i_navigate_to_gift_card_page() {
        HomePage home = new HomePage(baseUrl, explicitWaitSecs);
        home.navigateToGiftCardFromMoreFromIndia();
        try {
            WebDriver driver = DriverFactory.getDriver();
            driver.findElement(By.xpath("//a[@class='pub__btn pub__btn--small pub__btn--primary'][1]")).click();
        } catch (NoSuchElementException ignored) {
            Assert.fail("Gift card 'start' button not found.");
        }
    }

    @And("I fill gift card details:")
    public void i_fill_gift_card_details(DataTable table) {
        Map<String, String> r = table.asMaps().get(0);
        String first = r.getOrDefault("firstName", "");
        String last = r.getOrDefault("lastName", "");
        String user = r.getOrDefault("username", "");

        WebDriver driver = DriverFactory.getDriver();
        WebElement firstName = driver.findElement(By.xpath("//div[@class='mainContent step-1']//div[5]//div//div//input[1]"));
        firstName.clear(); firstName.sendKeys(first);
        WebElement lastName = driver.findElement(By.xpath("//div[@class='mainContent step-1']//div[5]//div[2]//div//input"));
        lastName.clear(); lastName.sendKeys(last);
        WebElement username = driver.findElement(By.xpath("//div[@class='mainContent step-1']//div[5]//div[3]//div//input[1]"));
        username.clear(); username.sendKeys(user);
        driver.findElement(By.xpath("//div[@class='mainContent step-1']//div[5]//div[7]")).click();
        driver.findElement(By.xpath("//div[@class='mainContent step-1']//div[5]//div[3]//div//span[1]")).click();
    }

    @And("I save a screenshot to {string}")
    public void i_save_a_screenshot_to(String relativePath) throws IOException {
        WebDriver driver = DriverFactory.getDriver();
        File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        Path target = Paths.get(System.getProperty("user.dir"), relativePath);
        Files.createDirectories(target.getParent());
        Files.copy(src.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
        System.out.println("[GiftCard] Screenshot saved to: " + target);
        LAST_SCREENSHOT.set(target.toAbsolutePath());
    }

    @Then("I should see a non-empty gift card validation message")
    public void i_should_see_non_empty_giftcard_validation_message() {
        WebDriver driver = DriverFactory.getDriver();
        WebElement messageEl = driver.findElement(By.xpath("//div[@class='mainContent step-1']//div[5]//div[3]//div[1]//div[1]//p"));
        String message = messageEl.getText();
        System.out.println("[GiftCard] Validation message: " + message);
        Assert.assertTrue(message != null && !message.isBlank(), "Expected a validation message.");
    }

    /** Quit browser after each scenario */
    @After
    public void quitBrowser() {
        try { DriverFactory.quitDriver(); } catch (Exception ignored) {}
    }

    /** Open report (HTML), screenshot (PNG), and Excel (XLSX) once after all scenarios */
    @AfterAll
    public static void openArtifactsOnce() {
        Path projectDir = Paths.get(System.getProperty("user.dir"));
        Path targetDir  = projectDir.resolve("target");

        // 🔧 Change if your Extent/Cucumber HTML report has a different name
        Path extentHtml = targetDir.resolve("cucumber-report.html");

        // Excel output file (change if needed)
        Path excelReport = targetDir.resolve("IkeaCombined.xlsx");

        // Screenshot path from step (fallback to a common path)
        Path screenshot = LAST_SCREENSHOT.get();
        if (screenshot == null) {
            Path maybeDefault = projectDir.resolve("screenshots/fullpage.png");
            if (Files.exists(maybeDefault)) screenshot = maybeDefault.toAbsolutePath();
        }

        // Toggle this to true ONLY if you insist on opening Excel in Chrome (may download instead of view)
        boolean forceExcelInChrome = false;

        try {
            // 1) Ensure HTML report is fully written, then open it in Chrome (cache-busted)
            waitForStableFile(extentHtml, Duration.ofMillis(300), 20);
            openInChromeWithCacheBust(extentHtml);

            // 2) Open screenshot in Chrome (if we have one)
            if (screenshot != null && Files.exists(screenshot)) {
                waitForStableFile(screenshot, Duration.ofMillis(150), 10);
                openInChromeWithCacheBust(screenshot);
            } else {
                System.out.println("[INFO] No screenshot found to open.");
            }

            // 3) Open Excel report
            if (Files.exists(excelReport)) {
                waitForStableFile(excelReport, Duration.ofMillis(200), 15);
                if (forceExcelInChrome) {
                    openInChromeWithCacheBust(excelReport);
                } else {
                    openInAssociatedApp(excelReport); // Recommended—Excel/Numbers/LibreOffice
                }
            } else {
                System.out.println("[INFO] Excel report not found: " + excelReport.toAbsolutePath());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    /**
     * Wait until the file exists and its size is stable across a few polls.
     */
    private static void waitForStableFile(Path filePath, Duration pollInterval, int maxPolls) {
        try {
            if (filePath == null) return;

            int polls = 0;
            long lastSize = -1;
            int stableCount = 0;

            // Wait until file exists
            while (polls < maxPolls && !Files.exists(filePath)) {
                Thread.sleep(pollInterval.toMillis());
                polls++;
            }
            if (!Files.exists(filePath)) return;

            // Wait until size stabilizes for 2 consecutive checks
            polls = 0;
            while (polls < maxPolls) {
                long size = Files.size(filePath);
                if (size > 0 && size == lastSize) {
                    stableCount++;
                    if (stableCount >= 2) break; // stable
                } else {
                    stableCount = 0;
                }
                lastSize = size;
                Thread.sleep(pollInterval.toMillis());
                polls++;
            }
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        } catch (IOException ignored) {
        }
    }

    /**
     * Force-open a file (HTML/PNG/XLSX, etc.) in Google Chrome with a cache-busting query.
     * Works on Windows, macOS, and Linux. Logs warnings if Chrome is not found.
     */
    private static void openInChromeWithCacheBust(Path path) throws IOException {
        if (path == null || !Files.exists(path)) {
            System.out.println("[INFO] Not found: " + (path == null ? "null" : path.toAbsolutePath()));
            return;
        }

        // file:// URL + timestamp to avoid cached/blank content
        String fileUrl = path.toUri().toString();
        String busted  = fileUrl + (fileUrl.contains("?") ? "&" : "?") + "ts=" + System.currentTimeMillis();

        String os = System.getProperty("os.name").toLowerCase();

        try {
            ProcessBuilder pb;

            if (os.contains("win")) {
                // Try chrome from PATH
                try {
                    pb = new ProcessBuilder("cmd", "/c", "start", "chrome", busted);
                    pb.start();
                    System.out.println("[OPEN:WIN:PATH] " + busted);
                    return;
                } catch (Exception ignored) {}

                // Try common Windows install locations
                String[] winCandidates = new String[] {
                        System.getenv("ProgramFiles") + "\\Google\\Chrome\\Application\\chrome.exe",
                        System.getenv("ProgramFiles(x86)") + "\\Google\\Chrome\\Application\\chrome.exe",
                        System.getenv("LocalAppData") + "\\Google\\Chrome\\Application\\chrome.exe"
                };
                for (String candidate : winCandidates) {
                    if (candidate != null && Files.exists(Paths.get(candidate))) {
                        pb = new ProcessBuilder("cmd", "/c", "start", "\"\"", candidate, busted);
                        pb.start();
                        System.out.println("[OPEN:WIN:ABS] " + busted + " via " + candidate);
                        return;
                    }
                }
                System.out.println("[WARN] Chrome not found on Windows PATH or common locations.");

            } else if (os.contains("mac")) {
                // macOS: open -a "Google Chrome" --args --new-tab <url>
                pb = new ProcessBuilder("open", "-a", "Google Chrome", "--args", "--new-tab", busted);
                pb.start();
                System.out.println("[OPEN:MAC] " + busted);
                return;

            } else {
                // Linux: try common Chrome/Chromium binaries
                String[] linuxCandidates = new String[] {
                        "google-chrome", "google-chrome-stable", "chromium-browser", "chromium"
                };
                for (String bin : linuxCandidates) {
                    try {
                        pb = new ProcessBuilder(bin, "--new-tab", busted);
                        pb.start();
                        System.out.println("[OPEN:LINUX] " + busted + " via " + bin);
                        return;
                    } catch (Exception ignored) {}
                }
                System.out.println("[WARN] Chrome/Chromium not found on Linux.");
            }

        } catch (Exception e) {
            System.err.println("[ERROR] Failed to open in Chrome: " + busted);
            e.printStackTrace();
        }
    }

    /**
     * Open a file with its associated desktop application (Excel/Numbers/LibreOffice for .xlsx).
     */
    private static void openInAssociatedApp(Path path) {
        try {
            if (path == null || !Files.exists(path)) {
                System.out.println("[INFO] Not found: " + (path == null ? "null" : path.toAbsolutePath()));
                return;
            }
            File file = path.toFile();

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
                System.out.println("[OPEN:ASSOCIATED] " + file.getAbsolutePath());
                return;
            }

            String os = System.getProperty("os.name").toLowerCase();
            if (os.contains("win")) {
                new ProcessBuilder("cmd", "/c", "start", "", "\"" + file.getAbsolutePath() + "\"").start();
            } else if (os.contains("mac")) {
                new ProcessBuilder("open", file.getAbsolutePath()).start();
            } else {
                new ProcessBuilder("xdg-open", file.getAbsolutePath()).start();
            }
            System.out.println("[OPEN:FALLBACK] " + file.getAbsolutePath());
        } catch (Exception e) {
            System.err.println("[ERROR] Failed to open: " + (path == null ? "null" : path.toAbsolutePath()));
            e.printStackTrace();
        }
    }



}
