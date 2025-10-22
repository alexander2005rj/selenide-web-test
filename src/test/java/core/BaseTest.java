package core;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Screenshots;
import com.codeborne.selenide.WebDriverRunner;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.Allure;
import io.qameta.allure.selenide.AllureSelenide;
import io.qameta.allure.testng.AllureTestNg;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import pages.HomePage;
import pages.SearchResultPage;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

@Listeners({AllureTestNg.class})
public class BaseTest {
    protected static HomePage homePage;
    protected static SearchResultPage searchResultPage;

    @BeforeMethod(alwaysRun = true)
    public void setup() {
        Properties prop = new Properties();
        InputStream inputFile = getClass().getClassLoader().getResourceAsStream("config.properties");

        try {
            prop.load(inputFile);
        } catch (IOException e) {
            System.out.println("Erro ao carregar o config.properties --> " + e.getMessage());
        }

        Configuration.browser   = prop.getProperty("browser", "chrome");
        Configuration.baseUrl   = prop.getProperty("url", "https://blog.agibank.com.br");
        Configuration.timeout   = Long.parseLong(prop.getProperty("timeout", "10000"));
        Configuration.headless  = Boolean.parseBoolean(prop.getProperty("headless", "true"));
        Configuration.browserSize = prop.getProperty("browserSize", "1920x1080");

        ChromeOptions opts = new ChromeOptions();
        if (Configuration.headless) {
            opts.addArguments("--headless=new");
        }
        opts.addArguments(
                "--window-size=1920,1080",
                "--disable-gpu",
                "--no-sandbox",
                "--disable-dev-shm-usage",
                "--hide-scrollbars",
                "--force-device-scale-factor=1",
                "--high-dpi-support=1",
                "--user-agent=Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36"
        );

        Configuration.browserCapabilities = opts;

        SelenideLogger.addListener("AllureSelenide",
                new AllureSelenide()
                        .screenshots(true)          // prints em falha e quando Selenide faz screenshot
                        .savePageSource(true)        // salva HTML
                        .includeSelenideSteps(true)  // registra passos de Selenide
                // .enableLogs(LogType.BROWSER, Level.ALL) // se quiser logs do console do browser
        );

        homePage = new HomePage();
        searchResultPage = new SearchResultPage();
    }

    @AfterMethod(alwaysRun = true)
    public void attachScreenshotAndCleanup(ITestResult result) {
        try {
            // 1) Screenshot via API do Selenide (funciona em headless também)
            File screenshot = Screenshots.takeScreenShotAsFile();
            if (screenshot != null && screenshot.exists()) {
                String name = "screenshot-" +
                        result.getTestClass().getRealClass().getSimpleName() + "-" +
                        result.getMethod().getMethodName();

                try (InputStream is = new FileInputStream(screenshot)) {
                    Allure.addAttachment(name, "image/png", is, "png");
                }
            }
        } catch (Throwable t) {
            System.out.println("Não foi possível anexar screenshot: " + t.getMessage());
        } finally {
            try {
                SelenideLogger.removeListener("AllureSelenide");
            } catch (Throwable ignore) {
            }
        }
    }

}
