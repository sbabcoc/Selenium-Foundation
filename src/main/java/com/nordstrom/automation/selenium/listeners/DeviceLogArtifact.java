package com.nordstrom.automation.selenium.listeners;

import java.nio.file.Path;
import java.util.Optional;

import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestResult;
import org.testng.Reporter;

import com.nordstrom.automation.selenium.core.DriverManager;
import com.nordstrom.automation.selenium.utility.DeviceLogUtils;
import com.nordstrom.automation.testng.ArtifactType;

/**
 * This class implements the artifact type for device log capture.
 * 
 * @see DeviceLogUtils
 * @since [next-major]
 */
public class DeviceLogArtifact extends ArtifactType {
    
    private static final String ARTIFACT_PATH = "device-logs";
    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceLogArtifact.class);
    
    /**
     * {@inheritDoc}
     */
    @Override
    public boolean canGetArtifact(final ITestResult result) {
        // ensure current test result is set
        Reporter.setCurrentTestResult(result);
        Optional<WebDriver> optDriver = DriverManager.nabDriver(result.getInstance());
        return DeviceLogUtils.canGetArtifact(optDriver, LOGGER);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public byte[] getArtifact(ITestResult result) {
        // ensure current test result is set
        Reporter.setCurrentTestResult(result);
        return DriverManager.nabDriver(result.getInstance())
                .map(driver -> DeviceLogUtils.getArtifact(Optional.of(driver), result.getThrowable(), LOGGER))
                .orElse(new byte[0]);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Path getArtifactPath(final ITestResult result) {
        return super.getArtifactPath(result).resolve(ARTIFACT_PATH);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public String getArtifactExtension() {
        return "log";
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Logger getLogger() {
        return LOGGER;
    }
    
}
