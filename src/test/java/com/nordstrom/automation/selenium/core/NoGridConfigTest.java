package com.nordstrom.automation.selenium.core;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import java.net.MalformedURLException;
import java.net.URI;

import org.testng.annotations.Test;

import com.nordstrom.automation.selenium.AbstractSeleniumConfig.SeleniumSettings;
import com.nordstrom.automation.selenium.SeleniumConfig;

/**
 * Verifies behavior when Selenium Grid is disabled or no hub is configured, as for test classes that supply
 * their own drivers.
 */
public class NoGridConfigTest {
    
    private static SeleniumConfig gridEnabledNoHub() {
        SeleniumConfig config = mock(SeleniumConfig.class);
        when(config.isGridEnabled()).thenReturn(true);
        when(config.getHubUrl()).thenReturn(null);
        return config;
    }
    
    private static SeleniumConfig gridDisabled() throws MalformedURLException {
        SeleniumConfig config = mock(SeleniumConfig.class);
        when(config.isGridEnabled()).thenReturn(false);
        // a local hub URL would normally trigger a Grid launch
        when(config.getHubUrl()).thenReturn(URI.create("http://localhost:4444").toURL());
        return config;
    }
    
    @Test
    public void testOnStartWithoutHubDoesNotUseGrid() {
        SeleniumConfig config = gridEnabledNoHub();
        
        DriverManager.onStart(config);
        
        verify(config, never()).getSeleniumGrid();
    }
    
    @Test
    public void testOnStartWhenGridDisabledDoesNotUseGrid() throws MalformedURLException {
        SeleniumConfig config = gridDisabled();
        
        DriverManager.onStart(config);
        
        verify(config, never()).getSeleniumGrid();
    }
    
    @Test
    public void testGetSeleniumGridWhenGridDisabledFails() throws Exception {
        SeleniumConfig config = new SeleniumConfig();
        config.setProperty(SeleniumSettings.GRID_ENABLED.key(), "false");
        
        assertFalse(config.isGridEnabled());
        IllegalStateException e = expectThrows(IllegalStateException.class, config::getSeleniumGrid);
        
        assertTrue(e.getMessage().contains("Selenium Grid is disabled"), e.getMessage());
        assertTrue(e.getMessage().contains(SeleniumSettings.GRID_ENABLED.key()), e.getMessage());
    }
    
    @Test
    public void testGridEnabledByDefault() throws Exception {
        assertTrue(new SeleniumConfig().isGridEnabled());
    }
}
