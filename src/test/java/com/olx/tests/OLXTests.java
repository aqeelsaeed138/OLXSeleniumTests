package com.olx.tests;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.*;

import org.apache.commons.io.FileUtils;
import java.io.File;
import java.io.IOException;

import java.time.Duration;
import java.util.List;

public class OLXTests {

    WebDriver driver;
    WebDriverWait wait;
    WebDriverWait shortWait;
    JavascriptExecutor js;

    private static final String BASE_URL = "https://www.olx.com.pk/";

    // =========================================================
    // SETUP
    // =========================================================

    @BeforeMethod
    public void setUp() {

        WebDriverManager.chromedriver().setup();

        ChromeOptions options = new ChromeOptions();

        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        options.addArguments("--disable-popup-blocking");
        options.addArguments("--disable-blink-features=AutomationControlled");
        options.addArguments("--remote-allow-origins=*");
        options.addArguments("--no-sandbox");
        options.addArguments("--disable-dev-shm-usage");

        driver = new ChromeDriver(options);

        wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));

        js = (JavascriptExecutor) driver;
    }

    @AfterMethod
    public void tearDown() {

        if (driver != null) {
            driver.quit();
        }
    }

    // =========================================================
    // HELPER METHODS
    // =========================================================

    public void takeScreenshot(String testName) {

    try {

        File src = ((TakesScreenshot) driver)
                .getScreenshotAs(OutputType.FILE);

        File dest = new File(
                "screenshots/" + testName + ".png"
        );

        FileUtils.copyFile(src, dest);

        System.out.println("Screenshot saved: "
                + dest.getAbsolutePath());

    } catch (IOException e) {

        System.out.println("Screenshot failed");
    }
}

    private void pause(long milliseconds) {

        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void dismissOverlaysIfPresent() {

        try {

            WebElement closeBtn = shortWait.until(
                    ExpectedConditions.elementToBeClickable(
                            By.cssSelector(
                                    "[aria-label='Close'], " +
                                    "[class*='close'], " +
                                    "[data-testid='close-button']"
                            )
                    )
            );

            closeBtn.click();

            pause(1000);

        } catch (Exception ignored) {
        }
    }

    private WebElement getSearchBox() {

        List<By> selectors = List.of(

                By.cssSelector("input[type='search']"),

                By.cssSelector("input[placeholder*='Find']"),

                By.cssSelector("input[placeholder*='Search']"),

                By.cssSelector("input[placeholder*='search']")
        );

        for (By by : selectors) {

            try {

                WebElement element = wait.until(
                        ExpectedConditions.elementToBeClickable(by)
                );

                if (element.isDisplayed()) {
                    return element;
                }

            } catch (Exception ignored) {
            }
        }

        throw new RuntimeException("Search box not found.");
    }

    // =========================================================
    // TC01 - Homepage
    // =========================================================

    @Test(priority = 1)
    public void testHomepageLoads() {

        driver.get(BASE_URL);

        wait.until(ExpectedConditions.titleContains("OLX"));

        System.out.println("Homepage Loaded: " + driver.getTitle());

        Assert.assertTrue(
                driver.getTitle().contains("OLX")
        );
        System.out.println("TC01 PASSED");

        takeScreenshot("TC01_Homepage");
    }

    // =========================================================
    // TC02 - Search Flow
    // =========================================================

    @Test(priority = 2)
    public void testSearchFunctionality() {

        driver.get(BASE_URL);

        dismissOverlaysIfPresent();

        System.out.println("STEP 1 - Homepage opened");

        WebElement searchBox = getSearchBox();

        pause(1000);

        searchBox.clear();

        searchBox.sendKeys("Honda Civic");

        System.out.println("STEP 2 - Search text entered");

        pause(1500);

        searchBox.sendKeys(Keys.ENTER);

        System.out.println("STEP 3 - Search submitted");

        wait.until(driver ->
                driver.getCurrentUrl().toLowerCase().contains("honda")
                        || driver.getCurrentUrl().toLowerCase().contains("civic")
                        || driver.getCurrentUrl().toLowerCase().contains("cars")
        );

        String currentUrl = driver.getCurrentUrl();

        System.out.println("STEP 4 - Results page opened");
        System.out.println("Search URL: " + currentUrl);

        Assert.assertTrue(
                currentUrl.contains("honda")
                        || currentUrl.contains("civic")
                        || currentUrl.contains("cars"),
                "Search page not opened."
        );

        pause(3000);

        Assert.assertTrue(
                driver.getPageSource().contains("Honda")
                        || driver.getPageSource().contains("Civic")
                        || driver.getPageSource().contains("Featured"),
                "Search results not visible."
        );

        System.out.println("STEP 5 - Search results visible");
        System.out.println("TC02 PASSED");
        System.out.println("TC02 PASSED");

        takeScreenshot("TC02_Search");
    }

    // =========================================================
    // TC03 - Logo
    // =========================================================

    @Test(priority = 3)
    public void testLogoIsVisible() {

        driver.get(BASE_URL);

        WebElement logo = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.tagName("header")
                )
        );

        Assert.assertTrue(logo.isDisplayed());

        System.out.println("TC03 PASSED - Logo/Header visible");
        System.out.println("TC03 PASSED");

        takeScreenshot("TC03_Search");
    }

    // =========================================================
    // TC04 - Mobile Category Complete Flow
    // =========================================================

    // =========================================================
