## Change log
----------------------

Version 5.4-SNAPSHOT
-------------

CHANGED:

- the javadoc jar holds no web fonts any more, which made it about 4 MB larger; the pages use the fonts of the system

Version 5.3.1
-------------

The option dialog frees its window when it has closed. The public API and the runtime dependencies are those of 5.3;
the build moves to Gradle 9.9.4.

### Fixed
- `JOptionPaneExtensions.getSelectedOption` disposes its dialog once it has closed, as `JOptionPane.showOptionDialog` disposes its own. Until now the dialog was only hidden and kept its native window and the panel it showed, with whatever was typed into it, until its owner window was disposed, at the latest when the application ended (#40).

### Changed
- `EnumComboBoxModel` builds its sets and its map with `SetFactory` and `MapFactory` of silly-collection. An internal change: the public API is the one of 5.3 (#41, #46).
- Test and build dependencies updated; none of them is in the published POM, whose seven runtime dependencies are those of 5.3: icon-img-extensions 4.1 to 4.2, miglayout-swing 11.4.3 to 11.5.2, randomizer 10.3 to 10.7, test-object 9 to 9.1, Lombok 1.18.46 to 1.18.48 and the Gradle plugin `io.freefair.lombok` 9.5.0 to 9.8.3, Spotless 8.10.4 to 8.12.0, japicmp 0.26.5 to 0.28.0, the versions plugin 0.61.0 to 0.67.0, version-catalog-update 1.1.1 to 1.1.2 (#41) and JaCoCo 0.8.15 to 0.8.16 (#45).
- Gradle wrapper updated from 9.8.2 to 9.9.4, and `gradle-wrapper.properties` names the SHA-256 of the distribution (`distributionSha256Sum`), so the wrapper refuses a distribution it downloads whose checksum differs. `make gradle-update` raises the wrapper to the newest stable Gradle and checks the wrapper jar against the checksum Gradle publishes for it (#41, #42, #44).
- `make version-catalog-update` and `make dependency-updates` offer a dependency on a stable version only stable versions, no milestone, release candidate or snapshot (#43).
- `actions/setup-java` v6.3.0 in the three workflows (#45).

Version 5.3
-------------

The base frames, windows, dialogs and panels keep the identity of `Object` for `equals` and `hashCode`, so Swing's
layouts and keyboard manager no longer lose them; the option dialog opens over its parent; the dependencies move to
jobj-core 10.0 and silly-collection 30.0.

### Changed
- Runtime dependency `jobj-core` updated from 9.1 to 10.0 (#27). jobj-core 10.0 needs Java 25, as this library does, removes twelve types and changes the answers of seven methods (its CHANGELOG, BREAKING CHANGES). swing-base-components links against none of the removed types or changed methods. **Note:** a project that gets jobj-core through swing-base-components and uses one of those types or methods itself reads the BREAKING CHANGES of jobj-core 10.0.
- Runtime dependency `silly-collection` updated from 28.3 to 30.0 (#28). The combo box models pick their first element with `ListExtensions.getFirst` (`AbstractComboBoxModel`, `AbstractMutableComboBoxModel`, `EnumComboBoxModel`), which gives a null first element as null since silly-collection 29.1, where it threw, so `new AbstractComboBoxModel(Arrays.asList(null, x))` builds with a null selected item where it threw a `NullPointerException`. silly-bean 3.0 no longer comes with it. **Note:** a project that got silly-bean through swing-base-components declares it itself.
- The build compares the public API with the last release by japicmp, as the family's libraries do (`gradle/api-compatibility.gradle`, baseline 5.2.1): a minor or patch release fails on a binary or source incompatible change unless `gradle/api-compatibility-exclusions.gradle` documents it with its reason and issue (#36).
- The Gradle daemon runs on Java 25 whatever JVM starts it (`gradle/gradle-daemon-jvm.properties`), and every GitHub Action is pinned by its commit.

### Removed
- The protected `canEqual(Object)` that Lombok generated for `AbstractApplicationFrame`, `BaseCardLayoutPanel`, `BaseDialog`, `BaseFrame`, `BasePanel`, `BaseWindow` and `PanelDialog` is gone with their value equality (#35). Removing it is binary incompatible for a class that calls it; no consumer of the family does (the seven consumers on the family's list, 1482 Java files, 0 references), so this stays a minor, with the seven removals documented as accepted in `gradle/api-compatibility-exclusions.gradle`.

### Fixed
- `JOptionPaneExtensions.getSelectedOption` opens the dialog over the parent component it is given instead of in the middle of the screen; without a parent it stays centred on the screen (#29).
- `BaseFrame`, `AbstractApplicationFrame`, `BaseWindow`, `BaseDialog`, `PanelDialog`, `BasePanel` and `BaseCardLayoutPanel` keep the identity `equals` and `hashCode` of `Object`. Their hash code no longer follows their state, so `GroupLayout`, the keyboard manager and other hash-based structures of Swing no longer lose them when their state changes (#35). **Note:** a project that used one of them as a key by its generated hash code gets identity now; `equals` was identity already.

Version 5.2.1
-------------

### Fixed
- The module required `lombok` without `static`. Lombok is compile-only, so on the module path the module did not resolve (`FindException: Module lombok not found, required by io.github.astrapisixtynine.swing.base.components`). The descriptor says `requires static lombok` now, and the module resolves on the module path. `ModulePathTest` resolves the built jar with the runtime class path on the module path (#21).
- Runtime dependency `silly-collection` updated from 28.1 to 28.3. With 28.1, it and its `comparator-extensions` 2 put the milestone `commons-collections4` 4.5.0-M2 on the consumers' runtime class path; with 28.3, `commons-collections4` resolves to the release 4.6.0 (#23).
- The issue templates' front matter has its line breaks back, so GitHub offers the templates in the "New issue" chooser again (#7).

### Changed
- Publishing goes to the Central Portal through the nmcp settings plugin 1.6.2, and the signing subkey signs (`GPG_KEY_ID`). The OSSRH staging repository that 5.2's `publishing` block uploaded to is removed, together with its insecure-checksums property. An upload runs only in CI and a release only from a `RELEASE-*` tag. A release without a key, or with only half a key, is refused. A manual run of `publish.yml` asks whether to publish a snapshot or a release (#13).
- The tests get their display from the plugin `io.github.astrapi69.own-display` 1.0, an Xvfb of the build's own with fluxbox on it, instead of from `xvfb-run`. A test class that leaves no result fails the build, through the plugin `io.github.astrapi69.test-results-complete` 1.0 (#15, #19).
- Every workflow runs Gradle on JDK 25. Gradle wrapper updated from 9.7.0 to 9.8.2 and Spotless from 8.10.0 to 8.10.4 (#17).
- A pre-commit hook refuses a commit whose files Spotless would format, activated with `git config core.hooksPath .githooks` (#3).
- The Gradle dependency graph is submitted to GitHub, so Dependabot sees this build's dependencies (#5).
- README: the dead badges and links are replaced, and the donation section is now "Support this project", without cryptocurrency addresses. `.github/FUNDING.yml` names the family's funding channels (#9, #11).

Version 5.2
-------------

### Added
- Github-actions workflow `publish.yml` that publishes a `RELEASE-*` tag to Maven Central, and the make targets `central-list`, `central-upload`, `central-upload-repository` and `central-drop` for the OSSRH staging api.
- Unit tests for the `showOptionDialog` method in the `OptionDialog` class, covering default options, custom options, icon support, headless environments, and null message handling.
- Comprehensive Javadoc for all test methods to improve readability and documentation.
- Publishing repository configuration for the Central Portal (releases over the OSSRH staging API, snapshots to central.sonatype.com) with credentials from CENTRAL_USERNAME/CENTRAL_PASSWORD or the gradle properties centralUsername/centralPassword.
- New gradle file `tagging.gradle` with the `tagRelease` task based on a plain git `Exec` task.
- New gradle plugin `org.gradle.toolchains.foojay-resolver-convention` for automatic JDK provisioning.

### Fixed
- The `javadoc` task excluded all classes and produced an empty javadoc jar.
- The assertj-swing robot test killed the test JVM through the `CloseWindow` adapter (`System.exit` on `windowClosed`), so gradle reported it as skipped; the adapter was removed from the test and the `FrameFixture` is now released with `cleanUp`.
- The five `@Disabled` `DialogExtensionsTest` methods were rewritten as real assertj-swing robot tests: the modal dialog is shown on a daemon thread and the robot clicks the buttons, with a programmatic `doClick` fallback for displays without a window manager.
- The `@Disabled` `JDialogFactoryTest` method was enabled as a real unit test that verifies the created dialog.
- `EnumComboBoxModel` ordered its items by the enum values' identity hash (HashSet), so the order was not the declaration order and could change between JVM runs; the items are now kept in a `LinkedHashSet` in declaration order (#1).

### Changed
- The minimum Java version was raised from 17 to 25. The jar is compiled to class file version 69, so consumers need a Java 25 runtime.
- Gradle wrapper updated from 8.11 to 9.7.0.
- Interactive demo classes renamed from `*Test` to `*Demo` so that only real unit tests are discovered by the test engine.
- Removed the grgit gradle plugin; the `tagRelease` task now uses a plain git `Exec` task, so the gradle configuration cache works without workarounds.
- Removed unused test dependencies `meanbean`, `mockito-core`, `file-worker` and `silly-io`.
- Makefile no longer hardcodes `JAVA_HOME`.
- Github-actions workflow: removed obsolete ossrh secrets, updated `setup-gradle` to v4 and `codecov-action` to v5.
- Github-actions workflow runs the build under Xvfb, so the assertj-swing robot tests are executed in CI instead of being skipped.

### Updated
- Runtime dependency `menu-action` updated from 4.1 to 5.1, which itself requires Java 25.
- Runtime dependency `model-data` updated from 3.1 to 3.2.1.
- Ran `versionCatalogUpdate` to refresh Gradle version catalog dependencies.
- Updated dependencies and plugins to their latest milestone versions.
- Noted dependencies with newer milestone versions for future updates.

CHANGED:

- update of lombok dependency to new patch version 1.18.36
- update of gradle-plugin dependency 'io.freefair.gradle:lombok-plugin' to new version 8.11
- update of dependency io.github.astrapi69:silly-io to new version 3.5

Version 5.1
-------------

ADDED:

- **TextAreaOutputStream**: A new `OutputStream` implementation that allows redirecting console output (e.g., `System.out` and `System.err`) to a `JTextArea` in a Swing UI, making it possible to capture and display console messages within the application.
  - Added example usage to demonstrate how to redirect `System.out` and `System.err` to `TextAreaOutputStream` for displaying logs in a UI component.
- **TeeOutputStream**: A new `OutputStream` implementation that duplicates output to two streams simultaneously. Useful for copying output to both the original console stream and a secondary destination, such as `TextAreaOutputStream`.

CHANGED:

- update gradle to new version 8.11
- update of Gradle plugin com.diffplug.spotless:spotless-gradle-plugin to new version 7.0.0.BETA4
- update of Gradle plugin nl.littlerobots.version-catalog-update to new version 0.8.5
- update of Gradle plugin org.ajoberstar.grgit to new version 5.3.0
- update of Gradle plugin io.freefair.lombok to new version 8.10.2
- update of dependency io.github.astrapi69:awt-extensions to new version 2.0
- update of dependency io.github.astrapi69:file-worker to new version 19.0
- update of dependency io.github.astrapi69:jobj-core to new version 9.1
- update of dependency io.github.astrapi69:silly-collection to new version 28.1
- update of dependency io.github.astrapi69:silly-io to new version 3.2
- update of dependency org.apache.logging.log4j:log4j-core to version 3.0.0-beta2
- update of test dependency org.junit.jupiter:junit-jupiter to new version 5.11.3
- update of test dependency org.junit.platform:junit-platform-launcher to new version 1.11.3


Version 5.0
-------------

ADDED:

- new document class DecimalNumberValuesDocument for decimal number values
- new test dependency mockito-core
- new factory method for create the application configuration file name and the application configuration file
- new libs.versions.toml file for new automatic catalog versions update

CHANGED:

- rename module to 'io.github.astrapisixtynine.swing.base.components'
- update gradle to new version 8.10.2
- update of gradle-plugin dependency 'com.diffplug.spotless:spotless-plugin-gradle' to new minor version 7.0.0.BETA1
- update of dependency jobj-core version to 9
- update of dependency menu-action version to 4.0
- update of dependency awt-extensions to new major version 1.2
- update of test dependency file-worker version to 17.4
- update of test dependency miglayout-swing version to 11.4.2
- update of test dependencies junit-jupiter-* version to 5.11.1

Version 4.2
-------------

CHANGED:

- update gradle to new version 8.5-rc-3
- update of gradle-plugin dependency 'io.freefair.gradle:lombok-plugin' to new version 8.4
- update of gradle-plugin dependency 'com.github.ben-manes.versions.gradle.plugin' to new version 0.50.0
- update of gradle-plugin dependency 'org.ajoberstar.grgit:grgit-gradle' to new version 5.2.1
- update of gradle-plugin dependency 'com.diffplug.spotless:spotless-plugin-gradle' to new version 6.22.0
- update of dependency menu-action version to 3.4
- update of dependency jobj-core version to 8.1
- update of dependency silly-math to new major version 2.3
- update of test dependency file-worker version to 17.1
- update of test dependency randomizer to new minor version 10.2
- update of test dependency test-object version to 8.2
- update of test dependency silly-io version to 3
- update of test dependency miglayout-swing version to 11.2
- update of test dependencies junit-jupiter-* version to 5.10.1

Version 4.1
-------------

ADDED:

- missing exports to class module-info.java file

Version 4
-------------

ADDED:

- new field toolbar to class AbstractApplicationFrame
- new class module-info.java that provides this library as a module
- new module dependency awt-extensions in version 1.1

CHANGED:

- update gradle to new version 8.4-rc-1
- update of lombok dependency to new patch version 1.18.30
- update of dependency menu-action version to 3.3
- update of dependency model-data to new minor module version 3.1
- update of test module dependency icon-img-extensions version to 3.2
- removed of dependency 'org.swinglabs.swingx:swingx-all' that is not supported anymore and is not provided as a module
- removed of dependency 'javax.help:javahelp' that is not provided as a module
- remove all classes and methods that are related to dependency 'org.swinglabs.swingx:swingx-all'
- remove all classes and methods that are related to dependency 'javax.help:javahelp'
- moved all actions from package io.github.astrapi69.swing.action to io.github.astrapi69.swing.base.action
- remove of class AwtExtensions
- remove of interface Keystrokes
- remove of class GraphicsDeviceExtensions
- remove of class ScreenSizeExtensions

Version 3
-------------

CHANGED:

- update of JDK to newer version 17
- update gradle to new version 8.3
- update of gradle-plugin dependency 'io.freefair.gradle:lombok-plugin' to new version 8.3
- update of gradle-plugin dependency 'com.github.ben-manes.versions.gradle.plugin' to new version 0.48.0
- update of gradle-plugin dependency 'com.diffplug.spotless:spotless-plugin-gradle' to new version 6.21.0
- update of dependency silly-collection to new major version 27
- update of test dependency icon-img-extensions version to 3
- update of test dependency file-worker version to 17
- update of test dependencies junit-jupiter-* version to 5.10.0

Version 2.7
-------------

ADDED:

- new extension method to extension class JOptionPaneExtensions for add a custom Icon to the JOptionPane and a custom Icon to the JDialog
- new file importorder.properties for formatting issues with spotless

CHANGED:

- update of test dependency icon-img-extensions to new minor version 2.1

Version 2.6
-------------

ADDED:

- new dependency silly-math in version 2.2

CHANGED:

- update gradle to new version 8.3-rc-1
- update of gradle-plugin dependency 'io.freefair.gradle:lombok-plugin' to new version 8.1.0
- update of gradle-plugin dependency 'com.diffplug.spotless:spotless-plugin-gradle' to new version 6.20.0
- update of test dependencies junit-jupiter-* version to 5.10.0-RC2
- moved document classes from swing-components repository to this repository
- moved 'filechooser' classes from swing-components repository to this repository
- moved model classes from swing-components repository to this repository

Version 2.5
-------------

ADDED:

- new methods for add components to JInternalFrame and to ApplicationPanelFrame

CHANGED:

- update gradle to new version 8.2-rc-2
- update of gradle-plugin dependency 'com.github.ben-manes.versions.gradle.plugin' to new version 0.47.0
- moved all classes from package utils to new package util

Version 2.4
-------------

ADDED:

- new base panel for info or about dialogs with corresponding model object
- new info or about dialog

CHANGED:

- update gradle to new version 8.1.1
- update of gradle-plugin dependency 'io.freefair.gradle:lombok-plugin' to new version 8.0.1
- update of gradle-plugin dependency 'com.github.ben-manes.versions.gradle.plugin' to new version 0.46.0
- update of gradle-plugin dependency 'org.ajoberstar.grgit:grgit-gradle' to new version 5.2.0
- update of gradle-plugin dependency 'com.diffplug.spotless:spotless-plugin-gradle' to new version 6.18.0
- update of lombok dependency to new patch version 1.18.26
- update of dependency menu-action version to 2.7
- update of dependency jobj-core version to 7.1
- update of dependency silly-collection to new major version 21
- update of test dependency randomizer to new major version 9
- update of test dependency silly-io version to 2.2
- update of test dependency miglayout-swing version to 11.1

Version 2.3
-------------

ADDED:

- new enum for represent the frame mode

CHANGED:

- update gradle to new version 7.6
- update of gradle-plugin dependency 'com.diffplug.spotless:spotless-plugin-gradle' to new version 6.12.1
- update of gradle-plugin dependency 'com.github.ben-manes.versions.gradle.plugin' to new version 0.44.0
- update of gradle-plugin dependency 'io.freefair.gradle:lombok-plugin' to new version 6.6.1
- update of dependency menu-action version to 2.6
- update of dependency silly-collection to new minor version 20.2
- update of test dependency file-worker version to 11.6
- update of test dependency test-object version to 7.2

Version 2.2
-------------

ADDED:

- new panel class with a JDesktopPane
- new panel class with a JLabel
- new methods for replace Components in extension class ReplaceContentExtensions
- new method replaceMainComponent in class AbstractApplicationFrame that replaces the main component in the frame

CHANGED:

- removed unused test dependency commons-text
- moved class ReplaceContentExtensions to a more appropriate package 'io.github.astrapi69.swing.component.replace'
- update of dependency model-data to new minor module version 2.1
- update of test dependency file-worker module version to 11.4

Version 2.1
-------------

CHANGED:

- update of test dependency file-worker version to 11.3
- update of dependency model-data to new major version 2
- removed dependency io.github.astrapi69:jobj-reflect
- update of test dependency junit-jupiter-api to new patch version 5.9.1
- update of test dependency icon-img-extensions to new major version 2

Version 2
-------------

ADDED:

- new method for create a Dialog component from the given JPanel object with title and focus component
- new method that can enable or disable a component and all it descendants
- new dependency io.github.astrapi69:jobj-reflect in version 1
- new test dependency org.assertj:assertj-swing in version 3.17.1
- new test dependency io.github.astrapi69:junit-jupiter-extensions in version 1.1

CHANGED:

- update of JDK to newer version 11
- update gradle to new version 7.5.1
- update of gradle plugin dependency io.freefair.gradle:lombok-plugin to new version 6.5.1
- update of gradle plugin dependency com.diffplug.spotless:spotless-plugin-gradle to new version 6.11.0
- update of dependency silly-collection to new major version 20
- update of dependency jobj-core version to 7
- update of dependency throwable to new minor version 2.3
- update of test dependency file-worker version to 11.2
- update of test dependency test-objects version to 7.1
- update of test dependency silly-io version to 2.1
- update of test dependency junit-jupiter-api version to 5.9.0
- update of test dependency miglayout-swing version to 11.0

Version 1.4
-------------

ADDED:

- new method for create a Dialog component from the given JPanel object and other related parameters

  CHANGED:

- update gradle to new version 7.4.2
- update of lombok dependency to new patch version 1.18.24
- update of gradle plugin dependency io.freefair.gradle:lombok-plugin to new version 6.4.3
- update of gradle plugin dependency com.diffplug.spotless:spotless-plugin-gradle to new version 6.6.1
- update of test dependency randomizer to new minor version 8.6
- update of dependency silly-collections to new minor version 18.2
- removed enum RenderMode, is now in new module repository component-model

Version 1.3
-------------

ADDED:

- new factory method in class AbstractApplicationFrame for set the application name
- new factory method in class AbstractApplicationFrame for set the application configuration directory name
- new enum RenderMode created that indicates in which render mode a component is

CHANGED:

- update gradle to new version 7.4.1
- update of gradle plugin dependency com.github.ben-manes.versions.gradle.plugin to new version 0.42.0
- update of gradle plugin dependency com.diffplug.spotless:spotless-plugin-gradle to new version 6.3.0
- update of gradle plugin dependency io.freefair.gradle:lombok-plugin to new version 6.4.1
- update of test dependency file-worker version to 8.2
- update of test dependency test-objects version to 6
- update of test dependency silly-io version to 1.9
- update of test dependency icon-img-extensions version to 1.2

Version 1.2
-------------

ADDED:

- new method in class DialogExtensions for confirm messages
- new class ComponentExtensions for provide extension methods for components
- new method getComponentByName in class ComponentExtensions for resolve a component with a name
- new enum class BaseMenuId for add a unique id to a menu or menu item
- new helper method for get a map with all ids from enum BaseMenuId
- new menu items 'toggle to fullscreen' and 'exit' to the file menu
- update of test dependency test-objects version to 5.7

CHANGED:

- update gradle to new version 7.3.3
- update of dependency com.github.ben-manes.versions.gradle.plugin to new version 0.41.0
- update of dependency jobj-core version to 5.3
- update of dependency model-data version to 1.12
- update of dependency menu-actions version to 1.4
- update of test dependency test-objects version to 5.7
- update of test dependency silly-io version to 1.7
- return type to general class JMenu in factory method newDesktopMenu from class AbstractApplicationFrame
- moved class ShowLicenseFrameAction from module swing-components to this module
- moved help components from module swing-components to this module
- renamed package panels to panel


Version 1.1
-------------

CHANGED:

- moved dialog classes from swing-components repository to this repository
- moved GraphicsDeviceExtensions class from swing-components repository to this repository

Version 1
-------------

ADDED:

- new CHANGELOG.md file created
- all relevant classes from swing-components repository

Notable links:
[keep a changelog](http://keepachangelog.com/en/1.0.0/) Don’t let your friends dump git logs into
changelogs
