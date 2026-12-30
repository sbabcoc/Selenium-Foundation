package com.nordstrom.automation.selenium.core;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertTrue;
import static org.testng.Assert.expectThrows;

import org.testng.annotations.Test;

import com.nordstrom.automation.selenium.SeleniumConfig;

/**
 * Verifies behavior when no Selenium Grid hub is configured, as for test classes that supply their own drivers.
 */
public class NoGridConfigTest {
    
    @Test
    public void testOnStartWithoutHubDoesNotUseGrid() {
        SeleniumConfig config = mock(SeleniumConfig.class);
        when(config.getHubUrl()).thenReturn(null);
        
        DriverManager.onStart(config);
        
        verify(config, never()).getSeleniumGrid();
    }
    
    @Test
    public void testGetDriverWithoutHubFailsDescriptively() {
        SeleniumConfig config = mock(SeleniumConfig.class);
        when(config.getHubUrl()).thenReturn(null);
        
        IllegalStateException e = expectThrows(IllegalStateException.class, () -> GridUtility.getDriver(config));
        
        assertTrue(e.getMessage().contains("no hub is configured"), e.getMessage());
        assertTrue(e.getMessage().contains("DriverProvider"), e.getMessage());
        verify(config, never()).getSeleniumGrid();
    }
}
