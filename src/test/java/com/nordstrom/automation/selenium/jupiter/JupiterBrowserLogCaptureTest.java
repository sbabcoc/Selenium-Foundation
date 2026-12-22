package com.nordstrom.automation.selenium.jupiter;

import static com.nordstrom.automation.selenium.core.BrowserLogTestCore.containsMarker;
import static com.nordstrom.automation.selenium.core.BrowserLogTestCore.isDesktopChromium;
import static com.nordstrom.automation.selenium.core.BrowserLogTestCore.writeMarker;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.nordstrom.automation.selenium.annotations.InitialPage;
import com.nordstrom.automation.selenium.examples.ExamplePage;
import com.nordstrom.automation.selenium.examples.JupiterTargetRoot;
import com.nordstrom.common.file.PathUtils;

/**
 * Jupiter-native equivalent of {@code BrowserLogCaptureTest} - real, on-demand capture against a live
 * browser session, not a mocked one (see {@code BrowserLogArtifactTest} for the mocked-driver unit
 * tests covering the artifact logic itself in isolation).
 */
@InitialPage(ExamplePage.class)
public class JupiterBrowserLogCaptureTest extends JupiterTargetRoot {

    @Test
    public void testBrowserLogCapture() throws IOException {
        assumeTrue(isDesktopChromium(getDriver()));
        writeMarker(getDriver());
        Optional<Path> optArtifactPath = captureBrowserLog(null);
        assertTrue(optArtifactPath.isPresent());
        assertTrue(containsMarker(optArtifactPath.get()));
    }

    @Override
    public String getOutputDirectory() {
        return PathUtils.ReportsDirectory.ARTIFACT.getPath().toString();
    }
}
