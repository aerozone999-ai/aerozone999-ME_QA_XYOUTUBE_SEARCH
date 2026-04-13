package demo.utils;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class Utilities {

    /* ---------------- PUBLIC HELPERS ---------------- */

    public static void findElementAndClick(
            ChromeDriver driver,
            By locator
    ) {
        Element.click(driver, locator);
    }

    // ✅ CORRECTED: Delegates to Element (no infinite loop here)
    public static void clickTillUnclickable(
            ChromeDriver driver,
            By rightArrow
    ) {
        Element.clickTillUnclickable(driver, rightArrow);
    }

    public static List<String> getMovieDetails(
            ChromeDriver driver,
            By movieList
    ) {
        return Element.getMovieDetails(driver, movieList);
    }

    /* ---------------- WAIT ---------------- */

    public static class Wait {

        /**
         * Lightweight polling-based visibility wait
         */
        public static WebElement visibilityOf(
                ChromeDriver driver,
                By locator
        ) {
            long endTime = System.currentTimeMillis() + 15_000;

            while (System.currentTimeMillis() < endTime) {
                try {
                    WebElement element = driver.findElement(locator);
                    if (element.isDisplayed()) {
                        return element;
                    }
                } catch (Exception ignored) {}
            }

            throw new RuntimeException(
                    "Element not visible: " + locator
            );
        }
    }

    /* ---------------- ELEMENT ---------------- */

    public static class Element {

        public static void click(
                ChromeDriver driver,
                By locator
        ) {
            WebElement element =
                    Wait.visibilityOf(driver, locator);

            ((JavascriptExecutor) driver)
                    .executeScript("arguments[0].click();", element);
        }

        public static List<WebElement> findAll(
                ChromeDriver driver,
                By locator
        ) {
            return driver.findElements(locator);
        }

        /* ---------------- MOVIE DETAILS ---------------- */

       public static List<String> getMovieDetails(
        ChromeDriver driver,
        By shelfLocator
) {
    List<String> details = new ArrayList<>();

    WebElement shelf =
            Wait.visibilityOf(driver, shelfLocator);

    List<WebElement> movies =
            shelf.findElements(By.xpath(".//ytd-grid-movie-renderer"));

    if (movies.isEmpty()) {
        details.add("");
        details.add("");
        return details;
    }

    // Pick LAST movie after carousel scroll
    WebElement movie = movies.get(movies.size() - 1);

    // -------- CATEGORY --------
    String category = "";
try {
    String rawText = movie.findElement(
            By.xpath(".//span[contains(@class,'grid-movie-renderer-metadata')]")
    ).getText();

    // ✅ KEEP ONLY LETTERS AND SPACES AT START
    category = rawText.replaceAll("[^A-Za-z ].*", "").trim();
} catch (Exception ignored) {}


    // -------- CERTIFICATION BADGE (FILTERED) --------
    String badge = "";
    try {
        List<WebElement> badges = movie.findElements(
                By.xpath(".//ytd-badge-supported-renderer//badge-shape[@aria-label]")
        );

        for (WebElement b : badges) {
            String label = b.getAttribute("aria-label").trim();

            // ✅ ONLY accept certification badges
            if (label.equals("U")
                    || label.equals("A")
                    || label.equals("U/A")
                    || label.startsWith("U/A ")) {

                badge = label;
                break;
            }
        }
    } catch (Exception ignored) {}

    details.add(category);
    details.add(badge);

    return details;
}


public static void clickTillUnclickable(
        ChromeDriver driver,
        By rightArrow
) {
    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
    int maxClicks = 20; // safety limit

    int clickCount = 0;
    while (clickCount < maxClicks) {
        try {
            WebElement arrow = wait.until(
                    ExpectedConditions.presenceOfElementLocated(rightArrow)
            );

            if ("true".equals(arrow.getAttribute("aria-disabled"))) {
                break; // stop if disabled
            }

            ((JavascriptExecutor) driver)
                    .executeScript("arguments[0].click();", arrow);

            Thread.sleep(600);
            clickCount++;

        } catch (Exception e) {
            break; // stop if arrow not found
        }
    }
}

        public static int getMusicCount(
                ChromeDriver driver,
                By locator
        ) {
            return driver.findElements(locator).size();
        }

        public static long toNumber(String text) {

            if (text == null) return 0;

            text = text.replace(",", "").trim();

            if (text.endsWith("K")) {
                return (long) (Double.parseDouble(text.replace("K", "")) * 1_000);
            }

            if (text.endsWith("M")) {
                return (long) (Double.parseDouble(text.replace("M", "")) * 1_000_000);
            }

            try {
                return Long.parseLong(text.replaceAll("\\D", ""));
            } catch (Exception e) {
                return 0;
            }
        }
    }
}
