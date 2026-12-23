package com.nordstrom.automation.selenium.junit;

import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;
import java.nio.file.Path;
import java.util.Optional;

import org.junit.Test;

import com.nordstrom.automation.selenium.annotations.InitialPage;
import com.nordstrom.automation.selenium.examples.ExamplePage;
import com.nordstrom.automation.selenium.examples.JUnitTargetRoot;
import com.nordstrom.automation.selenium.utility.DeviceLogUtils;
import com.nordstrom.common.file.PathUtils;

@InitialPage(ExamplePage.class)
public class DeviceLogCaptureTest extends JUnitTargetRoot {
    
    @Test
    public void testDeviceLogCapture() {
        DeviceLogCapture collector = deviceLogCapture;
        assumeTrue(DeviceLogUtils.canGetArtifact(nabDriver(), null));
        Optional<Path> optArtifactPath = collector.captureArtifact(null);
        assertTrue(optArtifactPath.isPresent());
    }

    @Override
    public String getOutputDirectory() {
        return PathUtils.ReportsDirectory.ARTIFACT.getPath().toString();
    }

}
