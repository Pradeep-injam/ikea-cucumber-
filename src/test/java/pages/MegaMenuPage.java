
package pages;

import factory.DriverFactory;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.apache.poi.xssf.usermodel.XSSFSheet;
import utils.ExcelManager;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class MegaMenuPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public MegaMenuPage(int explicitWaitSeconds) {
        this.driver = DriverFactory.getDriver();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(explicitWaitSeconds));
    }

    public void clickCategoryButtonByText(String visibleText) {
        By button = By.xpath("//button[@type='button' and normalize-space()='" + visibleText + "']");
        wait.until(ExpectedConditions.elementToBeClickable(button)).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".hnf-megamenu__category-content")));
    }

    public List<String> readAllCategoryItemsVisible() {
        List<String> results = new ArrayList<>();
        String base = "//div[@class='hnf-megamenu__category-content']";
        List<By> locators = List.of(
            By.xpath(base + "/ul/li"),
            By.xpath(base + "/div/ul/li"),
            By.xpath(base + "/div[2]/ul/li")
        );
        for (By by : locators) {
            for (WebElement el : driver.findElements(by)) {
                String t = el.getText() == null ? "" : el.getText().trim();
                if (!t.isEmpty()) results.add(t);
            }
        }
        return results;
    }

    public void writeItemsToSheet(String sheetName, List<String> items) {
        XSSFSheet sheet = ExcelManager.safeCreateSheet(sheetName);
        int r = 0;
        for (String it : items) { ExcelManager.writeCell(sheet, r++, 0, it); }
        ExcelManager.autoSize(sheet, 0);
    }
}
