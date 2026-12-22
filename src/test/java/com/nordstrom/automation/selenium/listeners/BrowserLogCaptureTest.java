package com.nordstrom.automation.selenium.listeners;

import static com.nordstrom.automation.selenium.core.BrowserLogTestCore.containsMarker;
import static com.nordstrom.automation.selenium.core.BrowserLogTestCore.isDesktopChromium;
import static com.nordstrom.automation.selenium.core.BrowserLogTestCore.writeMarker;
import static org.testng.Assert.assertTrue;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

import org.testng.Reporter;
import org.testng.SkipException;
import org.testng.annotations.Test;

import com.nordstrom.automation.selenium.annotations.InitialPage;
import com.nordstrom.automation.selenium.examples.ExamplePage;
import com.nordstrom.automation.selenium.examples.TestNgTargetRoot;

@InitialPage(ExamplePage.class)
public class BrowserLogCaptureTest extends TestNgTargetRoot {
    
    @Test
    public void testBrowserLogCapture() throws IOException {
        BrowserLogCapture collector = getLinkedListener(BrowserLogCapture.class);
        if (isDesktopChromium(getDriver())) {
            writeMarker(getDriver());
            Optional<Path> optArtifactPath = collector.captureArtifact(Reporter.getCurrentTestResult());
            assertTrue(optArtifactPath.isPresent());
            assertTrue(containsMarker(optArtifactPath.get()));
        } else {
            throw new SkipException("This driver is not able to capture browser logs."); 
        }
    }

}
