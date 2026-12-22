package com.nordstrom.automation.selenium.jupiter;

import java.nio.file.Path;
import java.util.Optional;

import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.nordstrom.automation.jupiter.ArtifactType;
import com.nordstrom.automation.selenium.core.DriverManager;
import com.nordstrom.automation.selenium.utility.BrowserLogUtils;

/**
 * This class implements the artifact type for browser log capture.
 * 
 * @see BrowserLogUtils
 * @since [next-major]
 */
public class BrowserLogArtifact extends ArtifactType {

    private static final String ARTIFACT_PATH = "browser-logs";
    private static final Logger LOGGER = LoggerFactory.getLogger(BrowserLogArtifact.class);

    @Override
    public boolean canGetArtifact(final Object instance) {
        Optional<WebDriver> optDriver = DriverManager.nabDriver(instance);
        return BrowserLogUtils.canGetArtifact(optDriver, LOGGER);
    }

    @Override
    public byte[] getArtifact(final Object instance, final Throwable reason) {
        return DriverManager.nabDriver(instance)
                .map(driver -> BrowserLogUtils.getArtifact(Optional.of(driver), reason, LOGGER))
                .orElse(new byte[0]);
    }

    @Override
    public Path getArtifactPath(final Object instance) {
        return super.getArtifactPath(instance).resolve(ARTIFACT_PATH);
    }

    @Override
    public String getArtifactExtension() {
        return "log";
    }

    @Override
    public Logger getLogger() {
        return LOGGER;
    }
}
