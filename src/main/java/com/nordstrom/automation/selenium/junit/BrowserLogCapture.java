package com.nordstrom.automation.selenium.junit;

import com.nordstrom.automation.junit.ArtifactCollector;

/**
 * This class uses the {@link ArtifactCollector} to implement a browser log capturing test watcher.
 * 
 * @since [next-major]
 */
public class BrowserLogCapture extends ArtifactCollector<BrowserLogArtifact> {
    
    /**
     * This constructor provides a {@link BrowserLogArtifact} object to the {@link ArtifactCollector}.
     * 
     * @param instance JUnit test class instance
     */
    public BrowserLogCapture(final Object instance) {
        super(instance, new BrowserLogArtifact());
    }

}
