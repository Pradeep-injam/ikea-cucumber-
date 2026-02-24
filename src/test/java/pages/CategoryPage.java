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
public class CategoryPage {
    private final WebDriver driver;
    private final WebDriverWait wait;
    public CategoryPage(int explicitWaitSeconds) {
        this.driver = DriverFactory.getDriver();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(explicitWaitSeconds));
    }
    public void openCategoryByIndex(String containerId, int index) {
        By link = By.xpath(String.format("//div[@id='%s']//p/strong/a[%d]", containerId, index));
        wait.until(ExpectedConditions.elementToBeClickable(link)).click();
    }
    public List<String> readCarouselCardsText() {
        By slide = By.cssSelector("div.hnf-carousel-slide");
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(slide));
        List<String> out = new ArrayList<>();
        for (WebElement el : driver.findElements(slide)) {
            String t = el.getText() == null ? "" : el.getText().trim();
            if (!t.isEmpty()) out.add(t);
        }
        return out;
    }
    public void writeCarouselToSheet(String sheetName, List<String> lines) {
        XSSFSheet sheet = ExcelManager.safeCreateSheet(sheetName);
        int r = 0;
        for (String s : lines) { ExcelManager.writeCell(sheet, r++, 0, s); }
        ExcelManager.autoSize(sheet, 0);
    }
    public void backToHome() {
        driver.navigate().back();
        try { Thread.sleep(600); } catch (InterruptedException ignored) {}
    }
}
