package pages;

import base.BasePage;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class LeverPage extends BasePage {

    private final By applyBtn =
            By.xpath("//*[self::a or self::button][contains(normalize-space(.),'Apply') or contains(normalize-space(.),'APPLY')]");
    private final By postingContainer =
            By.cssSelector(".posting, .posting-page, .posting-headline, [data-qa='posting'], .main.posting");
    private final By applicationForm =
            By.cssSelector("form[action*='lever'], form[action*='apply'], form.application, .application form");
    private final By leverBadge =
            By.xpath("//*[contains(@class,'lever') and (contains(.,'Lever') or contains(.,'LEVER'))]");

    public LeverPage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    public boolean isLeverApplication() {
        String url = driver.getCurrentUrl().toLowerCase();
        boolean urlLooksLever = url.contains("lever.co") || url.contains("jobs.lever.co");

        // Ana sayfa + iframe'lerde kontrol
        boolean uiLooksLever =
                existsInAnyContext(applyBtn) ||
                        existsInAnyContext(applicationForm) ||
                        existsInAnyContext(postingContainer) ||
                        existsInAnyContext(leverBadge);

        return urlLooksLever || uiLooksLever;
    }

    public void waitUntilOpen() {

        tryWait(applyBtn);
        tryWait(applicationForm);
        tryWait(postingContainer);

        if (!(isDisplayed(applyBtn) || isDisplayed(applicationForm) || isDisplayed(postingContainer))) {
            searchIframesAndTryWait(applyBtn, applicationForm, postingContainer);
        }
    }


    private void tryWait(By locator) {
        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        } catch (TimeoutException ignored) { }
    }

    /** İframe'lerin her birinde belirtilen locator’ları kısa kısa dene */
    private void searchIframesAndTryWait(By... locators) {
        List<WebElement> iframes = driver.findElements(By.tagName("iframe"));
        for (WebElement frame : iframes) {
            try {
                driver.switchTo().frame(frame);
                for (By loc : locators) {
                    try {
                        wait.until(ExpectedConditions.presenceOfElementLocated(loc));
                        // ilk buluşta çıkabiliriz
                        driver.switchTo().defaultContent();
                        return;
                    } catch (TimeoutException ignored) { }
                }
                driver.switchTo().defaultContent();
            } catch (NoSuchFrameException | StaleElementReferenceException ignored) {
                driver.switchTo().defaultContent();
            }
        }
    }

    /** Belirtilen locator ana sayfada veya herhangi bir iframe'de mevcut mu? */
    private boolean existsInAnyContext(By locator) {
        // Ana bağlam
        if (!driver.findElements(locator).isEmpty()) return true;

        // iframe'lerde ara
        List<WebElement> iframes = driver.findElements(By.tagName("iframe"));
        for (WebElement frame : iframes) {
            try {
                driver.switchTo().frame(frame);
                if (!driver.findElements(locator).isEmpty()) {
                    driver.switchTo().defaultContent();
                    return true;
                }
                driver.switchTo().defaultContent();
            } catch (NoSuchFrameException | StaleElementReferenceException ignored) {
                driver.switchTo().defaultContent();
            }
        }
        return false;
    }
}
