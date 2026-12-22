package com.nordstrom.automation.selenium.junit;

import static com.nordstrom.automation.selenium.core.BrowserLogTestCore.containsMarker;
import static com.nordstrom.automation.selenium.core.BrowserLogTestCore.isDesktopChromium;
import static com.nordstrom.automation.selenium.core.BrowserLogTestCore.writeMarker;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Optional;

import org.junit.Test;

import com.nordstrom.automation.selenium.annotations.InitialPage;
import com.nordstrom.automation.selenium.examples.ExamplePage;
import com.nordstrom.automation.selenium.examples.JUnitTargetRoot;
import com.nordstrom.common.file.PathUtils;

@InitialPage(ExamplePage.class)
public class BrowserLogCaptureTest extends JUnitTargetRoot {
    
    @Test
    public void testBrowserLogCapture() throws IOException {
        BrowserLogCapture collector = browserLogCapture;
        assumeTrue(isDesktopChromium(getDriver()));
        writeMarker(getDriver());
        Optional<Path> optArtifactPath = collector.captureArtifact(null);
        assertTrue(optArtifactPath.isPresent());
        assertTrue(containsMarker(optArtifactPath.get()));
    }

    @Override
    public String getOutputDirectory() {
        return PathUtils.ReportsDirectory.ARTIFACT.getPath().toString();
    }

}
