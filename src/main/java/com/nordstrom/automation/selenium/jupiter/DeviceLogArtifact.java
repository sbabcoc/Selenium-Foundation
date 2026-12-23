package com.nordstrom.automation.selenium.jupiter;

import java.nio.file.Path;
import java.util.Optional;

import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.nordstrom.automation.jupiter.ArtifactType;
import com.nordstrom.automation.selenium.core.DriverManager;
import com.nordstrom.automation.selenium.utility.DeviceLogUtils;

/**
 * This class implements the artifact type for device log capture.
 * 
 * @see DeviceLogUtils
 * @since [next-major]
 */
public class DeviceLogArtifact extends ArtifactType {

    private static final String ARTIFACT_PATH = "device-logs";
    private static final Logger LOGGER = LoggerFactory.getLogger(DeviceLogArtifact.class);

    @Override
    public boolean canGetArtifact(final Object instance) {
        Optional<WebDriver> optDriver = DriverManager.nabDriver(instance);
        return DeviceLogUtils.canGetArtifact(optDriver, LOGGER);
    }

    @Override
    public byte[] getArtifact(final Object instance, final Throwable reason) {
        return DriverManager.nabDriver(instance)
                .map(driver -> DeviceLogUtils.getArtifact(Optional.of(driver), reason, LOGGER))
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
