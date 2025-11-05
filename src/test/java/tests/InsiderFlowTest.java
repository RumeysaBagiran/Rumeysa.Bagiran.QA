package tests;

import base.BaseTest;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.CareersPage;
import pages.HomePage;
import pages.JobsPage;
import pages.LeverPage;
import pages.QAPage;
import java.util.List;

@Listeners(utils.TestListener.class)
public class InsiderFlowTest extends BaseTest {

    @Test(description = "Insider ana sayfasının başarılı şekilde açıldığını kontrol eder")
    public void verifyHomePageIsOpened() {
        int timeout = Integer.parseInt(config.getProperty("explicit.seconds", "20"));

        HomePage homePage = new HomePage(driver, timeout);
        Assert.assertTrue(
                homePage.isOpened(),
                "Ana sayfa açılamadı! Insider ana sayfasının başlığı veya menüsü görüntülenemedi."
        );
    }

    @Test(description = "Careers sayfasında 'See all teams', 'Our Locations' ve 'Life at Insider' görünür")
    public void verifyCareersSections() {
        int timeout = Integer.parseInt(config.getProperty("explicit.seconds", "20"));

        HomePage home = new HomePage(driver, timeout);
        Assert.assertTrue(home.isOpened(), "Home page açılmalı!");

        driver.get("https://useinsider.com/careers/");
        CareersPage careers = new CareersPage(driver, timeout);

        Assert.assertTrue(
                careers.sectionsVisibleExact(),
                "Careers sayfasında 'See all teams', 'Our Locations' ve 'Life at Insider' görünmeli."
        );
    }

    @Test(description = "QA akışı: QA sayfasına git → See all QA jobs → filtrele → liste")
    public void qaJobsFlow() {
        int timeout = Integer.parseInt(config.getProperty("explicit.seconds", "20"));

        // Ana sayfa
        HomePage home = new HomePage(driver, timeout);
        Assert.assertTrue(home.isOpened(), "Home page açılmalı!");

        // QA sayfasına git → See all QA jobs
        QAPage qa = home.goToQAPageSimple();
        JobsPage jobs = qa.clickSeeAllQAJobs();

        // Filtre uygula
        jobs.applyFilters("Istanbul, Turkiye",
                "Quality Assurance");

    
        Assert.assertTrue(
                jobs.selectedFiltersApplied("Istanbul, Turkiye", "Quality Assurance"),
                "Seçili filtreler uygulanmış görünmüyor (chip/URL kontrolü başarısız)."
        );

        // Liste boş olmamalı
        List<WebElement> items = jobs.getVisibleJobCandidates();
        Assert.assertTrue(items.size() > 0, "Filtre sonrası iş listesi boş olmamalı.");



    }
}