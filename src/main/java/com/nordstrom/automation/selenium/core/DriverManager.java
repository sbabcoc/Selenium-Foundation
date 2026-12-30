package com.nordstrom.automation.selenium.core;

import java.lang.reflect.Method;
import java.net.URL;
import java.time.Duration;
import java.util.Optional;
import java.util.function.Function;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriver.Timeouts;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.remote.SessionId;
import org.openqa.selenium.support.ui.FluentWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.nordstrom.automation.selenium.AbstractSeleniumConfig.SeleniumSettings;
import com.nordstrom.automation.selenium.AbstractSeleniumConfig.WaitType;
import com.nordstrom.automation.selenium.SeleniumConfig;
import com.nordstrom.automation.selenium.annotations.InitialPage;
import com.nordstrom.automation.selenium.annotations.NoDriver;
import com.nordstrom.automation.selenium.annotations.PageUrl;
import com.nordstrom.automation.selenium.interfaces.DriverProvider;
import com.nordstrom.automation.selenium.model.Page;

/**
 * This TestNG listener performs several basic functions related to driver session management:
 * <ul>
 *     <li>Manage Selenium driver lifetime.</li>
 *     <li>For local execution, manage a local instance of Selenium Grid.</li>
 *     <li>Store and dispense the driver instance created for the test.</li>
 *     <li>Manage configured driver timeout intervals.</li>
 *     <li>If an initial page class is specified:
 *         <ul>
 *             <li>Open the initial page based on its {@link PageUrl} annotation.</li>
 *             <li>Store the page object for subsequent dispensing to the test.</li>
 *         </ul>
 *     </li>
 * </ul>
 * 
 * @see GridUtility
 */
public final class DriverManager {

    private static final Logger LOGGER = LoggerFactory.getLogger(DriverManager.class);

    /**
     * Private constructor to prevent instantiation.
     */
    private DriverManager() {
        throw new AssertionError("DriverManager is a static utility class that cannot be instantiated");
    }
    
    /**
     * Perform pre-suite processing, launching the local Selenium Grid.
     * <p>
     * <b>NOTE</b>: If the Grid is disabled ({@link SeleniumSettings#GRID_ENABLED}), this method does nothing.
     * <p>
     * <b>NOTE</b>: If no hub host or port is configured, no Grid is used: this method logs a warning
     * and does nothing. Test classes that implement {@link DriverProvider} can run in this configuration;
     * requests to acquire a Grid-managed driver will fail with a descriptive {@link IllegalStateException}.
     * <p>
     * <b>NOTE</b>: If the configured hub URL specifies a local host, this method triggers lazy Grid
     * creation via the registered factory (supplied by {@code selenium-grid-manager}, if present).
     * If a remote hub URL is configured, this method does nothing - the remote Grid is assumed to
     * already be active.
     */
    public static void onStart() {
        onStart(SeleniumConfig.getConfig());
    }
    
    /**
     * Perform pre-suite processing with the specified configuration.
     * 
     * @param config {@link SeleniumConfig} object
     * @see #onStart()
     */
    static void onStart(final SeleniumConfig config) {
        if (!config.isGridEnabled()) {
            LOGGER.warn("Selenium Grid is disabled ({}=false); no Grid will be launched or contacted",
                    SeleniumSettings.GRID_ENABLED.key());
            return;
        }
        URL hubUrl = config.getHubUrl();
        if (hubUrl == null) {
            LOGGER.warn("No Selenium Grid hub is configured (specify {} or {}); drivers cannot be acquired from a Grid",
                    SeleniumSettings.HUB_HOST.key(), SeleniumSettings.HUB_PORT.key());
        } else if (GridUtility.isLocalHost(hubUrl)) {
            config.getSeleniumGrid();
        }
    }
    
