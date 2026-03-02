package tests;

import driver.SelfHealingDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class OrangeHRMTest {

    private ThreadLocal<SelfHealingDriver> driver = new ThreadLocal<>();

    @BeforeMethod
    public void setup() {
        WebDriver baseDriver = new ChromeDriver();
        driver.set(new SelfHealingDriver(baseDriver));
    }

    @Test
    public void loginTest() {
        driver.get().get("https://opensource-demo.orangehrmlive.com/");
        driver.get().findElement(By.name("username")).sendKeys("Manoj");
        driver.get().findElement(By.name("password")).sendKeys("admin123");

        // Intentionally broken locator to trigger AI healing
        driver.get().findElement(By.xpath("//button[@type='wrong']"),"this is a login button").click();
    }

    @AfterMethod
    public void teardown() {
        if (driver.get() != null) {
            driver.get().quit();
            driver.remove(); // Prevent memory leaks in parallel runs
        }
    }
}