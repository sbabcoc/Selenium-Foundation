package com.nordstrom.automation.selenium.utility;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.util.Locale;
import java.util.Optional;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.InvalidArgumentException;
import org.openqa.selenium.UnsupportedCommandException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.logging.LogEntry;
import org.slf4j.Logger;

import com.nordstrom.automation.selenium.AbstractSeleniumConfig.SeleniumSettings;
import com.nordstrom.automation.selenium.SeleniumConfig;
import com.nordstrom.automation.selenium.core.WebDriverUtils;

/**
 * This utility class contains low-level methods that support device log artifact capture.
 * <p>
 * Logs are acquired from Appium via {@code driver.manage().logs()}: {@code logcat} for Android (UiAutomator2 and
 * Espresso), and {@code syslog} for iOS (XCUITest). No other automation engine provides a device log.
 * <p>
 * <b>NOTE</b>: Device logs include output from the entire device, not just the application under test, and may
 * contain sensitive information. For this reason, capture is disabled by default. To enable it, set
 * {@link SeleniumSettings#APPIUM_DEVICE_LOGS APPIUM_DEVICE_LOGS} to {@code true}.
 * <p>
 * <b>NOTE</b>: Retrieving the device log <b>drains</b> it. Each capture contains only the entries that were
 * recorded since the preceding retrieval, up to the maximum retained by Appium.
 * 
 * @since [next-major]
 */
public final class DeviceLogUtils {
    
    /**
     * Private constructor to prevent instantiation.
     */
    private DeviceLogUtils() {
        throw new AssertionError("DeviceLogUtils is a static utility class that cannot be instantiated");
    }
    
    /**
     * Determine if device log capture is enabled, and the specified driver provides a device log.
     * 
     * @param optDriver optional web driver object
     * @param logger SLF4J logger object; may be 'null'
     * @return 'true' if device log can be captured; otherwise 'false'
     */
    public static boolean canGetArtifact(final Optional<WebDriver> optDriver, final Logger logger) {
        if (!SeleniumConfig.getConfig().getBoolean(SeleniumSettings.APPIUM_DEVICE_LOGS.key())) return false;
        return optDriver.isPresent() && getLogType(optDriver.get()).isPresent();
    }
    
    /**
     * Produce the device log from the specified driver, one line per entry.
     * <p>
     * <b>NOTE</b>: Entries are recorded as emitted by the device, which include their own timestamps and levels.
     * 
     * @param optDriver optional web driver object
     * @param reason impetus for capture request; may be 'null'
     * @param logger SLF4J logger object; may be 'null'
     * @return device log; if the log is empty, unsupported, or can't be captured, an empty byte array is returned
     */
    public static byte[] getArtifact(
                    final Optional<WebDriver> optDriver, final Throwable reason, final Logger logger) {
        
        if (!canGetArtifact(optDriver, logger)) return new byte[0];
        
        WebDriver driver = optDriver.get();
        try {
            StringBuilder builder = new StringBuilder();
            for (LogEntry entry : driver.manage().logs().get(getLogType(driver).get())) {
                builder.append(entry.getMessage()).append('\n');
            }
            return builder.toString().getBytes(UTF_8);
        } catch (UnsupportedCommandException | InvalidArgumentException | UnsupportedOperationException e) {
            if (logger != null) logger.info("This driver does not support device log retrieval; skipping artifact.");
        } catch (WebDriverException e) {
            if (logger != null) logger.warn("Failed to capture device log artifact.", e);
        }
        return new byte[0];
    }
    
    /**
     * Get the type of device log provided by the specified driver.
     * 
     * @param driver web driver object
     * @return (optional) device log type; empty if driver doesn't provide a device log or the session is dead
     */
    private static Optional<String> getLogType(final WebDriver driver) {
        Capabilities caps = WebDriverUtils.getCapabilities(driver);
        String engine = (caps != null) ? WebDriverUtils.getAutomationEngine(driver) : null;
        if (engine == null) return Optional.empty();
        
        switch (engine.toLowerCase(Locale.ROOT)) {
            case "uiautomator2":
            case "espresso":
                return Optional.of("logcat");
            case "xcuitest":
                return Optional.of("syslog");
            default:
                return Optional.empty();
        }
    }
}
