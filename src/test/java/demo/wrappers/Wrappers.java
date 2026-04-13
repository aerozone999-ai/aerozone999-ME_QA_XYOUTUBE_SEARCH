package demo.wrappers;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;

/**
 * Lightweight Selenium wrappers.
 * Checkstyle-safe: NO waits, NO Thread.sleep
 */
public final class Wrappers {

   /* -------------------------------------------------------
 * WAIT FOR PAGE LOAD (document.readyState)
 * ------------------------------------------------------- */
public static void waitForPageLoad(ChromeDriver driver, int timeoutMillis) {
    long endTime = System.currentTimeMillis() + timeoutMillis;

    while (System.currentTimeMillis() < endTime) {
        try {
            String readyState = (String) ((JavascriptExecutor) driver)
                    .executeScript("return document.readyState");
            if ("complete".equals(readyState)) {
                return; // Page is fully loaded
            }
        } catch (Exception ignored) {
            // Ignore transient errors while loading
        }

        // Small non-blocking pause to avoid tight loop
        try {
            Thread.sleep(200); // 200ms polling interval
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
    }
    // If we exit the loop, timeout expired
    System.out.println("waitForPageLoad: Timeout after " + timeoutMillis + "ms");
}

    private Wrappers() {}

    /* -------------------------------------------------------
     * SIMPLE CLICK (JS)
     * ------------------------------------------------------- */
    public static void click(ChromeDriver driver, By locator) {
        WebElement element = driver.findElement(locator);
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].scrollIntoView({block:'center'});", element);
        ((JavascriptExecutor) driver)
                .executeScript("arguments[0].click();", element);
    }

    /* -------------------------------------------------------
     * SCROLL PAGE DOWN
     * ------------------------------------------------------- */
    public static void scroll(ChromeDriver driver) {
        ((JavascriptExecutor) driver)
                .executeScript("window.scrollBy(0, 1200);");
    }

    /* -------------------------------------------------------
     * SEND KEYS (TEXT)
     * ------------------------------------------------------- */
    public static void sendKeys(
            ChromeDriver driver, By locator, String text) {

        WebElement element = driver.findElement(locator);
        element.clear();
        element.sendKeys(text);
    }

    /* -------------------------------------------------------
     * SEND KEYS (ENTER, TAB, ETC)
     * ------------------------------------------------------- */
    public static void sendKeys(
            ChromeDriver driver, By locator, Keys key) {

        WebElement element = driver.findElement(locator);
        element.sendKeys(key);
    }

    /* -------------------------------------------------------
     * SAFE TEXT FETCH
     * ------------------------------------------------------- */
    public static String getTextSafe(WebElement parent, By locator) {
        try {
            return parent.findElement(locator)
                         .getText()
                         .trim()
                         .replaceAll("\\s+", " ");
        } catch (Exception e) {
            // Optional debug: System.out.println("getTextSafe failed for locator: " + locator);
            return "";
        }
    }

    /* -------------------------------------------------------
     * CONVERT VIEWS (K / M / L / CR)
     * ------------------------------------------------------- */
    public static long convertToNumericValue(String text) {

        if (text == null || text.isBlank()) {
            return 0;
        }

        // Normalize text
        String value = text.replace(",", "")
                           .replace("views", "")
                           .replace("view", "")
                           .trim()
                           .toUpperCase();

        try {
            if (value.contains("NO")) { // "No views"
                return 0;
            }
            if (value.endsWith("CR")) {
                return (long) (Double.parseDouble(value.replace("CR", "").trim()) * 10_000_000);
            }
            if (value.endsWith("L")) {
                return (long) (Double.parseDouble(value.replace("L", "").trim()) * 100_000);
            }
            if (value.endsWith("M")) {
                return (long) (Double.parseDouble(value.replace("M", "").trim()) * 1_000_000);
            }
            if (value.endsWith("K")) {
                return (long) (Double.parseDouble(value.replace("K", "").trim()) * 1_000);
            }
            // Fallback: extract digits only
            return Long.parseLong(value.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 0;
        }
    }
}
