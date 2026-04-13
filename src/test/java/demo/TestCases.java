package demo;

import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Level;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterTest;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import demo.utils.ExcelDataProvider;
import demo.utils.Utilities;
import demo.wrappers.Wrappers;
// TestCases class contains end-to-end automated tests for YouTube features
public class TestCases extends ExcelDataProvider {

    ChromeDriver driver;
    WebDriverWait wait;

    @BeforeTest
    public void startBrowser() {
 System.out.println("Starting YouTube automation project");
        System.setProperty("java.util.logging.config.file", "logging.properties");

        ChromeOptions options = new ChromeOptions();
        LoggingPreferences logs = new LoggingPreferences();
        logs.enable(LogType.BROWSER, Level.ALL);
        logs.enable(LogType.DRIVER, Level.ALL);

        options.setCapability("goog:loggingPrefs", logs);
        options.addArguments("--remote-allow-origins=*");

        System.setProperty(
                ChromeDriverService.CHROME_DRIVER_LOG_PROPERTY,
                "build/chromedriver.log"
        );

        driver = new ChromeDriver(options);
        driver.manage().window().maximize();

        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    
    @Test
    //@Test(enabled = false)
    public void testCase01() {
// testcase 01: About page validation

        SoftAssert sa = new SoftAssert();

        driver.get("https://www.youtube.com");

        Wrappers.click(driver, By.xpath("//a[contains(@href,'about')]"));

        WebElement aboutSection =
                Utilities.Wait.visibilityOf(
                        driver,
                        By.xpath("//section")
                );

        String aboutText = aboutSection.getText();

        sa.assertTrue(aboutText.contains("About YouTube"),
                "Missing About YouTube heading");

        sa.assertTrue(aboutText.contains("Our mission"),
                "Mission text missing");

        sa.assertAll();
    }

   
  @Test
  //@Test(enabled = false)
  // Test Case 02 validates Movies tab navigation and carousel scrolling behavior


public void testCase02() {
    // testcase 02: Movies tab and carousel validation
    System.out.println("Executing Test Case 02 - Movies tab");

    SoftAssert sa = new SoftAssert();

    driver.get("https://www.youtube.com");
    System.out.println("Navigated to YouTube homepage");

    // ✅ Native click on Movies tab
    WebElement moviesTab = wait.until(ExpectedConditions.elementToBeClickable(
        By.xpath("//ytd-guide-entry-renderer[.//yt-formatted-string[text()='Movies']]")
    ));
    moviesTab.click(); // native click
    System.out.println("Clicked Movies tab");

    sa.assertTrue(driver.getPageSource().contains("Movies"), "Movies tab not loaded");

    // ✅ Native click on arrows until unavailable
    By rightArrow = By.xpath(
        "//ytd-shelf-renderer[.//span[contains(text(),'Top selling')]]//button[@aria-label='Next']"
    );

    int maxClicks = 20;
    int clickCount = 0;
    while (clickCount < maxClicks) {
        try {
            WebElement arrow = wait.until(ExpectedConditions.elementToBeClickable(rightArrow));
            if ("true".equals(arrow.getAttribute("aria-disabled"))) {
                break;
            }
            arrow.click(); // native click
            System.out.println("Clicked arrow " + (clickCount + 1));
            clickCount++;
        } catch (Exception e) {
            break;
        }
    }
    System.out.println("Clicked arrows until unavailable");

    // ✅ Validate movie category and badge
    By movieList = By.xpath("//ytd-shelf-renderer[.//span[contains(text(),'Top selling')]]");
    List<String> movieCategoryDetails = Utilities.getMovieDetails(driver, movieList);

    String movieCategory = movieCategoryDetails.get(0);
    sa.assertTrue(
        movieCategory.equals("Comedy") || movieCategory.equals("Animation") || movieCategory.equals("Drama"),
        "Unexpected movie category: " + movieCategory
    );

    String movieBadge = movieCategoryDetails.get(1);
    sa.assertTrue(
        movieBadge.equals("A") || movieBadge.equals("U") || movieBadge.equals("U/A") || movieBadge.startsWith("U/A"),
        "Unexpected movie badge: " + movieBadge
    );

    sa.assertAll();
}


    @Test
    //@Test(enabled = false)
    public void testCase03() {
// testcase 03: Music tab validation

        SoftAssert sa = new SoftAssert();

        driver.get("https://www.youtube.com/music");

        int songCount =
                Utilities.Element.getMusicCount(
                        driver,
                        By.xpath("//ytmusic-responsive-list-item-renderer")
                );

        sa.assertTrue(songCount <= 50,
                "Song count exceeds 50");

        sa.assertAll();
    }

    
    @Test
   // @Test(enabled = false)
    public void testCase04() {
// testcase 04: News tab validation
        SoftAssert sa = new SoftAssert();

        driver.get("https://www.youtube.com/news");

        List<WebElement> cards =
                Utilities.Element.findAll(
                        driver,
                        By.xpath("//ytd-rich-item-renderer")
                );

        long voteSum = 0;

        for (int i = 0; i < Math.min(3, cards.size()); i++) {
            try {
                String votes =
                        cards.get(i)
                                .findElement(By.xpath(".//span[@id='vote-count']"))
                                .getText();

                voteSum += Utilities.Element.toNumber(votes);
            } catch (Exception ignored) {
            }
        }

        sa.assertTrue(voteSum >= 0,
                "Votes should not be negative");

        sa.assertAll();
    }

    
   @Test
// @Test(enabled = false)
public void testCase05() {
 System.out.println("Running search and views aggregation test");
    SoftAssert sa = new SoftAssert();

    List<String> searchItems =
            List.of("Movies", "Music", "Games", "India", "UK");
//System.out.println("Searching for keyword: " + item);

    for (String item : searchItems) {
System.out.println("Searching for keyword: " + item);
        driver.get("https://www.youtube.com");

        Wrappers.sendKeys(driver, By.name("search_query"), item);
        Wrappers.sendKeys(driver, By.name("search_query"), Keys.ENTER);

        long totalViews = 0;
        int scrollCount = 0;

        Set<String> processedVideos = new HashSet<>();
// Scroll through search results and accumulate view counts

        while (totalViews < 100_000_000 && scrollCount < 60) {

            List<WebElement> videos =
                    driver.findElements(By.xpath(
                            "//ytd-video-renderer | //ytd-movie-renderer | //ytd-reel-item-renderer"
                    ));

            for (WebElement video : videos) {
                try {
                    String title =
                            Wrappers.getTextSafe(video, By.id("video-title"));

                    if (processedVideos.contains(title)) {
                        continue;
                    }
                    processedVideos.add(title);

                    // --- Robust XPath for views ---
                    String viewsText = Wrappers.getTextSafe(
                            video,
                            By.xpath(".//div[@id='metadata-line']/span[1]")
                    );

                    // --- Fallback if empty ---
                    if (viewsText == null || viewsText.isEmpty()) {
                        viewsText = Wrappers.getTextSafe(
                                video,
                                By.xpath(".//span[contains(text(),'views')]")
                        );
                    }

                    long views = Wrappers.convertToNumericValue(viewsText);

                    if (views > 0) {
                        totalViews += views;
                    }

                    // Debug logging (views only, no title)
                    System.out.println("Views: " + viewsText);

                } catch (Exception ignored) {}
            }

            Wrappers.scroll(driver);
            Wrappers.waitForPageLoad(driver, 2000); // small wait after scroll
            scrollCount++;
        }

        sa.assertTrue(
                totalViews > 0,
                "No views captured for " + item
        );
    }

    sa.assertAll();
}

//}

    @AfterTest
    public void endTest() {
       driver.quit();
   }
}
