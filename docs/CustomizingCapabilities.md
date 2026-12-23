
# Introduction

In **Selenium Foundation**, we've specified default values that work well in many scenarios. We also provide ways to fine-tune the default configuration as needed. One area where this is especially true is in the handling of capabilities for driver requests and local Grid node configuration.

## Desired Capabilities for Driver Requests

There are two settings used to select which browser you want to run your tests on:

* **`BROWSER_NAME`** - This setting specifies the browser name or "personality" for new session requests.
* **`BROWSER_CAPS`** - If **`BROWSER_NAME`** is undefined, this setting specifies the **Capabilities** for new session requests. This can be either a file path (absolute, relative, or simple filename) or a direct value.
* By default, neither **`BROWSER_NAME`** nor **`BROWSER_CAPS`** is specified.

### Selecting Browser Capabilities by Personality

The most concise way to customize the default browser configuration is to specify **`BROWSER_NAME`**.

| Scenario | **`BROWSER_NAME`** |
|:---|:---|
| You want to run your tests with `Chrome` | `chrome` |
| You want to run with 'headless' `Chrome` | `chrome.headless` |

Both of these values specify "personalities" defined by **`ChromePlugin`**. When **Selenium Foundation** creates a browser session at the beginning of each test, it finds the `desired capabilities` that match the specified "personality" in the collection supported by the configured **Selenium Grid** instance.

Once the specified "personality" is resolved to `desired capabilities`, **Selenium Foundation** determines if an [associated modifier](#specifying-modifiers-for-browser-capabilities-and-node-configurations) has been specified.

### Specifying Browser Capabilities Directly

If the "personalities" defined by the plug-in for your desired browser don't meet your needs, you can specify your desired capabilities in **`BROWSER_CAPS`**.

| Scenario | **`BROWSER_CAPS`** |
|:---|:---|
| You want to run `HtmlUnit` emulating `Chrome` | `{"browserName": "htmlunit", "browserVersion": "chrome"}` |
| You want to run with 'headless' `Firefox` | `firefoxHeadless.json` |

###### firefoxHeadless.json
```json
{
  "browserName": "firefox",
  "moz:firefoxOptions": {"args": ["-headless"]}
}
```

As shown, the value of **`BROWSER_CAPS`** must resolve to a JSON `Capabilities` specification. This can be either a direct value or a file path (absolute, relative, or simple filename).

> **NOTE**: Both of the example shown above are available via "personalities"; the first is `htmlunit` from **`HtmlUnitPlugin`**, and the second is `firefox.headless` from **`FirefoxPlugin`**.

Once the specified `desired capabilities` have been loaded, **Selenium Foundation** determines if an [associated modifier](#specifying-modifiers-for-browser-capabilities-and-node-configurations) has been specified.

## Specifying Modifiers for Browser Capabilities and Node Configurations

After resolving browser capabilities or driver plug-in node configurations, **Selenium Foundation** checks for a modifiers associated with the "personality" of each capabilities specification. If the corresponding modifier setting is specified, its resolved value is applied to the specification .

Modifiers are specified in the configuration as either JSON strings or file paths (absolute, relative, or simple filename). Property names for modifiers correspond to "personality" values within the capabilities themselves (in order of precedence):

* `personality`: Selenium Foundation "personality" name
* `automationName`: 'appium' automation engine name
* `browserName`: Selenium driver browser name

The first defined value is selected as the "personality" of each capabilities specification. The full name of the property used to specify modifiers is the "personality" plus a context-specific suffix:

* For node configuration capabilities: `<personality>.node.mods`
* For "desired capabilities" requests: `<personality>.caps.mods`

## Capturing Browser Logs

When a test fails, **Selenium Foundation** saves the browser log (console output, uncaught JavaScript errors, and failed resource loads) in the `browser-logs` artifact folder. If the log is empty, no file is created.

Logs are retrieved via `driver.manage().logs()`, which is available in both Selenium 3 and Selenium 4. However, the browser driver must implement the corresponding end point, which isn't part of the W3C WebDriver specification. Chrome, Edge, and Safari on iOS (via **Appium**) are supported. For drivers that don't implement it, capture is skipped.

By default, Chrome records only warnings and errors. To record everything, including `console.log` output, specify logging preferences with a [modifier](#specifying-modifiers-for-browser-capabilities-and-node-configurations) for the "personality" you're using:

| Browser | Property | Value |
|:---|:---|:---|
| Chrome | `chrome.caps.mods` | `{"goog:loggingPrefs": {"browser": "ALL"}}` |
| Chrome (headless) | `chrome.headless.caps.mods` | `{"goog:loggingPrefs": {"browser": "ALL"}}` |
| Edge | `MicrosoftEdge.caps.mods` | `{"ms:loggingPrefs": {"browser": "ALL"}}` |

**Appium** only records the Safari console on iOS if you ask it to, so no log is captured until you specify the `showSafariConsoleLog` option:

| Browser | Property | Value |
|:---|:---|:---|
| Safari (iOS) | `XCUITest.safari.caps.mods` | `{"appium:options": {"showSafariConsoleLog": false}}` |

Either value enables log capture; `true` also adds the console output to the **Appium** server log. Specify this within `appium:options`, as shown. In Selenium 4, **Selenium Foundation** compares individual `appium:` capabilities to those declared by the Grid node, and rejects the request if they don't match.

> **NOTE**: Retrieving the browser log **drains** it. If your test reads the log or captures it on demand, a subsequent capture contains only the entries recorded after that.

## Capturing Device Logs

When a test that's driven by **Appium** fails, **Selenium Foundation** can save the device log in the `device-logs` artifact folder. This is disabled by default. To enable it, set `appium.device.logs` to `true`.

| Automation engine | Log |
|:---|:---|
| UiAutomator2, Espresso | `logcat` |
| XCUITest | `syslog` |

This includes sessions that drive Chrome on Android and Safari on iOS. Other **Appium** engines don't provide a device log, so capture is skipped. With Selenium 3, device logs aren't available from Espresso.

> **WARNING**: Device logs include output from the entire device, not just the application under test, and may contain sensitive information such as tokens or account details. Consider this before enabling capture in environments that publish test artifacts.

Device logs can be large. You can limit what **Appium** records with capabilities such as `logcatFilterSpecs` (Android) or `iosSimulatorLogsPredicate` (iOS simulators). If you specify `skipLogcatCapture` or `skipLogCapture`, no device log is available.

> **NOTE**: Like browser logs, retrieving the device log **drains** it.

> Written with [StackEdit](https://stackedit.io/).
