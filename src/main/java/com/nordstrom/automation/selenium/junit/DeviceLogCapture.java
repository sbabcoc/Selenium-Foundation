package com.nordstrom.automation.selenium.junit;

import com.nordstrom.automation.junit.ArtifactCollector;

/**
 * This class uses the {@link ArtifactCollector} to implement a device log capturing test watcher.
 * 
 * @since [next-major]
 */
public class DeviceLogCapture extends ArtifactCollector<DeviceLogArtifact> {
    
    /**
     * This constructor provides a {@link DeviceLogArtifact} object to the {@link ArtifactCollector}.
     * 
     * @param instance JUnit test class instance
     */
    public DeviceLogCapture(final Object instance) {
        super(instance, new DeviceLogArtifact());
    }

}
