package com.nordstrom.automation.selenium.jupiter;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.logging.Level;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.HasCapabilities;
import org.openqa.selenium.UnsupportedCommandException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.logging.LogEntries;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.Logs;

import com.nordstrom.automation.selenium.AbstractSeleniumConfig.SeleniumSettings;

/**
 * Direct unit tests for {@link DeviceLogArtifact} - same style as {@code BrowserLogArtifactTest}.
 */
class DeviceLogArtifactTest {

    private interface MockableDriver extends WebDriver, HasCapabilities { }

    private static final String KEY = SeleniumSettings.APPIUM_DEVICE_LOGS.key();

    private final DeviceLogArtifact artifact = new DeviceLogArtifact();
    private final MockableDriver driver = mock(MockableDriver.class);
    private final Logs logs = mock(Logs.class);
    private String saved;

    @BeforeEach
    void enableCapture() {
        saved = System.getProperty(KEY);
        System.setProperty(KEY, "true");
    }

    @AfterEach
    void restoreSetting() {
        if (saved != null) {
            System.setProperty(KEY, saved);
        } else {
            System.clearProperty(KEY);
        }
    }

    private ArtifactTestFixture liveSession(String automationName) {
        WebDriver.Options options = mock(WebDriver.Options.class);
        Capabilities caps = mock(Capabilities.class);
        when(caps.getCapability("appium:automationName")).thenReturn(automationName);
        when(driver.getCapabilities()).thenReturn(caps);
        when(driver.manage()).thenReturn(options);
        when(options.logs()).thenReturn(logs);

        ArtifactTestFixture fixture = new ArtifactTestFixture();
        fixture.setDriver(driver);
        return fixture;
    }

    private void verifyCapture(String automationName, String logType) {
        ArtifactTestFixture fixture = liveSession(automationName);
        when(logs.get(logType)).thenReturn(new LogEntries(Arrays.asList(
                new LogEntry(Level.ALL, 0L, "first"), new LogEntry(Level.ALL, 0L, "second"))));

        assertTrue(artifact.canGetArtifact(fixture));
        assertEquals("first\nsecond\n", new String(artifact.getArtifact(fixture, null), StandardCharsets.UTF_8));
    }

    @Test
    void androidEnginesProvideLogcat() {
        verifyCapture("UiAutomator2", "logcat");
        verifyCapture("Espresso", "logcat");
    }

    @Test
    void iosEngineProvidesSyslog() {
        verifyCapture("XCUITest", "syslog");
    }

    @Test
    void nothingIsRequestedWhenCaptureIsDisabled() {
        System.setProperty(KEY, "false");
        ArtifactTestFixture fixture = new ArtifactTestFixture();
        fixture.setDriver(driver);

        assertFalse(artifact.canGetArtifact(fixture));
        assertArrayEquals(new byte[0], artifact.getArtifact(fixture, null));
        verifyNoInteractions(driver);
    }

    @Test
    void otherDriversReportUnableToCapture() {
        for (String automationName : new String[] { null, "Mac2", "Windows" }) {
            ArtifactTestFixture fixture = liveSession(automationName);
            assertFalse(artifact.canGetArtifact(fixture));
            assertArrayEquals(new byte[0], artifact.getArtifact(fixture, null));
        }
        verifyNoInteractions(logs);
    }

    @Test
    void retrievalFailureReturnsEmptyArtifact() {
        ArtifactTestFixture fixture = liveSession("Espresso");
        when(logs.get("logcat")).thenThrow(new UnsupportedCommandException("unknown command"))
                .thenThrow(new WebDriverException("logcat hasn't started"));

        assertArrayEquals(new byte[0], artifact.getArtifact(fixture, null));
        assertArrayEquals(new byte[0], artifact.getArtifact(fixture, null));
    }

    @Test
    void deadSessionReportsUnableToCapture() {
        when(driver.getCapabilities()).thenThrow(new WebDriverException("session terminated"));
        ArtifactTestFixture fixture = new ArtifactTestFixture();
        fixture.setDriver(driver);

        assertFalse(artifact.canGetArtifact(fixture));
        assertArrayEquals(new byte[0], artifact.getArtifact(fixture, null));
    }

    @Test
    void noDriverPresentReportsUnableToCapture() {
        assertFalse(artifact.canGetArtifact(new ArtifactTestFixture()));
    }
}
