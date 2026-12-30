package com.nordstrom.automation.selenium;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.FileSystemAlreadyExistsException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.ServiceLoader;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.commons.configuration2.io.FileHandler;
import org.apache.commons.configuration2.io.FileLocationStrategy;
import org.apache.commons.configuration2.io.FileLocator;
import org.apache.commons.configuration2.io.FileLocatorUtils;
import org.apache.commons.configuration2.io.FileSystem;
import org.apache.http.client.utils.URIBuilder;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.SearchContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.nordstrom.automation.selenium.core.ExceptionFactory;
import com.nordstrom.automation.selenium.core.GridManagerPlugin;
import com.nordstrom.automation.selenium.core.GridMonitorPlugin;
import com.nordstrom.automation.selenium.core.GridUtility;
import com.nordstrom.automation.selenium.core.SeleniumGrid;
import com.nordstrom.automation.selenium.support.SearchContextWait;
import com.nordstrom.automation.selenium.utility.HostUtils;
import com.nordstrom.automation.settings.SettingsCore;
import com.nordstrom.common.base.UncheckedThrow;
import com.nordstrom.common.file.PathUtils;
import com.nordstrom.common.uri.UriUtils;

/**
 * This class declares settings and methods related to WebDriver and Grid configuration for Selenium 3 and Selenium 4.
 */
