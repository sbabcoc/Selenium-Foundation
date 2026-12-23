package com.nordstrom.automation.selenium.listeners;

import com.nordstrom.automation.testng.ArtifactCollector;

/**
 * This class uses the {@link ArtifactCollector} to implement a device log capturing listener.
 * 
 * @since [next-major]
 */
public class DeviceLogCapture extends ArtifactCollector<DeviceLogArtifact> {
    
    /**
     * This constructor provides a {@link DeviceLogArtifact} object to the {@link ArtifactCollector}.
     */
    public DeviceLogCapture() {
        super(new DeviceLogArtifact());
    }

}
