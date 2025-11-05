package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class QAPage extends BasePage {

    private final By seeAllQAJobs = By.xpath(
            "//a[contains(.,'See all QA jobs')] | //button[contains(.,'See all QA jobs')]");

    public QAPage(WebDriver driver, int timeout) {
        super(driver, timeout);
    }

    public JobsPage clickSeeAllQAJobs() {
        click(seeAllQAJobs);
        return new JobsPage(driver, 20);
    }
}