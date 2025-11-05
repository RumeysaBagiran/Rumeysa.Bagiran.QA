package utils;

import base.BaseTest;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestListener extends BaseTest implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getName();
        System.out.println("❌ Test başarısız: " + testName);

        // Screenshot al
        if (driver != null) {
            ScreenshotUtil.takeScreenshot(driver, testName);
        }
    }
}