package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

public class CareersPage extends BasePage {

    // 1) Hero/Teams: "See all teams" butonu (a veya button olabilir)
    private final By seeAllTeams =
            By.xpath("//a[normalize-space()='See all teams' or contains(.,'See all teams')]"
                    + " | //button[normalize-space()='See all teams' or contains(.,'See all teams')]");

    // 2) Locations bloğu (sayfada section id var) + başlık
    private final By ourLocationsSection =
            By.cssSelector("section#career-our-location, section[id*='our-location']");
    private final By ourLocationsHeader =
            By.xpath("//h2[normalize-space()='Our Locations' or contains(.,'Our Locations')]");

    // 3) Life at Insider başlığı
    private final By lifeAtInsiderHeader =
            By.xpath("//h2[normalize-space()='Life at Insider' or contains(.,'Life at Insider')]");

    // (varsa) çerez kapatma
    private final By cookieAccept = By.cssSelector(
            "button#wt-cli-accept-all-btn, button[id*='onetrust-accept'], a[aria-label='dismiss cookie message']"
    );

    public CareersPage(WebDriver driver, int timeout) {
        super(driver, timeout);
        try { driver.findElement(cookieAccept).click(); } catch (Exception ignored) {}
    }

    public boolean sectionsVisibleExact() {
        // 1) Sayfa üstündeki "See all teams"
        if (!isDisplayed(seeAllTeams)) {
            try { ((JavascriptExecutor) driver).executeScript("window.scrollTo(0,0)"); } catch (Exception ignored) {}
        }
        boolean teamsBtn = isDisplayed(seeAllTeams);

        // 2) Our Locations (bölüme kaydır + başlığı da kontrol et)
        try { scrollIntoView(ourLocationsSection); } catch (Exception ignored) {}
        boolean locationsOk = isDisplayed(ourLocationsSection) || isDisplayed(ourLocationsHeader);

        // 3) Life at Insider (aşağıda)
        try { scrollIntoView(lifeAtInsiderHeader); } catch (Exception ignored) {}
        boolean lifeOk = isDisplayed(lifeAtInsiderHeader);

        return teamsBtn && locationsOk && lifeOk;
    }
}