package com.nordstrom.automation.selenium.junit;

import java.nio.file.Path;
import java.util.Optional;

import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.nordstrom.automation.selenium.core.DriverManager;
import com.nordstrom.automation.selenium.utility.BrowserLogUtils;
import com.nordstrom.automation.junit.ArtifactType;

/**
 * This class implements the artifact type for browser log capture.
 * 
 * @see BrowserLogUtils
 * @since [next-major]
 */
public class BrowserLogArtifact extends ArtifactType {
    
    private static final String ARTIFACT_PATH = "browser-logs";
    private static final Logger LOGGER = LoggerFactory.getLogger(BrowserLogArtifact.class);
    
    /**
     * {@inheritDoc}
     */
    @Override
    public boolean canGetArtifact(final Object instance) {
        Optional<WebDriver> optDriver = DriverManager.nabDriver(instance);
        return BrowserLogUtils.canGetArtifact(optDriver, LOGGER);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public byte[] getArtifact(final Object instance, final Throwable reason) {
        return DriverManager.nabDriver(instance)
                .map(driver -> BrowserLogUtils.getArtifact(Optional.of(driver), reason, LOGGER))
                .orElse(new byte[0]);
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public Path getArtifactPath(final Object instance) {
        return super.getArtifactPath(instance).resolve(ARTIFACT_PATH);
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
