package base;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.FileInputStream;
import java.io.IOException;
import java.time.Duration;
import java.util.Properties;

public class BaseTest {

    protected WebDriver driver;
    protected Properties config = new Properties();

    @BeforeMethod(alwaysRun = true)
    public void setUp() throws IOException {
        // config.properties yükle
        config.load(new FileInputStream("src/main/resources/config.properties"));

        // Chrome başlat
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");
        options.addArguments("--disable-notifications");
        driver = new ChromeDriver(options);

        // Zaman aşımı ayarları
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(
                Integer.parseInt(config.getProperty("implicit.seconds", "0"))
        ));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(
                Integer.parseInt(config.getProperty("pageload.seconds", "60"))
        ));

        // Siteye git
        driver.get(config.getProperty("baseUrl").trim());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}