package base;

import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public abstract class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;

    public BasePage(WebDriver driver, int timeoutSec) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(timeoutSec));
    }

    // ---------- WAITS ----------
    protected WebElement waitVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected WebElement waitClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected boolean isDisplayed(By locator) {
        try { return waitVisible(locator).isDisplayed(); }
        catch (TimeoutException e) { return false; }
    }

    // ---------- ACTIONS ----------
    protected void click(By locator) { waitClickable(locator).click(); }

    protected void type(By locator, String text) {
        WebElement el = waitVisible(locator);
        el.clear();
        el.sendKeys(text);
    }

    protected void hover(By locator) {
        new Actions(driver).moveToElement(waitVisible(locator)).perform();
    }

    protected void hover(WebElement el) {
        new Actions(driver).moveToElement(el).perform();
    }

    protected void jsClick(By locator) {
        WebElement el = waitVisible(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    protected void jsClick(WebElement el) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
    }

    protected void scrollIntoView(By locator) {
        WebElement el = waitVisible(locator);
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", el);
    }

    protected void scrollIntoView(WebElement el) {
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", el);
    }

    protected void jsScrollIntoView(By locator) { scrollIntoView(locator); }
    protected void jsScrollIntoView(WebElement el) { scrollIntoView(el); }

    protected boolean anyDisplayed(By... locators) {
        for (By loc : locators) {
            try { if (isDisplayed(loc)) return true; } catch (Exception ignored) {}
        }
        return false;
    }

    protected void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }

    protected void dismissCookiesIfAny() {
        try {
            By cookieAccept = By.xpath("//button[normalize-space()='Accept All' or normalize-space()='Accept all' or contains(.,'Accept')]");
            if (isDisplayed(cookieAccept)) {
                jsClick(cookieAccept);
                sleep(300);
            }
        } catch (Exception ignored) { }
    }

}