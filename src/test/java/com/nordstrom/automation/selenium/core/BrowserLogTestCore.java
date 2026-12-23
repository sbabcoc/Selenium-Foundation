package com.nordstrom.automation.selenium.core;

import static java.nio.charset.StandardCharsets.UTF_8;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

/**
 * Framework-neutral support for the browser log capture tests.
 */
public class BrowserLogTestCore {

    /** message written to the browser console by {@link #writeMarker(WebDriver)} */
    public static final String MARKER = "browser log capture marker";

    private static final List<String> CHROMIUM = Arrays.asList("chrome", "chrome-headless-shell", "MicrosoftEdge", "msedge");

    private BrowserLogTestCore() {
        throw new AssertionError("BrowserLogTestCore is a static utility class that cannot be instantiated");
    }

    /**
     * Determine if the specified driver is a desktop Chromium session, which is known to support log retrieval.
     */
    public static boolean isDesktopChromium(final WebDriver driver) {
        Capabilities caps = ((HasCapabilities) driver).getCapabilities();
        return CHROMIUM.contains(String.valueOf(caps.getCapability("browserName")))
                && caps.getCapability("appium:automationName") == null
                && caps.getCapability("automationName") == null;
    }

    /**
     * Determine if the specified driver is an iOS Safari session.
     * <p>
     * <b>NOTE</b>: Log retrieval requires the {@code showSafariConsoleLog} option, which the project build file adds
     * when the {@code XCUITest.safari} personality is specified.
     */
    public static boolean isSafariOnIOS(final WebDriver driver) {
        return "XCUITest".equals(WebDriverUtils.getAutomationEngine(driver))
                && "Safari".equals(WebDriverUtils.getBrowserName(driver));
    }

    /**
     * Determine if the specified driver is expected to support browser log retrieval.
     */
    public static boolean canCaptureLog(final WebDriver driver) {
        return isDesktopChromium(driver) || isSafariOnIOS(driver);
    }

    /**
     * Write the marker to the browser console at a level that's recorded without explicit logging preferences.
     */
    public static void writeMarker(final WebDriver driver) {
        ((JavascriptExecutor) driver).executeScript("console.error(arguments[0]);", MARKER);
    }

    /**
     * Determine if the captured browser log contains the marker.
     */
    public static boolean containsMarker(final Path artifactPath) throws IOException {
        return new String(Files.readAllBytes(artifactPath), UTF_8).contains(MARKER);
    }
}
