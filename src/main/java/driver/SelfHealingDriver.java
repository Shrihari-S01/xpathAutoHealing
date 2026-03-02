package driver;

import healer.GeminiHealer;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.ConfigReader;
import utils.XPathUtils;
import java.time.Duration;

public class SelfHealingDriver {

    private final WebDriver driver;
    private final boolean healingEnabled;
    private final GeminiHealer healer;
    private final WebDriverWait wait;

    public SelfHealingDriver(WebDriver driver) {
        this.driver = driver;
        this.healingEnabled = ConfigReader.isHealingEnabled();
        this.healer = new GeminiHealer();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void get(String url) {
        driver.get(url);
    }

    // NEW: Overloaded method that accepts the intent description
    public WebElement findElement(By locator, String intentDescription) {
        try {
            return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        } catch (TimeoutException | NoSuchElementException e) {

            if (!healingEnabled || !locator.toString().startsWith("By.xpath:")) {
                throw e;
            }

            System.out.println("⚠ Broken XPath detected: " + locator);
            String brokenXpath = XPathUtils.extractXPath(locator);

            // Pass the intent to the healer
            By healedLocator = healer.heal(brokenXpath, driver.getPageSource(), intentDescription);

            return wait.until(ExpectedConditions.presenceOfElementLocated(healedLocator));
        }
    }

    // Standard method delegates to the new one with a null intent
    public WebElement findElement(By locator) {
        return findElement(locator, null);
    }

    public void quit() {
        driver.quit();
    }
}