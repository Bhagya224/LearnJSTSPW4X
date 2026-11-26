package base;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

public abstract class BaseTest {
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();
    private final Properties properties = loadProperties();

    protected WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException("WebDriver is not initialized");
        }
        return driver;
    }

    protected String getProperty(String key) {
        String value = System.getProperty(key, properties.getProperty(key));
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing configuration property: " + key);
        }
        return value;
    }

    private Properties loadProperties() {
        Properties config = new Properties();
        try (InputStream input = BaseTest.class.getClassLoader()
                .getResourceAsStream("config.properties")) {
            if (input == null) {
                throw new IllegalStateException("config.properties was not found");
            }
            config.load(input);
            return config;
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load config.properties", exception);
        }
    }

    @BeforeMethod
    public void setUp() {
        try {
            String browser = getProperty("browser").toLowerCase();
            boolean headless = Boolean.parseBoolean(getProperty("headless"));
            WebDriver driver;

            switch (browser) {
                case "edge" -> {
                    EdgeOptions options = new EdgeOptions();
                    if (headless) {
                        options.addArguments("--headless=new");
                    }
                    driver = new EdgeDriver(options);
                }
                case "firefox" -> {
                    FirefoxOptions options = new FirefoxOptions();
                    if (headless) {
                        options.addArguments("-headless");
                    }
                    driver = new FirefoxDriver(options);
                }
                default -> {
                    ChromeOptions options = new ChromeOptions();
                    options.addArguments("--start-maximized");
                    options.addArguments("--disable-notifications");
                    if (headless) {
                        options.addArguments("--headless=new");
                    }
                    driver = new ChromeDriver(options);
                }
            }

            driver.manage().timeouts().pageLoadTimeout(java.time.Duration.ofSeconds(30));
            DRIVER.set(driver);
            driver.get(getProperty("base.url"));
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Unable to initialize WebDriver", exception);
        }
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        WebDriver driver = DRIVER.get();
        if (result != null && result.getStatus() == ITestResult.FAILURE && driver instanceof TakesScreenshot) {
            takeScreenshot(result.getName());
        }
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER.remove();
            }
        }
    }

    private void takeScreenshot(String testName) {
        WebDriver driver = DRIVER.get();
        try {
            Path reports = Path.of("reports");
            Files.createDirectories(reports);
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS"));
            Path destination = reports.resolve(testName + "-" + timestamp + ".png");
            Path source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE).toPath();
            Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException("Unable to capture screenshot", exception);
        }
    }
}
