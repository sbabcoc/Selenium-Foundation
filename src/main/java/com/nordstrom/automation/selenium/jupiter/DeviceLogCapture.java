package com.nordstrom.automation.selenium.jupiter;

import com.nordstrom.automation.jupiter.ArtifactCollector;

/**
 * This class uses the {@link ArtifactCollector} to implement a device log capturing test watcher.
 * 
 * @since [next-major]
 */
public class DeviceLogCapture extends ArtifactCollector<DeviceLogArtifact> {

    /**
     * This constructor provides a {@link DeviceLogArtifact} object to the {@link ArtifactCollector}.
     * <p>
     * <b>NOTE</b>: Unlike JUnit Foundation's {@code ArtifactCollector}, Jupiter Foundation's version
     * takes no {@code instance} parameter - it reads the test instance directly from the
     * {@code ExtensionContext} passed to {@code testFailed(...)} rather than needing it captured at
     * construction time.
     */
    public DeviceLogCapture() {
        super(new DeviceLogArtifact());
    }

}