    /**
     * Perform pre-invocation processing:
     * <ul>
     *     <li>Ensure that a driver instance has been created for the test.</li>
     *     <li>Store the driver instance for subsequent dispensing.</li>
     *     <li>Manage configured driver timeout intervals.</li>
     *     <li>If specified, open the initial page, storing the page object for subsequent dispensing.</li>
     * </ul>
     * 
     * @param obj test class instance
     * @param method test method
     */
    public static void beforeInvocation(final Object obj, final Method method) {
        if (!(obj instanceof TestBase)) {
            return;
        }
        
        WebDriver driver = null;
        boolean getDriver = false;
        TestBase instance = (TestBase) obj;
        
        // get driver supplied by preceding phase
        Optional<WebDriver> optDriver = instance.nabDriver();
        // get @InitialPage from invoked method
        InitialPage initialPage = method.getAnnotation(InitialPage.class);
        
        // if invoked method is @Test
        if (instance.isTest(method)) {
            // get driver if @NoDriver is absent
            getDriver = (null == method.getAnnotation(NoDriver.class));
            
            // if getting a driver
            if (getDriver) {
                // if method lacks @InitialPage and none specified by @BeforeMethod
                if ((initialPage == null) && !instance.hasInitialPage()) {
                    // get @InitialPage from class that declares invoked method
                    initialPage = method.getDeclaringClass().getAnnotation(InitialPage.class);
                }
            // otherwise, if driver supplied by @BeforeMethod
            } else if (optDriver.isPresent()) {
                // close active driver
                optDriver = closeDriver(instance);
            }
        // otherwise, if invoked method is @Before...
        } else if (instance.isBeforeMethod(method) || instance.isBeforeClass(method)) {
            // determine if driver is needed
            getDriver = (initialPage != null);
        }
        
        // if getting a driver
        if (getDriver) {
            // if driver already acquired
            if (optDriver.isPresent()) {
                driver = optDriver.get();
            } else {
                long prior = System.currentTimeMillis();
                driver = injectDriver(instance, method);
                instance.setDriver(driver);
                if (instance.isTest(method)) {
                    long after = System.currentTimeMillis();
                    instance.adjustTimeout(after - prior);
                }
            }
            
            // if initial page spec'd
            if (initialPage != null) {
                SeleniumConfig config = SeleniumConfig.getConfig();
                Page page = Page.openInitialPage(initialPage, driver, config.getTargetUri());
                instance.setInitialPage(page);
            }
        }
        
        instance.activatePlatform(driver);
    }

    /**
     * Perform post-invocation processing:
     * <ul>
     *     <li>If indicated, close the driver that was acquired for this method.</li>
     * </ul>
     * 
     * @param obj test class instance
     * @param method test method
     */
    public static void afterInvocation(final Object obj, final Method method) {
        if (obj instanceof TestBase) {
            TestBase instance = (TestBase) obj;
            if (!(instance.isTest(method) || instance.isBeforeMethod(method))) {
                closeDriver(instance);
            }
        }
    }

