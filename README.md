
[![Maven Central](https://img.shields.io/maven-central/v/com.nordstrom.ui-tools/selenium-foundation.svg)](https://central.sonatype.com/search?q=com.nordstrom.ui-tools+selenium-foundation&core=gav)

# INTRODUCTION
**Selenium Foundation** is an automation framework designed to extend and enhance the capabilities provided by **Selenium** (_WebDriver_).

### * BREAKING NEWS *
* Release [_38.0.0_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v38.0.0) of **Selenium Foundation** adds support for **JUnit Jupiter**, alongside the existing **TestNG** and **JUnit 4** integrations. Test classes built on **JUnit Jupiter** now get automatic retry, artifact capture on failure, and target platform filtering via a new set of Jupiter-native base classes and extensions.
  * **NOTE**: This support is built on the new [**Jupiter Foundation**](https://github.com/sbabcoc/Jupiter-Foundation) library, a peer to **JUnit Foundation** and **TestNG Foundation**, built entirely on JUnit Jupiter's own sanctioned extension APIs — no bytecode instrumentation or Java agent required.
  * See the new [Jupiter Support](docs/JupiterSupport.md#introduction) documentation for details.
* Release [_37.0.1_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v37.0.1) of **Selenium Foundation** adds the **APPIUM_DEFAULT_CAPS** setting, which specifies the JSON object applied as **Appium**'s launch-time `--default-capabilities` argument. By default, this enables `skipServerInstallation` and `skipDeviceInitialization` for every session, eliminating per-session **UiAutomator2** install/init overhead once the target device has been provisioned. This setting can be overridden to supply default capabilities required by third-party services (e.g. device farm authentication).
  * **NOTE**: See the companion [_37.0.1_](https://github.com/sbabcoc/selenium-grid-manager/releases/tag/v37.0.1) release of **selenium-grid-manager** for the corresponding fix to how this value is safely passed through **Windows**/**PM2** process launch.
* Release [_37.0.0_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v37.0.0) of **Selenium Foundation** revises the local **Selenium Grid** node creation API to associate each **Appium** node with the driver plug-in that launched it, enabling reliable driver identification for grids running more than one **Appium** personality. Local **Grid** server construction also picks up its driver "personalities" directly at instantiation, rather than through a fragile post-construction mutation of a previously-empty collection. Redundant hub port/URL parameters were also removed from several public method signatures.
  * **NOTE**: This is a major-version release because these revisions include breaking changes to public interfaces (**`ManagedDriverPlugin.create`**, **`LocalGridServer`**/**`AppiumGridServer`** constructors).
  * **NOTE**: See the companion [_37.0.0_](https://github.com/sbabcoc/selenium-grid-manager/releases/tag/v37.0.0) release of **selenium-grid-manager**, which migrates **Android** device provisioning from per-session initialization to pre-suite provisioning — the primary motivation for this revision.
* Release [_36.0.0_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v36.0.0) of **Selenium Foundation** adds a version-agnostic **Grid API Provider** infrastructure for inspecting **Selenium 3** and **Selenium 4** hubs through a single interface, along with discriminating hub-type detection.
  * **NOTE**: This is a major-version release. Local **Grid** management (hub/node configuration templates, `FoundationSlotMatcher`, and related APIs) has moved to **selenium-grid-manager**, whose companion [_36.0.0_](https://github.com/sbabcoc/selenium-grid-manager/releases/tag/v36.0.0) release introduces a complete **sidecar servlet infrastructure** for lifecycle management and monitoring of local **Selenium Grid** instances, including a web-based management console, background discovery of unmanaged Grid instances, and version-appropriate shutdown strategies (`LifecycleShutdownStrategy`, `PM2ShutdownStrategy`, `PidShutdownStrategy`).
* Release [_35.0.0_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v35.0.0) of **Selenium Foundation** extracts all local **Selenium Grid** management functionality into the new [**selenium-grid-manager**](https://github.com/sbabcoc/selenium-grid-manager) project. **Selenium Foundation** now retains its role as a pure automation framework with no runtime dependency on local Grid management; local Grid launch/lifecycle support (browser plug-ins, the `runGrid` Gradle task, and related tooling) is provided by installing **selenium-grid-manager** alongside it.
  * **NOTE**: This is a major-version release with corresponding breaking changes. Integration between the two projects is enabled by the new `GridManagerPlugin` **ServiceLoader** interface, allowing **selenium-grid-manager** to register Grid factories with **Selenium Foundation** without a compile-time dependency in either direction.
* Release [_33.4.0_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v33.4.0) of **Selenium Foundation** adds support for declaring the settings of **Appium** servers via vendor-specific configuration files. This makes complex configurations much easier to specify, and it also enables dynamic configurations via **JavaScript**/**TypeScript** declarations.
  * This release also includes comprehensive documentation of [**Selenium Foundation** settings](docs/SeleniumFoundationSettings.md).
* Release [_33.2.0_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v33.2.0) of **Selenium Foundation** adds support for capturing native application element hierarchies from **Appium** sessions.
* Release [_32.0.1_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v32.0.1) of **Selenium Foundation** introduces a complete re-design of the **JavaScript** execution runtime. This removes reliance on non-standard features that are incompatible with some browsers, especially in the exception propagation facility. For complete details, see the [comprehensive documentation](docs/ScriptExecRuntime.md).
* Release [_31.0.0_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v31.0.0) of **Selenium Foundation** resolves a few issues that were affecting functionality on **Safari for iOS**. Fixes in this release include revisions to frame-related driver targeting.
* Release [_30.0.0_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v30.0.0) of **Selenium Foundation** provides critical fixes to the implementation of the **ShadowRoot** feature, as well as a number of other featues and fixes.
* Release [_29.7.8_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v29.7.0) of **Selenium Foundation** completes implementation of framework support for the **Mac2** engine of **Appium**.
  * **NOTE**: This was first release that I published from a new machine, and I inadvertently bumped the "patch" component of the release number several times as I tried to resolve a configuration issue.  
* Release [_29.6.0_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v29.6.0) of **Selenium Foundation** completes implementation of framework support for the **XCUITest** engine of **Appium**.
* Release [_29.5.0_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v29.5.0) of **Selenium Foundation** adds the ability to open **Android** activities directly with **UiAutomator2**, bypassing fixed-path navigation. 
* Release [_29.2.0_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v29.2.0) of **Selenium Foundation** adds a new **ContainerResolver** feature that enables page model hierarchies to define multiple versions of a component container (page or component) that get selected at runtime based on the current state of the DOM.
* With the release of **Selenium Foundation** version [_29.0.0_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v29.0.0), we now detect active local Grid instances, adopting and managing them if found at the specified (or implied) address.
* With the release of **Selenium Foundation** version [_28.6.0_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v28.6.0), we now provide support for **Chrome** browser sessions on **Android** through the **UiAutomator2** plug-in. 
* With the release of **Selenium Foundation** version [_28.2.0_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v28.2.0), we now provide support for **Appium** sessions via **Selenium 4 Grid**. The auto-generated configuration connects the **Appium** server to the local grid via a relay node.
  * **NOTE**: To properly support **HtmlUnitDriver**, **Appium**, and **Safari**, this release includes new custom slot matcher (Selenium 4) and capabilities matcher (Selenium 3). These matchers are activated via a new setting, which can be easily overridden should the need arise.
* With the release of **Selenium Foundation** version [_28.1.1_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v28.1.1), we now provide support for remote **HtmlUnitDriver** sessions with [HtmlUnit Remote](https://github.com/seleniumhq-community/htmlunit-remote). The project unit tests for **Selenium Foundation** have been switched back to running under this "headless" browser.
* With the release of **Selenium Foundation** version [_28.0.0_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v28.0.0), we now use **Selenium Manager** (Selenium 4) and **Web Driver Manager** (Selenium 3) to acquire compatible drivers for the browsers targeted by your tests.
* With the release of **Selenium Foundation** version [_26.3.4_](https://github.com/sbabcoc/Selenium-Foundation/releases/tag/v26.3.4), automation of Macintosh native applications via the Mac2 engine of Appium is complete. The latest release of the [local-grid-parent](https://github.com/sbabcoc/local-grid-parent) project (_1.5.0_) builds on the [local grid](docs/LocalGridConfiguration.md#introduction) feature of **Selenium Foundation** to launch grid collections that include Mac2 nodes.

#### Table of Contents

* [Selenium API Support](#selenium-api-support)
* [Dependency Artifact Coordinates](#dependency-artifact-coordinates)
* [Local Grid Dependency](#local-grid-dependency)
* [Building Selenium Foundation](#building-selenium-foundation)
  * [Building in Eclipse](#building-in-eclipse)
  * [Building from Command Line](#building-from-command-line)
  * [Running Browser Unit Tests](#running-browser-unit-tests)
* [Getting Started](#getting-started)
  * [Required Configuration](#required-configuration)
* [Highlights](#highlights)
  * [Support for Appium Automation Engines](#support-for-appium-automation-engines)
  * [Requirements for Appium](#requirements-for-appium)
  * [Automatic Driver Targeting](#automatic-driver-targeting)
  * [Automatic Targeted Session Configuration](#automatic-targeted-session-configuration)
  * [Support for Frame-Based Components and Shadow-DOM Hierarchies](#support-for-frame-based-components-and-shadow-dom-hierarchies)
  * [Landing Page Verification and Model-Directed Navigation](#landing-page-verification-and-model-directed-navigation)
  * [Customizable Transition Error Detection](#customizable-transition-error-detection)
  * [Component Collection Classes](#component-collection-classes)
  * [Handling Web Site Variations](#handling-web-site-variations)
  * [Automatic Stale Element Reference Protection](#automatic-stale-element-reference-protection)
  * [Optional Elements](#optional-elements)
  * [Page-Load Synchronization](#page-load-synchronization)
  * [Grid-Based Driver Creation](#grid-based-driver-creation)
  * [Automatic Phase-to-Phase Driver Hand-Off](#automatic-phase-to-phase-driver-hand-off)
  * [Automatic Capture of Screenshots and Page Source](#automatic-capture-of-screenshots-and-page-source)
  * [Support for TestNG, JUnit 4, and JUnit Jupiter](#support-for-testng-junit-4-and-junit-jupiter)
  * [Essential Settings](#essential-settings)
  * [Overriding Defaults](#overriding-defaults)
  * [Automatic Installation of Drivers](#automatic-installation-of-drivers)

#### In-Depth Documentation

* [Welcome to Selenium Foundation](docs/WelcomeToSeleniumFoundation.md#welcome)
* [Selenium Foundation Settings](docs/SeleniumFoundationSettings.md#selenium-foundation-settings)
* [Development Environment](docs/DevelopmentEnvironment.md#introduction)
* [Configuring Project Settings](docs/ConfiguringProjectSettings.md#introduction)
* [Local Grid Configuration](docs/LocalGridConfiguration.md#introduction)
* [Customizing Capabilities](docs/CustomizingCapabilities.md#introduction)
* [TestNG Support](docs/TestNGSupport.md#introduction)
* [JUnit 4 Support](docs/JUnit4Support.md#introduction)
* [Jupiter Support](docs/JupiterSupport.md#introduction)
* [Target Platform Feature](docs/TargetPlatformFeature.md#introduction)
* [Building Page Objects](docs/BuildingPageObjects.md#introduction)
* [Page Components](docs/PageComponents.md#introduction)
* [Handling Web Site Variations](docs/HandlingWebSiteVariations.md#introduction)
* [Working with Browser Modals](docs/WorkingWithBrowserModals.md)
* [Transition Error Detection](docs/TransitionErrorDetection.md#introduction)
* [JavaScript Execution Runtime](docs/ScriptExecRuntime.md)

## Selenium API Support

**Selenium Foundation** includes supports for both **Selenium 4** and **Selenium 3**. A single Gradle project defines version-specific profiles to produce two separate artifacts.

### Dependency Artifact Coordinates

The Maven group ID is `com.nordstrom.ui-tools`, and the artifact ID is `selenium-foundation`. Artifacts whose version numbers have the `s4` suffix support the **Selenium 4** API. Artifacts whose version numbers have the `s3` suffix support the **Selenium 3** API.

To add a dependency on **Selenium Foundation** for Maven, use the following:

| Selenium 3 | Selenium 4 |
|:---|:---|
| <pre>&lt;dependency&gt;<br/>&nbsp;&nbsp;&lt;groupId&gt;com.nordstrom.ui-tools&lt;/groupId&gt;<br/>&nbsp;&nbsp;&lt;artifactId&gt;selenium-foundation&lt;/artifactId&gt;<br/>&nbsp;&nbsp;&lt;version&gt;40.3.1-s3&lt;/version&gt;<br/>&lt;/dependency&gt;</pre> | <pre>&lt;dependency&gt;<br/>&nbsp;&nbsp;&lt;groupId&gt;com.nordstrom.ui-tools&lt;/groupId&gt;<br/>&nbsp;&nbsp;&lt;artifactId&gt;selenium-foundation&lt;/artifactId&gt;<br/>&nbsp;&nbsp;&lt;version&gt;40.3.1-s4&lt;/version&gt;<br/>&lt;/dependency&gt;</pre> |

To add a dependency for Gradle:

| Platform | Dependency |
|:---:|:---|
| **Selenium 3** | <pre>dependencies {<br/>&nbsp;&nbsp;compile 'com.nordstrom.ui-tools:selenium-foundation:40.3.1-s3'<br/>}</pre> |
| **Selenium 4** | <pre>dependencies {<br/>&nbsp;&nbsp;compile 'com.nordstrom.ui-tools:selenium-foundation:40.3.1-s4'<br/>}</pre> |

### Local Grid Dependency

**Selenium Foundation** relies on a local **Selenium Grid** instance to provide driver sessions for your tests. The component that manages this local grid is packaged as a separate artifact: `selenium-grid-manager`. Unless your test suite implements the [DriverProvider](docs/ConfiguringProjectSettings.md#testing-with-non-default-browser-sessions) interface, you'll need to add this as a test dependency:

To add a dependency on **selenium-grid-manager** for Maven, use the following:

| Selenium 3 | Selenium 4 |
|:---|:---|
| <pre>&lt;dependency&gt;<br/>&nbsp;&nbsp;&lt;groupId&gt;com.nordstrom.ui-tools&lt;/groupId&gt;<br/>&nbsp;&nbsp;&lt;artifactId&gt;selenium-grid-manager&lt;/artifactId&gt;<br/>&nbsp;&nbsp;&lt;version&gt;40.3.1-s3&lt;/version&gt;<br/>&nbsp;&nbsp;&lt;scope&gt;test&lt;/scope&gt;<br/>&lt;/dependency&gt;</pre> | <pre>&lt;dependency&gt;<br/>&nbsp;&nbsp;&lt;groupId&gt;com.nordstrom.ui-tools&lt;/groupId&gt;<br/>&nbsp;&nbsp;&lt;artifactId&gt;selenium-grid-manager&lt;/artifactId&gt;<br/>&nbsp;&nbsp;&lt;version&gt;40.3.1-s4&lt;/version&gt;<br/>&nbsp;&nbsp;&lt;scope&gt;test&lt;/scope&gt;<br/>&lt;/dependency&gt;</pre> |

To add a dependency for Gradle:

| Platform | Dependency |
|:---:|:---|
| **Selenium 3** | <pre>dependencies {<br/>&nbsp;&nbsp;testImplementation 'com.nordstrom.ui-tools:selenium-grid-manager:40.3.1-s3'<br/>}</pre> |
| **Selenium 4** | <pre>dependencies {<br/>&nbsp;&nbsp;testImplementation 'com.nordstrom.ui-tools:selenium-grid-manager:40.3.1-s4'<br/>}</pre> |

> **NOTE**: The version of `selenium-grid-manager` should always match the version of `selenium-foundation` in your project.

### Building Selenium Foundation

In order to build **Selenium Foundation**, start by setting up your [development environment](docs/DevelopmentEnvironment.md#introduction).

#### Building in Eclipse

For Eclipse, we recommend enabling Gradle integration through the official [BuildShip](https://marketplace.eclipse.org/content/buildship-gradle-integration) plug-in.

[Learn more...](docs/DevelopmentEnvironment.md#gradle-configuration)

#### Building from Command Line

To build **Selenium Foundation** from the command line: 

> **`./gradlew build`**  

Use the `install` task to install SNAPSHOT builds in your local Maven repository:

> **`./gradlew install`**  

#### Running Browser Unit Tests

By default, the unit tests that run after the build completes are the support feature tests (which don't require a browser). The Gradle project file provides a set of browser profiles, one for each supported browser. By specifying one of these profiles, you activate dependencies, settings, and driver plug-in for the corresponding browser.

> **`./gradlew test -Pbrowsers=espresso`** # run Android Espresso unit tests  
> **`./gradlew test -Pbrowsers=firefox -Ppersonality=firefox.headless`** # run Mozilla Firefox unit tests in "headless" mode  
> **`./gradlew test -Pbrowsers=htmlunit -Ppersonality=htmlunit.nojs`** # run HtmlUnit unit tests without JavaScript support

The `personality` property directs **Selenium Foundation** to run the unit tests on browsers with the specified named capabilities. Available personalities are defined by each driver plug-in, and the list of personalities supported by the current Grid is shown in the console output. For example:

> `http://192.168.254.20:4445/wd/hub: Personalities => [chrome, chrome.headless]`

A complete list of supported browser profiles can be found [here](https://github.com/sbabcoc/Selenium-Foundation/blob/main/docs/ConfiguringProjectSettings.md#grid-configuration-for-selenium-foundation-unit-tests), 

> **NOTE**: Properties specified in your stored settings file ([settings.properties](#overriding-defaults)) and corresponding System proprties take precedence over the default values established by the `browsers` and `personality` project command line property declarations. 

## Getting Started

The [QuickStart](src/main/java/com/nordstrom/automation/selenium/examples/QuickStart.java) class provides a fully-functional example of a test class built around **Selenium Foundation**,  [TestNG Foundation](https://github.com/sbabcoc/TestNG-Foundation), and the [Settings API](https://github.com/sbabcoc/Settings). It demonstrates how to set up required elements and introduces several key features that you're likely to use on a regular basis. 

### Required Configuration

**Selenium Foundation** supports **TestNG**, **JUnit 4**, and **JUnit Jupiter** frameworks, but the default configuration doesn't activate test lifecycle features for any of them. Choose your platform and apply the corresponding required configuration to your project:

* [TestNG Required Configuration](docs/TestNGSupport.md#testng-required-configuration)
* [JUnit 4 Required Configuration](docs/JUnit4Support.md#junit-4-required-configuration)
* [JUnit Jupiter Required Configuration](docs/JupiterSupport.md#jupiter-required-configuration)

## Highlights

### Support for Appium Automation Engines

In addition to support for all of the standard Java-based browser drivers, the `Local Grid` feature of **Selenium Foundation** provides the ability to drive mobile and desktop applications via **Appium**. Driver plug-ins are available for all of the major [automation engines](docs/ConfiguringProjectSettings.md#appium-automation-engine-support), with the ability to customize out-of-the-box settings with [configurable modifications](docs/CustomizingCapabilities.md#specifying-modifiers-for-browser-capabilities-and-node-configurations) and [command line options](docs/LocalGridConfiguration.md#appium-server-arguments). 

### Requirements for Appium

Unlike the other drivers supported by **Selenium Foundation** which are implemented in Java, the "engines" provided by [Appium](https://appium.io) are implemented in NodeJS. To launch a **Selenium Grid** collection that includes Appium nodes, you'll need the following additional tools:
* Platform-specific Node Version Manager: The installation page for `npm` (below) provides links to recommended version managers.
* [NodeJS (node)](https://nodejs.org): Currently, I'm running version 22.7.0
* [Node Package Manager (npm)](https://docs.npmjs.com/downloading-and-installing-node-js-and-npm): Currently, I'm running version 10.8.2
* [Node Process Manager (pm2)](https://pm2.io/): Currently, I'm running version 5.4.2
* [Appium](https://appium.io): Currently, I'm running version 2.11.3

Typically, these tools must be on the system file path. However, you can provide specific paths for each of these via **Selenium Foundation** settings:
* **NPM_BINARY_PATH**: If unspecified, the `PATH` is searched
* **NODE_BINARY_PATH**: If unspecified, the `NODE_BINARY_PATH` environment variable is checked; if this is undefined, the `PATH` is searched
* **PM2_BINARY_PATH**: If unspecified, the `PATH` is searched
* **APPIUM_BINARY_PATH**: If unspecified, the `APPIUM_BINARY_PATH` environment variable is checked; if this is undefined, the `PATH` is searched

### Automatic Driver Targeting

**Selenium Foundation** provides a complete set of base classes for building well-factored page models. This includes page components and frames. **Selenium Foundation** allows you to focus on modeling your application (instead of managing which window or frame the driver is addressing) by handling all driver targeting for you. You'll never see `driver.switchTo(...)` in page model automation built with **Selenium Foundation**, because the framework automatically ensures that the driver is addressing the window or frame associated with each page model method before it's invoked.

### Automatic Targeted Session Configuration

**Selenium Foundation** provides a [`target platform`](docs/TargetPlatformFeature.md#introduction) feature that enables you to define collections of configurations that can be assigned to specific test methods. Prior to the start of each test, you have the chance to "activate" the assigned platform (e.g. - change screen dimensions).
 
### Support for Frame-Based Components and Shadow-DOM Hierarchies

**Selenium Foundation** provides base classes for modeling frame-based components and shadow-DOM hierarchies. These base classes handle the specific details of interacting with these DOM features through the underlying Selenium API, managing search context and driver targeting for you. The implementation of your components will be totally dedicated to the functionality of the elements you're modeling - never cluttered with boilerplate code to switch driver focus or traverse into shadow hierarchies.

### Landing Page Verification and Model-Directed Navigation

Page classes can be explicitly associated with web application paths through the **`@PageUrl`** annotation. These associations can be declared as either fixed paths or patterns, and these declarations are used by **Selenium Foundation** to verify landing page paths at page transitions. You can also perform direct navigation to web application paths associated with page classes through the **`@PageUrl`** annotation.

### Customizable Transition Error Detection

In conjunction with automatic landing page verification, **Selenium Foundation** invokes registered custom [transition error detectors](docs/TransitionErrorDetection.md#introduction). Implement the [TransitionErrorDetector](src/main/java/com/nordstrom/automation/selenium/interfaces/TransitionErrorDetector.java) interface, then register your detectors in the corresponding service loader configuration file (**META-INF/services/com.nordstrom.automation.selenium.interfaces.TransitionErrorDetector**).

Examples of the sorts of conditions you may want to detect include error pages (e.g. - page not found) or non-context error messages (e.g. - communication issues, access token timeout). For recoverable conditions, error detectors can also server as error handler. For example, you could implement a detector that automatically logs back in if your test encounters an access timeout.

### Component Collection Classes

**Selenium Foundation** also includes collection classes ([ComponentList](src/main/java/com/nordstrom/automation/selenium/model/ComponentList.java), [ComponentMap](src/main/java/com/nordstrom/automation/selenium/model/ComponentMap.java), [FrameList](src/main/java/com/nordstrom/automation/selenium/model/FrameList.java), [FrameMap](src/main/java/com/nordstrom/automation/selenium/model/FrameMap.java), [ShadowRootList](src/main/java/com/nordstrom/automation/selenium/model/ShadowRootList.java), and [ShadowRootMap](src/main/java/com/nordstrom/automation/selenium/model/ShadowRootMap.java)) that enable you to define collections of components for your page models. For example, you can define a **SearchResultTile** component and include a map of these tiles keyed by product ID in your **SearchResultsPage** class. **Selenium Foundation** collections are lazy-initialized automatically - the composition of the collection is determined when it's instantiated, but each item in the collection is only populated when it's explicitly referenced.

### Handling Web Site Variations

When modeling a web application, it's common to encounter scenarios where the presentation of a page or component varies from one run to the next. For example:

* You're modeling a site that uses responsive layout and have configured separate runs to verify site behavior in each of the supported breakpoint dimensions.
* The UI/UX team is running an A/B test to evaluate multiple design ideas to determine which one increases engagement and conversion rates.
* You're maintaining an automation suite through a design transition where a new version of a site-wide component (e.g. - header navigation) has been installed on some pages, but other pages are still using the old version.

To enable seamless handling of these sorts of scenarios, **Selenium Foundation** provides a `container resolution` feature that automatically selects the version of a page or component model that corresponds to the current presentation in the browser.

[Learn more...](docs/HandlingWebSiteVariations.md#introduction)

### Automatic Stale Element Reference Protection

One of the most impactful features of **Selenium Foundation** saves your automation from the dreaded **StaleElementReferenceException** failure. Web element search operations performed within the **Selenium Foundation** framework return enhanced references, which retain all of the parameters needed to re-acquire the reference if it goes stale. Every web element method call is guarded by an automatic recovery feature. If a reference goes stale, **Selenium Foundation** re-acquires the reference and re-issues the web element method call that encountered the exception. Your automation continues on normally, blissfully unaware of the disaster that was averted.

### Optional Elements

Another useful extension provided by **Selenium Foundation** is the optional element. This feature enables you to model elements that only exist on the page under specific conditions. For example, you can model an error message that only exists when a form is submitted with no value in a required field. Determining if the element exists is as easy as calling the `hasReference()` method of the optional element object.

### Page-Load Synchronization

**Selenium Foundation** automatically synchronizes your automation with ordinary page transitions, ensuring that tests don't get tripped up by application hesitation. Synchronizing your automation with dynamic content creation is easily done by implementing a simple interface (**DetectsLoadCompletion**). This greatly simplifies the modeling of single-page applications and pages rendered with dynamic content loading.

### Grid-Based Driver Creation

To avoid divergent behavior between local and remote execution, **Selenium Foundation** acquires driver sessions for local runs from a local instance of **Selenium Grid**. In addition to eliminating ordinary behavioral differences, this strategy provides two major benefits:

1. Adding support for a new driver is a simple configuration change - No need to crack open the code!
2. You get explicit control over the maximum number of concurrent sessions, so you can run your tests in parallel without over-taxing your system.

### Automatic Phase-to-Phase Driver Hand-Off

Drivers allocated for per-test configuration setup methods (i.e. - **`@BeforeMethod`**) are automatically handed off to the tests for which configuration is being performed. Drivers allocated for tests are automatically handed off to per-test configuration cleanup methods (i.e. - **`@AfterMethod`**).  This hand-off behavior greatly simplifies the implementation of generic setup and cleanup processing that interacts with your application under test.

### Automatic Capture of Screenshots and Page Source

To assist in root-cause analysis, **Selenium Foundation** automatically captures a screenshot and page source for each failed test. For Chrome and Edge, the [browser log](docs/CustomizingCapabilities.md#capturing-browser-logs) is captured as well. This is also available for Safari on iOS, but must be enabled. For tests driven by **Appium**, you can also enable capture of the [device log](docs/CustomizingCapabilities.md#capturing-device-logs). By using the **ReporterAppender**, the log output of each **TestNG** test is captured as part of the test result object. This information is automatically shown on test result pages in **Jenkins**. No more digging through intermingled output in console logs!

### Support for TestNG, JUnit 4, and JUnit Jupiter

**Selenium Foundation** includes support for **TestNG**, **JUnit 4**, and **JUnit Jupiter**, enabled by several core abstractions, and through features provided by the **TestNG Foundation**, **JUnit Foundation**, and **Jupiter Foundation** libraries.

All of the features of **Selenium Foundation** are available regardless of which testing framework you choose. Once the initial configuration is done, the abstraction provided by the **TestBase** interface enables your code to be almost entirely framework-agnostic. This is clearly demonstrated in [ModelTestCore](src/test/java/com/nordstrom/automation/selenium/core/ModelTestCore.java), which contains the implementations for a collection of tests that are invoked from TestNG (via [ModelTest](src/test/java/com/nordstrom/automation/selenium/model/ModelTest.java)), JUnit 4 (via [JUnitModelTest](src/test/java/com/nordstrom/automation/selenium/junit/JUnitModelTest.java)), and JUnit Jupiter (via [JupiterModelTest](src/test/java/com/nordstrom/automation/selenium/jupiter/JupiterModelTest.java)).

#### Learn more about...
* [TestNG Support](docs/TestNGSupport.md#introduction)
* [JUnit 4 Support](docs/JUnit4Support.md#introduction)
* [Jupiter Support](docs/JupiterSupport.md#introduction)

## Essential Settings 

You'll probably find that the defaults assigned to most settings will suffice in most basic scenarios. However, it's likely that you'll need to override one or more of the following. The **Property Name** column indicates the name of the System property associated with the setting. To override a setting, you can either add a line for the setting to your _settings.properties_ file or define a System property. 

| Setting | Property Name | Default |
| --- | --- |:---:|
| **`BROWSER_NAME`** | `selenium.browser.name` | _(none)_ * |
| **`TARGET_HOST`** | `selenium.target.host` | `localhost` |
| **`TARGET_PATH`** | `selenium.target.path` | `/` |

\* NOTE: To obtain instances of the "current" browser, you need to specify either **`BROWSER_CAPS`** or **`BROWSER_NAME`**. For details, see [Configuring Project Settings](docs/ConfiguringProjectSettings.md#introduction). 

## Overriding Defaults 

**SeleniumConfig** searches a series of locations for a _settings.properties_ file. This file will typically be stored in your user "home" folder. Any settings declared in this file will override the defaults assigned in the **SeleniumSettings** enumeration. Settings that are declared as System properties will override both the defaults assigned by **SeleniumSettings** and settings declared in _settings.properties_. For example: 

| _settings.properties_ |
| --- |
| selenium.target.host=my.server.com |
| selenium.browser.name=chrome |

This sample _settings.properties_ file overrides the values of **TARGET_HOST** and **BROWSER_NAME**. The latter can be overridden by System property declaration: 
> `-Dselenium.browser.name=firefox`

The hierarchy of evaluation produces the following results: 

> **BROWSER_NAME** = <mark>firefox</mark>; **TARGET_HOST** = <mark>my.server.com</mark>; **TARGET_PATH** = <mark>/</mark> 

> Written with [StackEdit](https://stackedit.io/).