// TC04 - Mobile Category Complete Flow
// =========================================================

@Test(priority = 4)
public void testMobilesCategoryNavigation() {

    driver.get(BASE_URL);

    dismissOverlaysIfPresent();

    System.out.println("STEP 1 - Homepage opened");

    pause(2000);

    driver.navigate().to(BASE_URL + "mobile-phones_c1453");

    System.out.println("STEP 2 - Mobile category opened");

    wait.until(driver ->
            driver.getCurrentUrl().contains("mobile")
    );

    String url = driver.getCurrentUrl();

    System.out.println("Mobile URL: " + url);

    Assert.assertTrue(
            url.contains("mobile")
                    || url.contains("phones")
    );

    pause(3000);

    List<WebElement> listings = driver.findElements(
            By.cssSelector("a[href*='/item/']")
    );

    System.out.println("STEP 3 - Products loaded");
    System.out.println("Products Found: " + listings.size());

    Assert.assertTrue(
            listings.size() > 0,
            "No mobile listings found."
    );

    System.out.println("STEP 4 - Category flow completed");
    System.out.println("TC04 PASSED");

    takeScreenshot("TC04_Search");
}
   
    // =========================================================
    // TC05 - Sell Flow
    // =========================================================

    @Test(priority = 5, description = "TC05 – Sell button present and clickable")
public void testSellButtonPresence() {

    driver.get(BASE_URL);

    dismissOverlaysIfPresent();

    System.out.println("STEP 1 - Homepage opened");

    WebElement sellBtn = null;

    // Multiple fallback locators
    List<By> sellLocators = List.of(

            // Exact SELL text
            By.xpath("//*[normalize-space()='SELL']"),

            // Case-insensitive contains
            By.xpath("//*[contains(translate(text(),'abcdefghijklmnopqrstuvwxyz','ABCDEFGHIJKLMNOPQRSTUVWXYZ'),'SELL')]"),

            // Button element
            By.cssSelector("button"),

            // Anchor containing sell
            By.cssSelector("a[href*='sell']"),

            // Any element with sell in class
            By.cssSelector("[class*='sell']")
    );

    // Try all locators safely
    for (By locator : sellLocators) {

        try {

            List<WebElement> elements = driver.findElements(locator);

            for (WebElement el : elements) {

                if (el.isDisplayed() && el.getSize().height > 0) {

                    String text = el.getText().trim().toUpperCase();

                    // Accept only elements that actually contain SELL
                    if (text.contains("SELL")) {

                        sellBtn = el;
                        break;
                    }
                }
            }

            if (sellBtn != null) {
                break;
            }

        } catch (Exception ignored) {
        }
    }

    // Final validation
    Assert.assertNotNull(sellBtn, "Sell button not found");

    // Scroll into view
    js.executeScript(
            "arguments[0].scrollIntoView({block:'center'});",
            sellBtn
    );

    // Click safely
    try {

        wait.until(ExpectedConditions.elementToBeClickable(sellBtn));

        sellBtn.click();

    } catch (Exception e) {

        js.executeScript("arguments[0].click();", sellBtn);
    }

    System.out.println("STEP 2 - Sell button clicked");

    // Wait for post-ad flow/modal/page
    wait.until(driver -> {

        String url = driver.getCurrentUrl().toLowerCase();
        String source = driver.getPageSource().toLowerCase();

        return url.contains("item")
                || source.contains("post your ad")
                || source.contains("choose category")
                || source.contains("category");
    });

    String currentUrl = driver.getCurrentUrl();

    System.out.println("Sell URL: " + currentUrl);

    System.out.println("TC05 PASSED");

    System.out.println("TC05 PASSED");

takeScreenshot("TC05_Search");
}

    // =========================================================
    // TC06 - Login Flow
    // =========================================================

    @Test(priority = 6)
    public void testLoginButtonPresent() {

        driver.get(BASE_URL);

        dismissOverlaysIfPresent();

        System.out.println("STEP 1 - Homepage opened");

        WebElement loginBtn = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.xpath("//*[normalize-space()='Login']")
                )
        );

        pause(1000);

        js.executeScript("arguments[0].click();", loginBtn);

        System.out.println("STEP 2 - Login button clicked");

        pause(4000);

        System.out.println("STEP 3 - Login popup opened");

        Assert.assertTrue(
                driver.getPageSource().contains("Google")
                        || driver.getPageSource().contains("Continue")
                        || driver.getPageSource().contains("Phone"),
                "Login popup not opened."
        );

        System.out.println("TC06 PASSED");

