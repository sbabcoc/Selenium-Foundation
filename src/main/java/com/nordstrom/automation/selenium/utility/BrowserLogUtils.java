package com.nordstrom.automation.selenium.utility;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.InvalidArgumentException;
import org.openqa.selenium.UnsupportedCommandException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;
import org.slf4j.Logger;

import com.nordstrom.automation.selenium.core.TestBase;
import com.nordstrom.automation.selenium.core.WebDriverUtils;

/**
 * This utility class contains low-level methods that support browser log artifact capture.
 * <p>
 * Logs are acquired via {@code driver.manage().logs()}, which is available in both Selenium 3 and Selenium 4.
 * The remote end point behind this interface isn't part of the W3C WebDriver specification. It's implemented by
 * the Chromium-based drivers (Chrome and Edge) and by the Appium XCUITest driver (Safari and web views on iOS);
 * drivers that don't implement it produce no artifact.
 * <p>
 * <b>NOTE</b>: The XCUITest driver only records the Safari console if the {@code appium:showSafariConsoleLog}
 * capability is specified. Either value enables log retrieval; {@code true} also adds the console output to the
 * Appium server log.
 * <p>
 * <b>NOTE</b>: Retrieving the browser log <b>drains</b> it. Each capture contains only the entries that were
 * recorded since the preceding retrieval.
 * 
 * @since 40.2.0
 */
public final class BrowserLogUtils {
    
    private static final String XCUITEST_ENGINE = "XCUITest";
    private static final String SAFARI_CONSOLE = "safariConsole";
    private static final String SAFARI_CONSOLE_CAPABILITY = "showSafariConsoleLog";
    
    /**
     * Private constructor to prevent instantiation.
     */
    private BrowserLogUtils() {
        throw new AssertionError("BrowserLogUtils is a static utility class that cannot be instantiated");
    }
    
    /**
     * Determine if the specified driver is a candidate for browser log capture.
     * <p>
     * <b>NOTE</b>: This method only verifies that a live session is present. It can't determine if the driver
     * implements log retrieval: reading the log to find out would discard its entries, and the available log types
     * reported to Selenium 3 clients omit {@code browser} even for drivers that support it.
     * 
     * @param optDriver optional web driver object
     * @param logger SLF4J logger object; may be 'null'
     * @return 'true' if a live driver session is present; otherwise 'false'
     */
    public static boolean canGetArtifact(final Optional<WebDriver> optDriver, final Logger logger) {
        if (!optDriver.isPresent()) return false;
        
        WebDriver driver = optDriver.get();
        if (driver instanceof HasCapabilities
                && !TestBase.invokeSafely(((HasCapabilities) driver)::getCapabilities).isPresent()) {
            if (logger != null) logger.warn("Driver session appears to be dead; cannot capture browser log.");
            return false;
        }
        return true;
    }
    
    /**
     * Produce the browser log from the specified driver, one line per entry:
     * <pre>{@code <ISO-8601 timestamp> [<level>] <message>}</pre>
     * 
     * @param optDriver optional web driver object
     * @param reason impetus for capture request; may be 'null'
     * @param logger SLF4J logger object; may be 'null'
     * @return browser log; if the log is empty, unsupported, or can't be captured, an empty byte array is returned
     */
    public static byte[] getArtifact(
                    final Optional<WebDriver> optDriver, final Throwable reason, final Logger logger) {
        
        if (!canGetArtifact(optDriver, logger)) return new byte[0];
        
        WebDriver driver = optDriver.get();
        boolean isXCUITest = isXCUITest(driver);
        
        try {
            StringBuilder builder = new StringBuilder();
            for (LogEntry entry : driver.manage().logs().get(isXCUITest ? SAFARI_CONSOLE : LogType.BROWSER)) {
                String message = entry.getMessage();
                builder.append(Instant.ofEpochMilli(entry.getTimestamp()))
                        .append(" [").append(entry.getLevel()).append("] ")
                        .append(isXCUITest ? formatSafariMessage(message) : message).append('\n');
            }
            return builder.toString().getBytes(UTF_8);
        } catch (UnsupportedCommandException | InvalidArgumentException | UnsupportedOperationException e) {
            if (logger != null) logger.info("This driver does not support browser log retrieval; skipping artifact.");
        } catch (WebDriverException e) {
            if (logger != null) {
                if (isXCUITest && String.valueOf(e.getMessage()).contains(SAFARI_CONSOLE_CAPABILITY)) {
                    logger.info("Safari console log isn't enabled; skipping artifact. To enable it, specify "
                            + "'{}' in the 'appium:options' capability.", SAFARI_CONSOLE_CAPABILITY);
                } else {
                    logger.warn("Failed to capture browser log artifact.", e);
                }
            }
        }
        return new byte[0];
    }
    
    /**
     * Determine if the specified driver is using the Appium XCUITest automation engine.
     * 
     * @param driver web driver object
     * @return 'true' if driver is using XCUITest; otherwise 'false'
     */
    private static boolean isXCUITest(final WebDriver driver) {
        Capabilities caps = WebDriverUtils.getCapabilities(driver);
        return (caps != null) && XCUITEST_ENGINE.equalsIgnoreCase(WebDriverUtils.getAutomationEngine(driver));
    }
    
    /**
     * Format the specified Safari console message, which is a serialized WebKit {@code ConsoleMessage} object:
     * <pre>{@code <url> <line>:<column> <text> [<additional arguments>]}</pre>
     * 
     * @param message Safari console message (JSON)
     * @return formatted message; if the message lacks the expected properties, it's returned as-is
     */
    private static String formatSafariMessage(final String message) {
        Map<String, Object> details = DataUtils.fromString(message, Map.class);
        if (details == null || details.get("text") == null) return message;
        
        StringBuilder builder = new StringBuilder();
        Object url = details.get("url");
        if (url != null && !url.toString().isEmpty()) {
            builder.append(url).append(' ');
            if (details.get("line") != null && details.get("column") != null) {
                builder.append(details.get("line")).append(':').append(details.get("column")).append(' ');
            }
        }
        builder.append(details.get("text"));
        
        // 'text' only includes the first argument of the console function call
        Object parameters = details.get("parameters");
        if (parameters instanceof List) {
            ((List<?>) parameters).stream().skip(1).filter(Map.class::isInstance).map(Map.class::cast)
                    .map(param -> param.containsKey("value") ? param.get("value") : param.get("description"))
                    .forEach(value -> builder.append(' ').append(value));
        }
        return builder.toString();
    }
}
