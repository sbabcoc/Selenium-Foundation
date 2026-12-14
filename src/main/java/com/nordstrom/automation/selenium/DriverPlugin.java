package com.nordstrom.automation.selenium;

import java.lang.reflect.Constructor;
import java.util.Map;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import net.bytebuddy.implementation.Implementation;

/**
 * This interface defines the contract for driver plug-in objects.
 */
public interface DriverPlugin {
    
    /**
     * Get name of browser supported by this plug-in.
     * 
     * @return browser name
     */
    String getBrowserName();
    
    /**
     * Get driver "personalities" provided by this plug-in.
     * 
     * @return named collection of capabilities records
     */
    Map<String, String> getPersonalities();
    
    /**
     * Get constructor for this driver's {@link WebDriver} implementation.
     * <p>
     * <b>NOTE</b>: This is only needed for implementations that require driver-specific implementation.
     * <p>
     * <b>NOTE</b>: The returned constructor must accept {@code (URL, Capabilities)}. As of Appium Java client
     * 11, Appium drivers no longer extend {@code RemoteWebDriver}, so the bound here is {@link WebDriver}.
     * 
     * @param <T> constructor type parameter
     * @param desiredCapabilities desired capabilities for the driver
     * @return constructor for driver-specific {@link WebDriver} implementation
     */
    <T extends WebDriver> Constructor<T> getRemoteWebDriverCtor(Capabilities desiredCapabilities);
    
    /**
     * Get default constructor for this driver's {@link WebElement} implementation.
     * <p>
     * <b>NOTE</b>: This is only needed for implementations that use non-default constructors.
     * 
     * @param driver target driver instance
     * @param refClass class of {@code WebDriver} implementation
     * @return default constructor implementation
     */
    Implementation getWebElementCtor(WebDriver driver, Class<? extends WebElement> refClass);
    
}