public abstract class AbstractSeleniumConfig extends
                SettingsCore<AbstractSeleniumConfig.SeleniumSettings> {

    private static final String SETTINGS_FILE = "settings.properties";

    private static final String CAPS_MODS_SUFFIX = ".caps.mods";
    
    private static final String APPIUM_PATH = "APPIUM_BINARY_PATH";
    private static final String NODE_PATH = "NODE_BINARY_PATH";
    
    private static final Logger LOGGER = LoggerFactory.getLogger(SeleniumConfig.class);
    
    private static final String PERSONALITY = "\"nord:options\":{\"personality\":\"%s\"}";
    
    /**
     * This enumeration declares the settings that enable you to control the parameters used by
     * <b>Selenium Foundation</b>.
     * <p>
     * Each setting is defined by a constant name and System property key. Many settings also define
     * default values. Note that all of these settings can be overridden via the
     * {@code settings.properties} file and System property declarations.
     */
    public enum SeleniumSettings implements SettingsCore.SettingsAPI {
        /**
         * This setting specifies the path to the Selenium Foundation settings file.
         * <p>
         * <b>NOTE</b>: If unspecified, the default path {@code settings.properties} is used.
         * This setting can only be specified as a System property — it cannot be defined
         * within the settings file itself.
         * <p>
         * name: <b>selenium.settings.path</b><br>
         * default: <b>settings.properties</b>
         */
        SETTINGS_PATH("selenium.settings.path", "settings.properties"),
        
        /**
         * Scheme component for the {@link AbstractSeleniumConfig#getTargetUri target URI}.
         * <p>
         * name: <b>selenium.target.scheme</b><br>
         * default: <b>http</b>
         */
        TARGET_SCHEME("selenium.target.scheme", "http"),
        
        /**
         * Credentials component for the {@link AbstractSeleniumConfig#getTargetUri target URI}.
         * <p>
         * name: <b>selenium.target.creds</b><br>
         * default: {@code null}
         */
        TARGET_CREDS("selenium.target.creds", null),
        
        /**
         * Host component for the {@link AbstractSeleniumConfig#getTargetUri target URI}.
         * <p>
         * name: <b>selenium.target.host</b><br>
         * default: <b>localhost</b>
         */
        TARGET_HOST("selenium.target.host", "localhost"),
        
        /**
         * Port component for the {@link AbstractSeleniumConfig#getTargetUri target URI}.
         * <p>
         * name: <b>selenium.target.port</b><br>
         * default: {@code null}
         */
        TARGET_PORT("selenium.target.port", null),
        
        /**
         * Path component for the {@link AbstractSeleniumConfig#getTargetUri target URI}.
         * <p>
         * name: <b>selenium.target.path</b><br>
         * default: <b>/</b>
         */
        TARGET_PATH("selenium.target.path", "/"),
        
        /**
         * This setting specifies a path-delimited list of fully-qualified names of local <b>Selenium Grid</b> driver
         * plug-in classes.
         * <p>
         * <b>NOTE</b>: Defining a value for this setting overrides the <b>ServiceLoader</b> specification defined
         * by the associated provider configuration file (<i>com.nordstrom.automation.selenium.DriverPlugin</i>).
         * <p>
         * name: <b>selenium.grid.plugins</b><br>
         * default: {@code null}
         */
        GRID_PLUGINS("selenium.grid.plugins", null),
        
        /**
         * This setting specifies the fully-qualified name of the <b>GridLauncher</b> class, which provides a
         * command-line interface for configuring and launching <b>Selenium Grid</b> servers implemented in Java.
         * <p>
         * name: <b>selenium.grid.launcher</b><br>
         * default: (populated by {@link SeleniumConfig#getDefaults() getDefaults()})
         * <ul>
         *     <li>Selenium 3: <b>org.openqa.grid.selenium.GridLauncherV3</b></li>
         *     <li>Selenium 4: <b>org.openqa.selenium.grid.Bootstrap</b></li>
         * </ul>
         */
        GRID_LAUNCHER("selenium.grid.launcher", null),
        
        /**
         * This setting specifies a comma-delimited list of fully-qualified class names to add to the
         * built-in list of dependency context representatives used when assembling the classpath for
         * a detached grid/sidecar worker process. Supplements the built-in default list.
         * <p>
         * name: <b>selenium.dep.contexts.insert</b><br>
         * default: {@code null}
         *
         * @since 36.2.0
         */
        DEP_CONTEXTS_INSERT("selenium.dep.contexts.insert", null),

        /**
         * This setting specifies a comma-delimited list of fully-qualified class names to exclude from
         * the built-in list of dependency context representatives used when assembling the classpath
         * for a detached grid/sidecar worker process — for example, when a transitive dependency has
         * changed and a previously-necessary representative class is no longer present.
         * <p>
         * name: <b>selenium.dep.contexts.delete</b><br>
         * default: {@code null}
         *
         * @since 36.2.0
         */
        DEP_CONTEXTS_DELETE("selenium.dep.contexts.delete", null),

        /**
         * This setting specifies the configuration file name/path for the local <b>Selenium Grid</b> hub server.
         * <p>
         * name: <b>selenium.hub.config</b><br>
         * Selenium 3: <b>hubConfig-s3.json</b><br>
         * Selenium 4: <b>hubConfig-s4.json</b>
         */
        HUB_CONFIG("selenium.hub.config", null),
        
        /**
         * This setting specifies whether drivers are created through a <b>Selenium Grid</b>. When {@code false},
         * the framework neither launches nor connects to a Grid, and requests for Grid-managed drivers fail
         * with a descriptive {@link IllegalStateException}. Set this to {@code false} when test classes supply
         * their own drivers (see {@code DriverProvider}).
         * <p>
         * name: <b>selenium.grid.enabled</b><br>
         * default: <b>true</b>
         *
         * @since [next-major]
         */
        GRID_ENABLED("selenium.grid.enabled", "true"),
        
        /**
         * This is the URL for the <b>Selenium Grid</b> endpoint: [scheme:][//authority]/wd/hub
         * <p>
         * name: <b>selenium.hub.host</b><br>
         * Selenium 3: <b>http://&lt;{@code localhost}&gt;:4454/wd/hub</b><br>
         * Selenium 4: <b>http://&lt;{@code localhost}&gt;:4444 /wd/hub</b>
         */
        HUB_HOST("selenium.hub.host", null),
        
        /**
         * This is the port assigned to the local <b>Selenium Grid</b> hub server.
         * <p>
         * name: <b>selenium.hub.port</b><br>
         * Selenium 3: <b>4454</b><br>
         * Selenium 4: <b>4444</b>
         */
        HUB_PORT("selenium.hub.port", null),
        
        /**
         * This is the event bus publisher port assigned to the local <b>Selenium Grid</b> hub server.
         * <p>
         * name: <b>selenium.grid.pub.port</b><br>
         * default: <b>-1</b> (auto-select)
         *
         * @since 36.0.0
         */
        GRID_PUB_PORT("selenium.grid.pub.port", "-1"),

        /**
         * This is the event bus subscriber port assigned to the local <b>Selenium Grid</b> hub server.
         * <p>
         * name: <b>selenium.grid.sub.port</b><br>
         * default: <b>-1</b> (auto-select)
         *
         * @since 36.0.0
         */
        GRID_SUB_PORT("selenium.grid.sub.port", "-1"),
        
        /**
         * This setting specifies the slot matcher used by the local <b>Selenium Grid</b> hub server.
         * 
         * name: <b>selenium.slot.matcher</b><br>
         * default: <b>com.nordstrom.automation.selenium.core.FoundationSlotMatcher</b>
         */
        SLOT_MATCHER("selenium.slot.matcher",
                "com.nordstrom.automation.selenium.core.FoundationSlotMatcher"),
        
        /**
         * This setting specifies a comma-delimited list of fully-qualified names of servlet classes
         * to extend the capabilities of the local <b>Selenium Grid</b> hub server.
         * <p>
         * <b>NOTE</b>: This setting applies to <b>Selenium 3</b> only.
         * <p>
         * name: <b>selenium.hub.servlets</b><br>
         * default: {@code null}
         *
         * @since 36.0.0
         */
        HUB_SERVLETS("selenium.hub.servlets", null),
        
        /**
         * This setting specifies whether to launch the local <b>Selenium Grid</b> hub server with JDWP debugging.
         * <p>
         * name: <b>selenium.hub.debug</b><br>
         * default: {@code false}
         */
        HUB_DEBUG("selenium.hub.debug", "false"),
        
        /**
         * This setting specifies the configuration template name/path for local <b>Selenium Grid</b> node servers.
         * <p>
         * name: <b>selenium.node.config</b><br>
         * Selenium 3: <b>nodeConfig-s3.json</b><br>
         * Selenium 4: <b>nodeConfig-s4.json</b>
         */
        NODE_CONFIG("selenium.node.config", null),
        
        /**
         * This setting specifies a comma-delimited list of fully-qualified names of servlet classes
         * to be hosted by the node servers of the local <b>Selenium Grid</b> instance.
         * <p>
         * <b>NOTE</b>: This setting applies to <b>Selenium 3</b> only. {@code LifecycleServlet}
         * is always included automatically and does not need to be specified here.
         * <p>
         * name: <b>selenium.grid.node.servlets</b><br>
         * default: {@code null}
         *
         * @since 36.0.0
         */
        NODE_SERVLETS("selenium.node.servlets", null),        
        
        /**
         * This setting specifies whether to launch the local <b>Selenium Grid</b> node server with JDWP debugging.
         * <p>
         * name: <b>selenium.node.debug</b><br>
         * default: {@code false}
         */
        NODE_DEBUG("selenium.node.debug", "false"),
        
        /**
         * This setting specifies the browser name or "personality" for new session requests.
         * <p>
         * name: <b>selenium.browser.name</b><br>
         * default: {@code null}
         */
        BROWSER_NAME("selenium.browser.name", null),
        
        /**
         * If {@link #BROWSER_NAME} is undefined, this setting specifies the {@link Capabilities} for new session
         * requests. This can be either a file path (absolute, relative, or simple filename) or a direct value.
         * <p>
         * name: <b>selenium.browser.caps</b><br>
         * default: {@code null}
         */
        BROWSER_CAPS("selenium.browser.caps", null),
        
        /**
         * This setting specifies the maximum allowed interval for a page to finish loading.
         * <p>
         * name: <b>selenium.timeout.pageload</b><br>
         * default: <b>30</b>
         */
        PAGE_LOAD_TIMEOUT("selenium.timeout.pageload", "30"),
        
        /**
         * This setting specifies the maximum amount of time the driver will search for an element.
         * <p>
         * name: <b>selenium.timeout.implied</b><br>
         * default: <b>15</b>
         */
        IMPLIED_TIMEOUT("selenium.timeout.implied", "15"),
        
        /**
         * This setting specifies the maximum allowed interval for an asynchronous script to finish.
         * <p>
         * name: <b>selenium.timeout.script</b><br>
         * default: <b>30</b>
         */
        SCRIPT_TIMEOUT("selenium.timeout.script", "30"),
        
        /**
         * This setting specifies the maximum amount of time to wait for a search context event.
         * <p>
         * name: <b>selenium.timeout.wait</b><br>
         * default: <b>15</b>
         */
        WAIT_TIMEOUT("selenium.timeout.wait", "15"),
        
        /**
         * This setting specifies the maximum amount of time to wait for a Grid server to launch.
         * <p>
         * name: <b>selenium.timeout.host</b><br>
         * default: <b>30</b>
         */
        HOST_TIMEOUT("selenium.timeout.host", "30"),
        
        /**
         * This setting specifies the maximum amount of time to spend retrying stale element references.
         * <p>
         * name: <b>selenium.refresh.timeout</b><br>
         * default: <b>15</b>
         */
        REFRESH_RETRY_TIMEOUT("selenium.refresh.timeout", "15"),
        
        /**
         * This setting specifies the maximum number of times to retry a stale element reference.
         * <p>
         * name: <b>selenium.refresh.maximum</b><br>
         * default: <b>9</b>
         */
        REFRESH_RETRY_MAXIMUM("selenium.refresh.maximum", "9"),
        
        /**
         * This setting specifies a comma-delimited list of Java exceptions, packages, and subtrees
         * that are allowed from script errors.
         * <p>
         * name: <b>selenium.allowed.exceptions</b><br>
         * default: {@code null}
         */
        ALLOWED_EXCEPTIONS("selenium.allowed.exceptions", null),
        
        /**
         * This setting specifies the working directory for local <b>Selenium Grid</b> server processes.
         * <p>
         * name: <b>selenium.grid.working.dir</b><br>
         * default: {@code null}
         */
        GRID_WORKING_DIR("selenium.grid.working.dir", null),
        
        /**
         * This setting specifies the log file folder for local <b>Selenium Grid</b> server processes.
         * <p>
         * <b>NOTE</b>: If a relative path is specified, {@link #GRID_WORKING_DIR} is used as parent. If that's
         * unspecified, the working directory for the current Java process is used (i.e. - {@code user.dir}).
         * <p>
         * name: <b>selenium.grid.log.folder</b><br>
         * default: <b>logs</b>
         */
        GRID_LOGS_FOLDER("selenium.grid.log.folder", "logs"),
        
        /**
         * This setting specifies whether output from local <b>Selenium Grid</b> servers is captured in log files.
         * <p>
         * name: <b>selenium.grid.no.redirect</b><br>
         * default: {@code false}
         */
        GRID_NO_REDIRECT("selenium.grid.no.redirect", "false"),
        
        /**
         * This setting specifies whether the example page site is served alongside the local
         * <b>Selenium Grid</b> instance. The example page is used by the <b>Selenium Foundation</b>
         * unit tests.
         * <p>
         * <b>NOTE</b>: The example page site is hosted by the sidecar servlet container,
         * ensuring a single instance regardless of API version.
         * <p>
         * name: <b>selenium.serve.example.site</b><br>
         * default: {@code true}
         *
         * @since 36.0.0
         */
        SERVE_EXAMPLE_SITE("selenium.serve.example.site", "true"),
        
        /**
         * This setting specifies whether the <b>LifecycleServlet</b> is installed on the hub and node servers of the
         * local <b>Selenium Grid</b> instance. This servlet implements a remote shutdown feature for Grid servers.
         * <p>
         * name: <b>selenium.grid.lifecycle</b><br>
         * default: {@code true}
         */
        GRID_LIFECYCLE("selenium.grid.lifecycle", "true"),
        
        /**
         * This setting specifies the fully-qualified class name of the
         * {@code GridPortAllocationStrategy} implementation to use for allocating
         * hub and event bus ports.
         * <p>
         * name: <b>selenium.grid.port.allocator</b><br>
         * default: {@code null} (registered via {@code getDefaults()} in the appropriate
         * {@code SeleniumConfig} subclass)
         *
         * @since 36.0.0
         */
        GRID_PORT_ALLOCATOR("selenium.grid.port.allocator", null),

        /**
         * This setting specifies the port on which the sidecar servlet container listens.
         * <p>
         * name: <b>selenium.grid.sidecar.port</b><br>
         * default: <b>9001</b>
         *
         * @since 36.0.0
         */
        SIDECAR_PORT("selenium.grid.sidecar.port", "9001"),

        /**
         * This setting specifies the token required to authorize sensitive sidecar operations.
         * If unset, no token is required.
         * <p>
         * name: <b>selenium.grid.sidecar.stop.token</b><br>
         * default: {@code null}
         *
         * @since 36.0.0
         */
        SIDECAR_STOP_TOKEN("selenium.grid.sidecar.stop.token", null),

        /**
         * This setting specifies the fully-qualified class name of the
         * {@code SidecarAuthStrategy} implementation to use for authorizing
         * sensitive sidecar operations.
         * <p>
         * name: <b>selenium.grid.sidecar.auth</b><br>
         * default: {@code null} (registered via {@code getDefaults()} in the appropriate
         * {@code SeleniumConfig} subclass)
         *
         * @since 36.0.0
         */
        SIDECAR_AUTH_STRATEGY("selenium.grid.sidecar.auth", null),

        /**
         * This setting specifies the session TTL in minutes for authenticated sidecar browser sessions.
         * <p>
         * name: <b>selenium.grid.sidecar.session.ttl</b><br>
         * default: <b>30</b>
         *
         * @since 36.0.0
         */
        SIDECAR_SESSION_TTL("selenium.grid.sidecar.session.ttl", "30"),

        /**
         * This setting specifies the interval in seconds between background scans for unmanaged
         * Grid instances. Set to {@code 0} to disable background scanning.
         * <p>
         * name: <b>selenium.grid.sidecar.scan.interval</b><br>
         * default: <b>10</b>
         *
         * @since 36.0.0
         */
        SIDECAR_SCAN_INTERVAL("selenium.grid.sidecar.scan.interval", "10"),

        /**
         * This setting specifies the first port in the range scanned for unmanaged Grid instances.
         * <p>
         * name: <b>selenium.grid.sidecar.scan.start</b><br>
         * default: <b>4444</b>
         *
         * @since 36.0.0
         */
        SIDECAR_SCAN_START("selenium.grid.sidecar.scan.start", "4444"),

        /**
         * This setting specifies the last port in the range scanned for unmanaged Grid instances.
         * <p>
         * name: <b>selenium.grid.sidecar.scan.end</b><br>
         * default: <b>65535</b>
         *
         * @since 36.0.0
         */
        SIDECAR_SCAN_END("selenium.grid.sidecar.scan.end", "65535"),

        /**
         * This setting specifies the port step size used during normal (non-fine-toothed) scans
         * for unmanaged Grid instances.
         * <p>
         * name: <b>selenium.grid.sidecar.scan.step</b><br>
         * default: <b>10</b>
         *
         * @since 36.0.0
         */
        SIDECAR_SCAN_STEP("selenium.grid.sidecar.scan.step", "10"),

        /**
         * This setting specifies the maximum duration in milliseconds of each scan chunk.
         * The scanner pauses between chunks per the {@link #SIDECAR_SCAN_INTERVAL} setting,
         * allowing other activity to proceed between chunks.
         * <p>
         * name: <b>selenium.grid.sidecar.scan.chunk.duration</b><br>
         * default: <b>30000</b> (30 seconds)
         *
         * @since 36.0.0
         */
        SIDECAR_SCAN_CHUNK_DURATION("selenium.grid.sidecar.scan.chunk.duration", "30000"),
        
        /**
         * This setting specifies whether Grid hubs that were not created by the current
         * process are automatically added to the sidecar's monitored list — covering both
         * remote hubs and local hubs a client connects to without launching them.
         * <p>
         * name: <b>selenium.grid.sidecar.monitor.unmanaged</b><br>
         * default: <b>true</b>
         *
         * @since 36.2.0
         */
        MONITOR_UNMANAGED_HUBS("selenium.grid.sidecar.monitor.unmanaged", "true"),
        
        /**
         * This setting specifies the name of the file used to persist monitored remote Grid URLs
         * across sidecar restarts.
         * <p>
         * name: <b>selenium.grid.sidecar.monitor.file</b><br>
         * default: <b>monitored-grids.json</b>
         *
         * @since 36.0.0
         */
        SIDECAR_MONITOR_FILE("selenium.grid.sidecar.monitor.file", "monitored-grids.json"),
        
        /**
         * This setting specifies the target platform for the current test context.
         * <p>
         * name: <b>selenium.context.platform</b><br>
         * default: <b>support</b>
         */
        CONTEXT_PLATFORM("selenium.context.platform", "support"),
        
        /**
         * This setting specifies the path to an {@code Appium} configuration file provided to the server
         * when it's launched as a local <b>Selenium Grid</b> node server.
         * <p>
         * <b>NOTE</b>: If specified, this setting 
         * <p>
         * name: <b>appium.config.path</b><br>
         * default: {@code null}
         */
        APPIUM_CONFIG_PATH("appium.config.path", null),
        
        /**
         * This setting specifies server arguments passed on to {@code Appium} when it's launched as a local
         * <b>Selenium Grid</b> node server.
         * <p>
         * <b>NOTE</b>: This setting can define multiple {@code Appium} server arguments together, and can be
         * declared multiple times when specified in the <i>settings.properties</i> file.
         * <p>
         * <b>NOTE</b>: Specifying {@code --default-capabilities} via this setting is deprecated — its value
         * is redirected into {@link SeleniumSettings#APPIUM_DEFAULT_CAPS APPIUM_DEFAULT_CAPS} instead, with
         * a warning logged. Use that setting directly going forward.
         * <p>
         * name: <b>appium.cli.args</b><br>
         * default: {@code null}
         */
        APPIUM_CLI_ARGS("appium.cli.args", null),
        
        /**
         * This setting specifies the {@code Appium} server's launch-time {@code --default-capabilities}
         * value — a JSON object of capabilities merged into every session request that doesn't already
         * specify them, applied once when the server process is started (there is no per-session scope
         * for this option).
         * <p>
         * <b>NOTE</b>: If this setting is undefined, each Appium plug-in supplies its own built-in default.
         * The <b>UiAutomator2</b> plug-in enables {@code skipServerInstallation} and
         * {@code skipDeviceInitialization}, which eliminates per-session install/init overhead; this is safe
         * because local grids provision the device (installing server and settings apps that match the
         * installed driver) before the first session. The other plug-ins supply no default capabilities.
         * Defining this setting — for example, to supply BrowserStack or other third-party credentials as
         * default capabilities — replaces the built-in defaults outright for every plug-in; a client that
         * defines it takes on responsibility for including the skip capabilities themselves if that overhead
         * reduction is still wanted.
         * <p>
         * name: <b>appium.default.caps</b><br>
         * default: {@code null} (per-plug-in built-in defaults)
         *
         * @since 36.2.0
         */
        APPIUM_DEFAULT_CAPS("appium.default.caps", null),
        
        /**
         * This setting specifies whether to capture the device log ({@code logcat} on Android, {@code syslog}
         * on iOS) when a test that's driven by {@code Appium} fails.
         * <p>
         * <b>NOTE</b>: Device logs include output from the entire device, not just the application under test,
         * and may contain sensitive information. Consider this before enabling capture in environments that
         * publish test artifacts.
         * <p>
         * name: <b>appium.device.logs</b><br>
         * default: <b>false</b>
         *
         * @since 40.3.0
         */
        APPIUM_DEVICE_LOGS("appium.device.logs", "false"),
        
        /**
         * This setting specifies the path to the {@code Appium} main script file.
         * <p>
         * <b>NOTE</b>: If this setting is undefined, <b>Selenium Foundation</b> will check for the main script file in
         * the {@code Appium} package in the global Node package repository.
         * <p>
         * name: <b>appium.binary.path</b><br>
         * default: value of <b>APPIUM_BINARY_PATH</b> environment variable
         */
        APPIUM_BINARY_PATH("appium.binary.path", null),
        
        /**
         * This setting specifies the path to the {@code NodeJS} JavaScript runtime.
         * <p>
         * <b>NOTE</b>: If this setting is unspecified, <b>Selenium Foundation</b> will search for {@code NodeJS} on
         * the System path.
         * <p>
         * name: <b>node.binary.path</b><br>
         * default: value of <b>NODE_BINARY_PATH</b> environment variable
         */
        NODE_BINARY_PATH("node.binary.path", null),
        
        /**
         * This setting specifies the path to the {@code NPM} (Node Package Manager) utility.
         * <p>
         * <b>NOTE</b>: If this setting is unspecified, <b>Selenium Foundation</b> will search for {@code NPM} on the
         * System path.
         * <p>
         * name: <b>npm.binary.path</b><br>
         * default: {@code null}
         */
        NPM_BINARY_PATH("npm.binary.path", null),
        
        /**
         * This setting specifies the path to the {@code PM2} (Process Manager) utility.
         * <p>
         * <b>NOTE</b>: If this setting is unspecified, <b>Selenium Foundation</b> will search for {@code PM2} on the
         * System path.
         * <p>
         * name: <b>pm2.binary.path</b><br>
         * default: {@code null}
         */
        PM2_BINARY_PATH("pm2.binary.path", null);
        
        private String propertyName;
        private String defaultValue;
        
        /**
         * Constructor for SeleniumSettings enumeration
         *  
         * @param propertyName setting property name
         * @param defaultValue setting default value
         */
        SeleniumSettings(final String propertyName, final  String defaultValue) {
            this.propertyName = propertyName;
            this.defaultValue = defaultValue;
        }
        
        /**
         * {@inheritDoc}
         */
        @Override
        public String key() {
            return propertyName;
        }
        
        /**
         * {@inheritDoc}
         */
        @Override
        public String val() {
            return defaultValue;
        }
    }
    
    /**
     * This enumeration provides easy access to the timeout intervals defined in {@link SeleniumSettings}.
     */
    public enum WaitType {
        /**
         * purpose: The maximum allowed interval for a page to finish loading. <br>
         * setting: {@link SeleniumSettings#PAGE_LOAD_TIMEOUT page load timeout}
         */
        PAGE_LOAD(SeleniumSettings.PAGE_LOAD_TIMEOUT),
        
        /**
         * purpose: The maximum amount of time the driver will search for an element. <br>
         * setting: {@link SeleniumSettings#IMPLIED_TIMEOUT implicit timeout}
         */
        IMPLIED(SeleniumSettings.IMPLIED_TIMEOUT),
        
        /**
         * purpose: The maximum allowed interval for an asynchronous script to finish. <br>
         * setting: {@link SeleniumSettings#SCRIPT_TIMEOUT script timeout}
         */
        SCRIPT(SeleniumSettings.SCRIPT_TIMEOUT),
        
        /**
         * purpose: The maximum amount of time to wait for a search context event. <br> 
         * setting: {@link SeleniumSettings#WAIT_TIMEOUT wait timeout}
         */
        WAIT(SeleniumSettings.WAIT_TIMEOUT),
        
        /**
         * purpose: The maximum amount of time to wait for a Grid server to launch. <br>
         * setting: {@link SeleniumSettings#HOST_TIMEOUT host timeout}
         */
        HOST(SeleniumSettings.HOST_TIMEOUT);
        
        private SeleniumSettings timeoutSetting;
        private Long timeoutInterval;
        
        /**
         * Constructor for WaitType enumeration
         * 
         * @param timeoutSetting timeout setting constant
         */
        WaitType(final SeleniumSettings timeoutSetting) {
            this.timeoutSetting = timeoutSetting;
        }
        
        /**
         * Get the timeout interval for this wait type
         * 
         * @return wait type timeout interval
         */
        public long getInterval() {
            return getInterval(getConfig());
        }
        
        /**
         * Get the timeout interval for this wait type.
         * 
         * @param config {@link SeleniumConfig} object to interrogate
         * @return wait type timeout interval
         */
        public long getInterval(final SeleniumConfig config) {
            if (timeoutInterval == null) {
                Objects.requireNonNull(config, "[config] must be non-null");
                timeoutInterval = config.getLong(timeoutSetting.key());
            }
            return timeoutInterval;
        }
        
        /**
         * Get a search context wait object for the specified context
         * 
         * @param context context for which timeout is needed
         * @return {@link SearchContextWait} object for the specified context
         */
        public SearchContextWait getWait(final SearchContext context) {
            return new SearchContextWait(context, getInterval());
        }
        
    }

    /** singleton instance of concrete version-specific configuration */
    protected static SeleniumConfig seleniumConfig;
    
    private URI targetUri;
    private URL hubUrl;
    private SeleniumGrid seleniumGrid;
    private ExceptionFactory exceptionFactory;
    
    /**
     * Instantiate a configuration object for the specified enumeration class.
     * 
     * @throws ConfigurationException if a failure is encountered while initializing this configuration object
     * @throws IOException if a failure is encountered while reading from a configuration input stream
     */
    public AbstractSeleniumConfig() throws ConfigurationException, IOException {
        super(SeleniumSettings.class);
        // ensure Grid manager plugin is loaded if present on classpath
        ServiceLoader.load(GridManagerPlugin.class).iterator().forEachRemaining(p -> {});
        // ensure Grid monitor plugin is loaded if present on classpath
        ServiceLoader.load(GridMonitorPlugin.class).iterator().forEachRemaining(p -> {});
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    protected Map<String, String> getDefaults() {
        Map<String, String> defaults = super.getDefaults();
        
        Map<String, String> env = System.getenv();
        String appiumPath = env.get(APPIUM_PATH);
        String nodePath = env.get(NODE_PATH);
        
        if (appiumPath != null) {
            defaults.put(SeleniumSettings.APPIUM_BINARY_PATH.key(), appiumPath);
        }
        
        if (nodePath != null) {
            defaults.put(SeleniumSettings.NODE_BINARY_PATH.key(), nodePath);
        }
        
        // propagate "injected" settings, which take precedence over default values
        System.getProperties().entrySet().stream()
                .filter(e -> e.getKey().toString().startsWith("injected."))
                .forEach(e -> defaults.put(e.getKey().toString().substring(9), e.getValue().toString()));
        
        return defaults;
    }

    /**
     * Get the Selenium configuration object.
     * 
     * @return Selenium configuration object
     */
    public static SeleniumConfig getConfig() {
        if (seleniumConfig != null) {
            return seleniumConfig;
        }
        throw new IllegalStateException("SELENIUM_CONFIG must be populated by subclass static initializer");
    }
    
    /**
     * Get the exception factory to propagate exceptions from JavaScript into Java.
     * <p>
     * <b>NOTE</b>: By default, <b>AssertionError</b>, <b>RuntimeException</b> types, <b>Selenium</b>
     * exceptions, and <b>Selenium Foundation</b> exceptions are allowed.
     * 
     * @return configured {@link ExceptionFactory} object
     * @see SeleniumSettings#ALLOWED_EXCEPTIONS
     */
    public ExceptionFactory getExceptionFactory() {
        if (exceptionFactory == null) {
            exceptionFactory = new ExceptionFactory(getAllowedExceptions());
        }
        return exceptionFactory;
    }
    
    /**
     * Get the major version of the target Selenium API.
     * 
     * @return target Selenium major version
     */
    public abstract int getVersion();
    
    /**
     * Determine if running with W3C protocol.
     * 
     * @return {@code true} if W3C protocol; {@code false} if legacy protocol (JWP) 
     */
    public abstract boolean isW3C();

    /**
     * Resolve the specified property name to its value.
     * 
     * <ul>
     *     <li>If the property value refers to an existing resource file, the file contents are returned;</li>
     *     <li>... otherwise, the property value itself is returned (may be {@code null})</li>
     * </ul>
     * 
     * @param propertyName name of the property to resolve
     * @return resolved property value (see description); may be {@code null}
     */
    public String resolveString(String propertyName) {
        String propertyValue = getString(propertyName);
        
        if (propertyValue != null) {
            // try to resolve property value as file path
            String valuePath = getConfigPath(propertyValue);
            
            // if value file found
            if (valuePath != null) {
                try {
                    // load contents of value file
                    Path path = Paths.get(valuePath);
                    try (Stream<String> lines = Files.lines(path)) {
                        propertyValue = lines.collect(Collectors.joining("\n"));
                    }
                } catch (IOException eaten) {
                    // nothing to do here
                }
            }
        }
        return propertyValue;
    }
    
    /**
     * Get the URL for the configured Selenium Grid hub host.
     * <p>
     * <b>NOTE</b>: If hub host is unspecified, a local address is synthesized from hub port.
     * If hub port is also unspecified, this method returns {@code null}.
     * 
     * @return {@link URL} for hub host; {@code null} if both host and port are unspecified
     */
    public synchronized URL getHubUrl() {
        if (hubUrl == null) {
            String hostStr = getString(SeleniumSettings.HUB_HOST.key());
            if (hostStr != null) {
                try {
                    hubUrl = URI.create(hostStr).toURL();
                    LOGGER.debug("Specified hub URL: {}", hubUrl);
                } catch (MalformedURLException e) {
                    throw UncheckedThrow.throwUnchecked(e);
                }
            } else {
                Integer hubPort = getInteger(SeleniumSettings.HUB_PORT.key(), -1);
                if (hubPort != -1) {
                    try {
                        String localHost = HostUtils.getLocalHost();
                        String[] pathAndParams = isW3C() ? new String[] {} : new String[] {"/wd/hub"};
                        hubUrl = UriUtils.makeBasicURI("http", localHost, hubPort, pathAndParams).toURL();
                        LOGGER.debug("Synthesized hub URL: {}", hubUrl);
                    } catch (MalformedURLException e) {
                        throw UncheckedThrow.throwUnchecked(e);
                    }
                }
            }
        }
        return hubUrl;
    }
    
    /**
     * Determine if driver creation through a Selenium Grid is enabled.
     * 
     * @return {@code false} if {@link SeleniumSettings#GRID_ENABLED} is {@code false}; otherwise {@code true}
     */
    public boolean isGridEnabled() {
        return getBoolean(SeleniumSettings.GRID_ENABLED.key());
    }
    
    /**
     * Get object that represents the active Selenium Grid.
     * <p>
     * <b>NOTE</b>: The hub URL must be configured before calling this method, either via
     * {@link SeleniumSettings#HUB_HOST} or {@link SeleniumSettings#HUB_PORT}. If no hub
     * URL is configured, this method throws an {@link IllegalStateException}.
     * <p>
     * <b>NOTE</b>: If {@code selenium-grid-manager} is on the classpath and the configured
     * hub URL specifies a local host, this method will launch and activate a local Grid
     * instance if one is not already running. If {@code selenium-grid-manager} is absent,
     * the Grid must already be active at the configured hub URL.
     *
     * @return {@link SeleniumGrid} object representing the active Grid instance
     * @throws IllegalStateException if the Grid is disabled, if no hub URL is configured, if the specified remote
     *     hub is inactive, or if a local hub is requested but no Grid manager is registered
     */
    public SeleniumGrid getSeleniumGrid() {
        synchronized(SeleniumGrid.class) {
            if (seleniumGrid == null) {
                if (!isGridEnabled()) {
                    throw new IllegalStateException("Selenium Grid is disabled (" +
                        SeleniumSettings.GRID_ENABLED.key() + " = false)");
                }
                URL hubUrl = getHubUrl();
                if (hubUrl == null) {
                    throw new IllegalStateException(
                        "No Selenium Grid hub URL configured - specify either " +
                        SeleniumSettings.HUB_HOST.key() + " or " +
                        SeleniumSettings.HUB_PORT.key());
                }
                try {
                    seleniumGrid = SeleniumGrid.create(getConfig(), hubUrl);
                } catch (IOException e) {
                    throw UncheckedThrow.throwUnchecked(e);
                }
            }
            return seleniumGrid;
        }
    }
    
    /**
     * Shutdown the active Selenium Grid.
     * 
     * @return {@code false} if non-local Grid server encountered; otherwise {@code true}
     * @throws InterruptedException if this thread was interrupted
     */
    public boolean shutdownGrid() throws InterruptedException {
        synchronized(SeleniumGrid.class) {
            if (seleniumGrid != null && seleniumGrid.isActive()) {
                boolean result = seleniumGrid.shutdown();
                if (result) {
                    seleniumGrid = null;
                }
                return result;
            }
            return true;
        }
    }
    
    /**
     * Get the configured target URI as specified by its component parts.
     * <p>
     * <b>NOTE</b>: The target URI is assembled from following components: 
     *     {@link SeleniumSettings#TARGET_SCHEME scheme}, {@link SeleniumSettings#TARGET_CREDS credentials},
     *     {@link SeleniumSettings#TARGET_HOST host}, {@link SeleniumSettings#TARGET_PORT port}, and
     *     {@link SeleniumSettings#TARGET_PATH base path}
     * 
     * @return assembled target URI
     */
    public URI getTargetUri() {
        if (targetUri == null) {
            URIBuilder builder = new URIBuilder().setPath(getString(SeleniumSettings.TARGET_PATH.key()) + "/")
                    .setScheme(getString(SeleniumSettings.TARGET_SCHEME.key()))
                    .setHost(getString(SeleniumSettings.TARGET_HOST.key()));
            
            String creds = getString(SeleniumSettings.TARGET_CREDS.key());
            if (creds != null) {
                builder.setUserInfo(creds);
            }
            
            String port = getString(SeleniumSettings.TARGET_PORT.key());
            if (port != null) {
                builder.setPort(Integer.parseInt(port));
            }
            
            try {
                targetUri = builder.build().normalize();
            } catch (URISyntaxException eaten) {
                LOGGER.error("Specified target URI '{}' could not be parsed: {}", builder, eaten.getMessage());
            }
        }
        return targetUri;
    }
    
    /**
     * Set the target URI.
     * <p>
     * <b>NOTE</b>: This method also updates the following target URI components: 
     *     {@link SeleniumSettings#TARGET_SCHEME scheme}, {@link SeleniumSettings#TARGET_CREDS credentials},
     *     {@link SeleniumSettings#TARGET_HOST host}, {@link SeleniumSettings#TARGET_PORT port}, and
     *     {@link SeleniumSettings#TARGET_PATH base path}
     * 
     * @param targetUri target URI
     */
    public void setTargetUri(URI targetUri) {
        this.targetUri = targetUri;
        System.setProperty(SeleniumSettings.TARGET_PATH.key(), targetUri.getPath());
        System.setProperty(SeleniumSettings.TARGET_SCHEME.key(), targetUri.getScheme());
        System.setProperty(SeleniumSettings.TARGET_HOST.key(), targetUri.getHost());
        System.setProperty(SeleniumSettings.TARGET_PORT.key(), Integer.toString(targetUri.getPort()));
        String userInfo = targetUri.getUserInfo();
        if (userInfo != null) {
            System.setProperty(SeleniumSettings.TARGET_CREDS.key(), userInfo);
        } else {
            System.clearProperty(SeleniumSettings.TARGET_CREDS.key());
        }
    }
    
    /** 
     * Convert the configured browser specification from JSON to {@link Capabilities} object.   
     *  
     * @return {@link Capabilities} object for the configured browser specification
     * @throws IllegalArgumentException if {@code BROWSER_NAME} specifies a "personality"
     *         that isn't supported by the active Grid 
     */ 
    public Capabilities getCurrentCapabilities() {
        Capabilities capabilities = null;
        String browserName = getString(SeleniumSettings.BROWSER_NAME.key());
        String browserCaps = resolveString(SeleniumSettings.BROWSER_CAPS.key());
        if (!(browserName == null || browserName.isEmpty())) {
            capabilities = getSeleniumGrid().getPersonality(getConfig(), browserName);
        } else if (!(browserCaps == null || browserCaps.isEmpty())) {
            capabilities = getCapabilitiesForJson(browserCaps)[0];
        } else {
            throw new IllegalStateException("Neither browser name nor capabilities are specified");
        }
        
        capabilities = mergeCapabilities(capabilities, getModifications(capabilities, CAPS_MODS_SUFFIX));
        
        String personality = GridUtility.getPersonality(capabilities);
        String defaultCaps = String.format(PERSONALITY, personality);
        
        return mergeCapabilities(getCapabilitiesForJson("{" + defaultCaps + "}")[0], capabilities);
    }
    
    /**
     * Get the configured modifier for the specified <b>Capabilities</b> object.
     * <p>
     * <b>NOTE</b>: Modifiers are specified in the configuration as either JSON strings or file paths
     * (absolute, relative, or simple filename). Property names for modifiers correspond to "personality"
     * values within the capabilities themselves (in order of precedence): 
     * 
     * <ul>
     *     <li><b>personality</b>: Selenium Foundation "personality" name</li>
     *     <li><b>automationName</b>: 'appium' automation engine name</li>
     *     <li><b>browserName</b>: Selenium driver browser name</li>
     * </ul>
     * 
     * The first defined value is selected as the "personality" of the specified <b>Capabilities</b> object.
     * The full name of the property used to specify modifiers is the "personality" plus a context-specific
     * suffix: 
     * 
     * <ul>
     *     <li>For node configuration capabilities: <b>&lt;personality&gt;.node.mods</b></li>
     *     <li>For "desired capabilities" requests: <b>&lt;personality&gt;.caps.mods</b></li>
     * </ul>
     * 
     * @param capabilities target capabilities object
     * @param propertySuffix suffix for configuration property name
     * @return configured modifier; {@code null} if none configured
     */
    public Capabilities getModifications(final Capabilities capabilities, final String propertySuffix) {
        String personality = GridUtility.getPersonality(capabilities);
        if (personality == null) return null;
        
        String propertyName = personality + propertySuffix;
        String modsJson = resolveString(propertyName);
        
        // return mods as [Capabilities] object, or 'null' if none configured
        return (modsJson != null) ? getCapabilitiesForJson(modsJson)[0] : null;
    }
    
    /**
     * Generate a list of browser capabilities objects for the specified name.
     * 
     * @param browserName browser name
     * @return list of {@link Capabilities} objects
     */
    public Capabilities[] getCapabilitiesForName(final String browserName) {
        return getCapabilitiesForJson(String.format("{\"browserName\":\"%s\"}", browserName));
    }
    
    /**
     * Convert the specified JSON string into a list of browser capabilities objects.
     * 
     * @param capabilities browser capabilities as JSON string
     * @return list of {@link Capabilities} objects
     */
    public abstract Capabilities[] getCapabilitiesForJson(final String capabilities);
    
    /**
     * Apply the indicated modifications to the specified <b>Capabilities</b> object.
     * 
     * @param target target capabilities object
     * @param change revisions being merged (may be {@code null})
     * @return target capabilities object with revisions applied
     */
    public abstract Capabilities mergeCapabilities(final Capabilities target, final Capabilities change);
    
    /**
     * Convert the specified browser capabilities object to a JSON string.
     * 
     * @param capabilities {@link Capabilities} object
     * @return specified capabilities as a JSON string
     */
    public String toJson(final Capabilities capabilities) {
        return toJson(capabilities.asMap());
    }
    
    /**
     * Convert the specified object to a JSON string.
     * 
     * @param obj object to be converted
     * @return specified object as a JSON string
     */
    public abstract String toJson(final Object obj);
    
    /**
     * Deserialize the specified JSON string into an object of the specified type.
     *
     * @param <T> target type
     * @param json JSON string to deserialize
     * @param typeOfT target type token
     * @return deserialized object of the specified type
     *
     * @since 36.0.0
     */
    public abstract <T> T fromJson(String json, java.lang.reflect.Type typeOfT);
    
    /**
     * Get the path to the specified configuration file.
     * 
     * @param path configuration file path (absolute, relative, or simple filename)
     * @return resolved absolute path of specified file; {@code null} if file not found
     */
    public static String getConfigPath(final String path) {
        if (path == null) { return null; }
        
        FileHandler handler = new FileHandler();
        handler.setPath(path);
        
        FileLocator locator = handler.getFileLocator();
        FileSystem fileSystem = FileLocatorUtils.DEFAULT_FILE_SYSTEM;
        FileLocationStrategy strategy = FileLocatorUtils.DEFAULT_LOCATION_STRATEGY;
        
        URL url = strategy.locate(fileSystem, locator);
        if (url != null) {
            try {
                URI uri = getConfigUri(path, url);
                File file = new File(uri);
                return file.getAbsolutePath();
            } catch (URISyntaxException eaten) {
                LOGGER.warn("Invalid URL returned by file locator: {}", eaten.getMessage());
            } catch (IOException eaten) {
                LOGGER.warn("Failed to construct file system or extract configuration file: {}", eaten.getMessage());
            }
        }
        return null;
    }
    
    /**
     * Get the URI of the specified configuration file from its resolved URL.
     * 
     * @param path configuration file path (absolute, relative, or simple filename)
     * @param url resolved configuration file URL
     * @return resolved configuration file URI 
     * @throws URISyntaxException if specified URL is invalid
     * @throws IOException on failure to construct file system or extract configuration file
     */
    private static URI getConfigUri(final String path, final URL url) throws URISyntaxException, IOException {
        URI uri = url.toURI();
        if ("jar".equals(uri.getScheme())) {
            try {
                FileSystems.newFileSystem(uri, Collections.<String, Object>emptyMap());
            } catch (FileSystemAlreadyExistsException eaten) {
                LOGGER.warn("Specified file system already exists: {}", eaten.getMessage());
            } 
            
            String outputDir = PathUtils.getBaseDir();
            File outputFile = new File(outputDir, path);
            Path outputPath = outputFile.toPath();
            if (!outputPath.toFile().exists()) {
                Files.copy(Paths.get(uri), outputPath);
            }
            uri = outputPath.toUri();
        }
        return uri;
    }
    
    /**
     * Get the collection of exceptions that are allowed to be returned by executed JavaScript snippets.
     * 
     * @return collection of specified allowed exceptions (may be empty)
     */
    private Set<String> getAllowedExceptions() {
        Set<String> exceptions = new HashSet<>();
        // get specified allowed exceptions classes
        String allowedExceptions = getString(SeleniumSettings.ALLOWED_EXCEPTIONS.key());
        // if allowed exceptions are specified
        if (!(allowedExceptions == null || allowedExceptions.isEmpty())) {
            // collect allowed exception names, minus leading/trailing white space
            exceptions.addAll(Arrays.asList(allowedExceptions.trim().split("\\s*,\\s*")));
        }
        
        return exceptions;
    }
    
    /**
     * Get the target platform for the current test context.
     * 
     * @return target platform for the current test context
     */
    public String getContextPlatform() {
        return getConfig().getString(SeleniumSettings.CONTEXT_PLATFORM.key());
    }
    
    /**
     * {@inheritDoc}
     */
    @Override
    public String getSettingsPath() {
        return System.getProperty(SeleniumSettings.SETTINGS_PATH.key(), SETTINGS_FILE);
    }
}