takeScreenshot("TC06_Search");
    }

    // =========================================================
    // TC07 - Cars Category Flow
    // =========================================================

    @Test(priority = 7)
    public void testCarsCategoryLoads() {

        driver.get(BASE_URL);

        dismissOverlaysIfPresent();

        System.out.println("STEP 1 - Homepage opened");

        pause(2000);

        driver.navigate().to(BASE_URL + "cars_c84");

        System.out.println("STEP 2 - Cars category opened");

        wait.until(driver ->
                driver.getCurrentUrl().contains("cars")
        );

        String currentUrl = driver.getCurrentUrl();

        System.out.println("Cars URL: " + currentUrl);

        Assert.assertTrue(
                currentUrl.contains("cars")
        );

        pause(3000);

        List<WebElement> listings = driver.findElements(
                By.cssSelector("a[href*='/item/']")
        );

        System.out.println("STEP 3 - Car listings displayed");
        System.out.println("Cars Found: " + listings.size());

        Assert.assertTrue(
                listings.size() > 0,
                "No car listings found."
        );

        System.out.println("TC07 PASSED");

takeScreenshot("TC07_Search");
    }

    // =========================================================
    // TC08 - Empty Search
    // =========================================================

    @Test(priority = 8)
    public void testEmptySearch() {

        driver.get(BASE_URL);

        dismissOverlaysIfPresent();

        System.out.println("STEP 1 - Homepage opened");

        WebElement searchBox = getSearchBox();

        pause(1000);

        searchBox.clear();

        searchBox.sendKeys(Keys.ENTER);

        System.out.println("STEP 2 - Empty search submitted");

        pause(3000);

        String currentUrl = driver.getCurrentUrl();

        System.out.println("STEP 3 - Empty search results opened");
        System.out.println("URL: " + currentUrl);

        Assert.assertTrue(
                currentUrl.contains("olx.com.pk")
        );

        System.out.println("TC08 PASSED");

takeScreenshot("TC08_Search");
    }

    // =========================================================
    // TC09 - Property Section
    // =========================================================

    @Test(priority = 9)
    public void testPropertySection() {

        driver.get(BASE_URL);

        dismissOverlaysIfPresent();

        System.out.println("STEP 1 - Homepage opened");

        pause(2000);

        driver.navigate().to(BASE_URL + "properties");

        System.out.println("STEP 2 - Property section opened");

        wait.until(driver ->
                driver.getCurrentUrl().contains("properties")
        );

        String currentUrl = driver.getCurrentUrl();

        System.out.println("Property URL: " + currentUrl);

        Assert.assertTrue(
                currentUrl.contains("properties")
        );

        pause(3000);

        List<WebElement> listings = driver.findElements(
                By.cssSelector("a[href*='/item/']")
        );

        System.out.println("STEP 3 - Property listings displayed");
        System.out.println("Properties Found: " + listings.size());

        Assert.assertTrue(
                listings.size() > 0,
                "No property listings found."
        );

        System.out.println("TC09 PASSED");

takeScreenshot("TC09_Search");
    }

    // =========================================================
    // TC10 - Motors Flow
    // =========================================================

    @Test(priority = 10)
    public void testOlxMotorsLoads() {

        driver.get(BASE_URL);

        dismissOverlaysIfPresent();

        System.out.println("STEP 1 - Homepage opened");

        pause(2000);

        driver.navigate().to(BASE_URL + "motors/");

        System.out.println("STEP 2 - Motors page opened");

        wait.until(driver ->
                driver.getCurrentUrl().contains("motors")
        );

        String currentUrl = driver.getCurrentUrl();

        System.out.println("Motors URL: " + currentUrl);

        Assert.assertTrue(
                currentUrl.contains("motors")
        );

        pause(3000);

        String title = driver.getTitle();

        System.out.println("STEP 3 - Motors content loaded");
        System.out.println("Title: " + title);

        Assert.assertTrue(
                title.toLowerCase().contains("motors")
                        || title.toLowerCase().contains("cars")
        );

        System.out.println("TC10 PASSED");

takeScreenshot("TC10_Search");
    }
}