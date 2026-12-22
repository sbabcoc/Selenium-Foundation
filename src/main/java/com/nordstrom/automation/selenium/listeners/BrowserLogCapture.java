package com.nordstrom.automation.selenium.listeners;

import com.nordstrom.automation.testng.ArtifactCollector;

/**
 * This class uses the {@link ArtifactCollector} to implement a browser log capturing listener.
 * 
 * @since 40.2.0
 */
public class BrowserLogCapture extends ArtifactCollector<BrowserLogArtifact> {
    
    /**
     * This constructor provides a {@link BrowserLogArtifact} object to the {@link ArtifactCollector}.
     */
    public BrowserLogCapture() {
        super(new BrowserLogArtifact());
    }

}
