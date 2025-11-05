package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    private final By siteLogo = By.cssSelector("a[href='https://useinsider.com/'] img, a.logo img, header img");
    private final By topNav = By.cssSelector("nav"); // üst menü var mı

    private final By cookieAccept = By.cssSelector(
            "button#wt-cli-accept-all-btn, button[id*='onetrust-accept'], a[aria-label='dismiss cookie message']"
    );

    private final By companyMenu = By.xpath("//nav//a[contains(.,'Company')]");
    private final By careersLink = By.xpath("//nav//a[contains(.,'Careers')]");

    public HomePage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    public void dismissCookiesIfPresent() {
        try { driver.findElement(cookieAccept).click(); } catch (Exception ignored) {}
    }
    public boolean isOpened() {
        dismissCookiesIfPresent();
        boolean titleOk = driver.getTitle().toLowerCase().contains("insider");
        boolean logoOk  = isDisplayed(siteLogo);
        boolean navOk   = isDisplayed(topNav);
        return titleOk || (logoOk && navOk);
    }

    public CareersPage goToCareersViaMenu() {
        try { hover(companyMenu); } catch (Exception ignored) {}
        click(careersLink);
        return new CareersPage(driver, 20);

    }

    /** Menüyle uğraşmadan direkt Careers sayfasına git (daha stabil) */
    public CareersPage goToCareersSimple() {
        driver.get("https://useinsider.com/careers/");
        return new CareersPage(driver, 20);
    }

    public QAPage goToQAPageSimple() {
        driver.get("https://useinsider.com/careers/quality-assurance/");
        return new QAPage(driver, 20);
    }


}
