package com.connectqa.tests;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.*;
import org.testng.annotations.*;

import java.time.Duration;

public class ConnectHrTest {
    WebDriver driver;
    WebDriverWait wait;

    @BeforeClass
    public void setup() {
        ChromeOptions options = new ChromeOptions();
        options.setAcceptInsecureCerts(true);

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    @Test(priority = 1)
    public void loginTest() {
        driver.get("https://172.21.128.14/login");

        By usernameLocator = By.id("login_username");
        wait.until(ExpectedConditions.elementToBeClickable(usernameLocator)).sendKeys("support@connecthr.ae");

        By passwordLocator = By.id("login_password");
        wait.until(ExpectedConditions.elementToBeClickable(passwordLocator)).sendKeys("C0nne<t@#2|");

        By submit = By.xpath("//button[@type='submit']");
        wait.until(ExpectedConditions.elementToBeClickable(submit)).click();
    }

    @Test(priority = 2, dependsOnMethods = "loginTest")
    public void createAccommodationTest() {
        // 1. Go to Accommodation module
        By accommodationMenu = By.xpath("//span[@class='menu-text'][normalize-space()='Accommodation']");
        safeClick(accommodationMenu);

        // 2. Click 'New Apartment'
        By createButton = By.xpath("//span[normalize-space()='New Apartment']");
        safeClick(createButton);

        // 3. Fill the form
            //3.1 Appartment Name
        By apartmentName = By.id("name");
        wait.until(ExpectedConditions.visibilityOfElementLocated(apartmentName)).sendKeys("Test Accommodation 001");

            //3.2 Appartment Full Address
        By apartmentAddress = By.id("address");
        wait.until(ExpectedConditions.visibilityOfElementLocated(apartmentAddress)).sendKeys("Kandy, Sri Lanka");

            //3.3 Building Number
        By buildingNumber = By.id("building_number");
        wait.until(ExpectedConditions.visibilityOfElementLocated(buildingNumber)).sendKeys("10");

            //3.4 Apartment Type
        By typeDropdown = By.xpath("//input[@id='apartment_type']");
        safeClick(typeDropdown);

        // Wait for option list to appear & select one (adjust text as per UI)
        By option = By.xpath("//div[contains(@class,'ant-select-item-option-content') and text()='Apartment']");
        wait.until(ExpectedConditions.visibilityOfElementLocated(option)).click();

            //3.5 Numbers of Rooms
        By numberOfRooms = By.id("number_of_rooms");
        wait.until(ExpectedConditions.visibilityOfElementLocated(numberOfRooms)).sendKeys("25");

        // 4. Save
        By saveButton = By.xpath("//button[@type='submit']");
        safeClick(saveButton);

        // 5. Verify success toast
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(10));
            By successMsg = By.xpath("//div[@class='ant-notification-notice-message']");
            shortWait.until(ExpectedConditions.visibilityOfElementLocated(successMsg));
            assert driver.findElement(successMsg).isDisplayed();
            try {
                Thread.sleep(5000); // 5000 ms = 5 seconds
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        } catch (NoSuchSessionException e) {
            System.out.println("⚠ Browser session ended before success message was checked.");
        }
    }


    // 🔹 Helper method: safe click with JS fallback
    private void safeClick(By locator) {
        try {
            wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        } catch (ElementClickInterceptedException e) {
            WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }
    }


    @AfterClass
    public void teardown() {
        if (driver != null) {
            driver.quit(); // keep commented for debugging
        }
    }
}
