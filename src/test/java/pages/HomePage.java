
package pages;

import factory.DriverFactory;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class HomePage {

    private final WebDriver driver;
    private final WebDriverWait wait;
    private final String baseUrl;

    public HomePage(String baseUrl, int explicitWaitSeconds) {
        this.driver = DriverFactory.getDriver();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(explicitWaitSeconds));
        this.baseUrl = baseUrl;
    }

    public void open() { driver.get(baseUrl); }

    public void acceptCookiesIfPresent() {
        try { wait.until(ExpectedConditions.elementToBeClickable(By.id("onetrust-accept-btn-handler"))).click(); }
        catch (TimeoutException | NoSuchElementException ignored) {}
    }

    public void clickEnterPostalCode() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//span[text()='Enter postal code']"))).click();
    }

    public void enterPostalCode(String code) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("hnf-postalcode"))).sendKeys(code);
    }

    public void clickPostalSubmit() {
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//*[@class='hnf-modal-footer hnf-modal-footer--stacked']"))).click();
    }

    public String getToastMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//p[@class='hnf-typography-caption-m hnf-toast__text']"))).getText();
    }

    public void openProductsMenu() {
        try { wait.until(ExpectedConditions.elementToBeClickable(By.id("section-products"))).click(); return; }
        catch (Exception ignored) {}
        WebElement link = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[@href and contains(@href,'products')]")));
        link.click();
    }

    public void navigateToGiftCardFromMoreFromIndia() {
        WebElement section = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h2[text()='More from IKEA India']")));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", section);
        WebElement giftCardLink = wait.until(ExpectedConditions.elementToBeClickable(
            By.xpath("//div[contains(@class,'hri-compact-card')]//div[contains(@class,'hri-compact-card__title') and normalize-space()='IKEA gift card']/ancestor::a")
        ));
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", giftCardLink);
    }

    public void goHome() {
        driver.get(baseUrl.replace("/en/", "").replace("/en", ""));
        driver.get(baseUrl);
    }
}