    /**
     * Perform post-suite processing, shutting down the local Selenium Grid.
     */
    public static void onFinish() {
        SeleniumConfig config = SeleniumConfig.getConfig();
        try {
            config.shutdownGrid();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Inject new driver session into the indicated test context.
     * 
     * @param instance test class instance
     * @param method test method <br>
     * <b>NOTE</b>: May be {@code null} if the test class isn't a {@link DriverProvider}.
     * @return new driver session
     */
    public static WebDriver injectDriver(TestBase instance, final Method method) {
        SeleniumConfig config = SeleniumConfig.getConfig();
        long timeOutInSeconds = config.getLong(SeleniumSettings.HOST_TIMEOUT.key());
        DriverSessionWait wait = new DriverSessionWait(instance, timeOutInSeconds);
        wait.ignoring(WebDriverException.class);
        WebDriver driver = wait.until(driverIsAcquired(method));
        setDriverTimeouts(driver, config);
        driver = RobustDriverFactory.wrapDriver(driver);
        instance.setDriver(driver);
        return driver;
    }

    /**
     * Set configured timeout intervals in the specified driver.
     * 
     * @param driver driver object in which to configure timeout intervals
     * @param config configuration object that specifies timeout intervals
     */
    public static void setDriverTimeouts(final WebDriver driver, final SeleniumConfig config) {
        Timeouts timeouts = driver.manage().timeouts();
        WebDriverUtils.implicitlyWait(timeouts, Duration.ofSeconds(WaitType.IMPLIED.getInterval(config)));
        WebDriverUtils.pageLoadTimeout(timeouts, Duration.ofSeconds(WaitType.PAGE_LOAD.getInterval(config)));
    }
    
    /**
     * If present, get the driver for the specified test class instance.
     * 
     * @param obj test class instance
     * @return (optional) driver from the specified test result
     */
    public static Optional<WebDriver> nabDriver(final Object obj) {
        if (obj instanceof TestBase) {
            return ((TestBase) obj).nabDriver();
        } else {
            return Optional.empty();
        }
    }
    
    /**
     * Determine if a driver is present in the specified test class instance.
     * 
     * @param obj test class instance
     * @return 'true' if a driver is present; otherwise 'false'
     */
    public static boolean hasDriver(final Object obj) {
        return nabDriver(obj).isPresent();
    }
    
    /**
     * Get the remote session ID of the specified driver.<br>
     * <b>NOTE</b>: The session ID will be 'null' if no remote session is associated with the specified driver.<br>
     * <b>NOTE</b>: Drivers that aren't a {@link RemoteWebDriver} but expose a public {@code getSessionId()}
     * method (e.g. Appium drivers as of Java client 11) are also supported. If the specified driver provides
     * neither, an empty {@link Optional} is returned.
     * 
     * @param driver driver object
     * @return optional session ID (see NOTES) 
     */
    public static Optional<SessionId> getSessionId(final WebDriver driver) {
        WebDriver realDriver = RobustDriverFactory.unwrap(driver);
        if (realDriver instanceof RemoteWebDriver) {
            SessionId sessionId = ((RemoteWebDriver) realDriver).getSessionId();
            return Optional.of(sessionId);
        }
        // Appium Java client 11+: AppiumDriver isn't a RemoteWebDriver, and its 'getSessionId()' returns
        // 'io.appium.java_client.remote.SessionId'; reached reflectively to avoid a core dependency on it
        try {
            Object sessionId = realDriver.getClass().getMethod("getSessionId").invoke(realDriver);
            if (sessionId != null) {
                return Optional.of(new SessionId(sessionId.toString()));
            }
        } catch (ReflectiveOperationException | SecurityException eaten) {
            // nothing to do here
        }
        return Optional.empty();
    }

    /**
     * Close the Selenium driver attached to the specified test class instance.
     * 
     * @param obj test class instance
     * @return an empty {@link Optional} object
     */
    public static Optional<WebDriver> closeDriver(final Object obj) {
        Optional<WebDriver> optDriver = nabDriver(obj);
        if (optDriver.isPresent()) {
            WebDriver driver = optDriver.get();
            
            try {
                ((JavascriptExecutor) driver).executeScript("window.stop();");
            } catch (WebDriverException | UnsupportedOperationException eaten) {
                // Let's make sure our graceful shutdown process doesn't cause failures.
            }
            
            try {
                driver.switchTo().alert().dismiss();
            } catch (WebDriverException eaten) {
                // The driver throws an exception if no alert is present. This is normal and unavoidable.
            }
            
            ((TestBase) obj).setInitialPage(null);
            ((TestBase) obj).setDriver(null);
            optDriver = Optional.empty();
            driver.quit();
        }
        
        return optDriver;
    }
    
    /**
     * Returns a 'wait' proxy that acquires a driver session.
     * 
     * @param method test method
     * @return new driver session
     * @throws WebDriverException If acquisition attempt fails.
     */
    private static Function<TestBase, WebDriver> driverIsAcquired(final Method method) {
        return new Function<TestBase, WebDriver>() {
            
            /**
             * {@inheritDoc}
             */
            @Override
            public WebDriver apply(final TestBase instance) {
                // if test class provides its own drivers
                if (instance instanceof DriverProvider) {
                    return ((DriverProvider) instance).provideDriver(method);
                } else {
                    return GridUtility.getDriver();
                }
            }
            
            /**
             * {@inheritDoc}
             */
            @Override
            public String toString() {
                return "driver to be aquired";
            }
        };
    }
    
    /**
     * This class extends {@link FluentWait}, specifying {@link TestBase} as the type parameter. This 'wait' object
     * will repeatedly apply specified 'wait' proxies until they complete successfully or the specified timeout has
     * expired, pausing 500 mS between iterations.
     */
    public static class DriverSessionWait extends FluentWait<TestBase> {
        
        /**
         * Constructor for driver session 'wait' object
         * 
         * @param context Selenium Foundation test class object
         * @param timeOutInSeconds 'wait' timeout in seconds
         */
        public DriverSessionWait(final TestBase context, final long timeOutInSeconds) {
            super(context);
            withTimeout(Duration.ofSeconds(timeOutInSeconds));
        }
    }
}
