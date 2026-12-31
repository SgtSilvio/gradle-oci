# Changelog

## 0.32.0

_2026-10-27_

### ✨ Improvements
- Optimization: mount a blob only once per repository when pushing multiple images

### ℹ️ Miscellaneous
- Updated dependencies


## 0.31.0

_2026-10-07_

### ✨ Improvements
- Treat registry tokens more opaque: any parsing of a registry token is only to get optional information and if parsing fails it will not lead to an error

### 🐞 Bug fixes
- Allow any character in query parameters to token authentication endpoint by using form URL encoding #157

### ℹ️ Miscellaneous
- Updated dependencies


## 0.30.0

_2026-08-07_

### ✨ Improvements
- Allow registry auth servers to return more scopes than requested, for example Harbor can include `[pull,push]` scopes although only `[pull]` was requested


## 0.29.0

_2026-08-05_

### ✨ Improvements
- Improve registry compatibility by not sending basic authentication proactively #144

### ℹ️ Miscellaneous
- Updated dependencies


## 0.28.0

_2026-07-17_

### 🌟 Features
- Support Amazon ECR public registries: remove scope parsing of authentication challenge because an Amazon ECR public registry returns `aws` as scope #141

### ✨ Improvements
- Align image dependencies to Gradle's dependencies DSL
  If you had added an image dependency on your project like:
  ```kotlin
  imageDependencies {
      runtime(project)
  }
  ```
  you need to now use the `project()` dependency factory function:
  ```kotlin
  imageDependencies {
      runtime(project())
  }
  ```

### ℹ️ Miscellaneous
- Updated dependencies


## 0.27.0

_2026-04-29_

### ✨Improvements
- Allow using centrally declared registries in `--registry` option of push tasks #130


## 0.26.0

_2026-04-27_

### 🌟 Features
- Central registry declaration similar to central repository declaration #125 #129
  Apply the plugin to the `settings.gradle.kts` script in addition to the `build.gradle.kts` script and configure `oci.registries` (and potentially `oci.imageMapping`)
  ```kotlin
  plugins {
      id("io.github.sgtsilvio.gradle.oci") version "0.26.0"
  }
  dependencyResolutionManagement {
      repositories {
          mavenCentral()
      }
      oci {
          registries {
              dockerHub {
                  optionalCredentials()
              }
          }
      }
  }
  ```

### ℹ️ Miscellaneous
- Updated dependencies


## 0.25.0

_2026-03-01_

### ✨ Improvements
- Support Gradle 9.1.0 and newer (minimum required Gradle version has been bumped to 8.3)
- `DockerLayerTask` can now use parent images from dependencies
  Before if you had a task like the following:
  ```kotlin
  tasks.register("fooOciLayer", oci.dockerLayerTaskClass) {
      from = "library/eclipse-temurin:25-jre-noble"
      platform = oci.platform("linux", "amd64")
      command = "your command"
      destinationDirectory = layout.buildDirectory.dir("oci/layers")
      classifier = "foo@linux,amd64"
  }
  ```
  then this task will now be configured like:
  ```kotlin
  tasks.register("fooOciLayer", oci.dockerLayerTaskClass) {
      dependencies(oci.parentImageDependencies.create("foo") {
          runtime("library/eclipse-temurin:25-jre-noble")
      })
      platform = oci.platform("linux", "amd64")
      command = "your command"
      classifier = "foo@linux,amd64"
  }
  ```
- Configure `OciLayerTask.destinationDirectory` to `build/oci/layers` by convention

### ℹ️ Miscellaneous
- Updated dependencies


## 0.24.0

_2025-07-15_

### ✨ Improvements
- Added `OciRegistryTask` as abstract base class for `LoadOciImageTask` and other similar tasks

### 🐞 Bug fixes
- Always retry `OciRegistryApi.mountBlobOrCreatePushUrl` without mounting to support Harbor (and maybe additional registries)
- Fixed `DockerLayerTask` `ENV` line in internally generated Dockerfile

### ℹ️ Miscellaneous
- Updated dependencies


## 0.23.0

_2025-05-10_

### ✨ Improvements
- Support Gradle 8.14
- Improved `OciCopySpec` DSL
  - Disallow weird and ambiguous combinations of `from` and `into`:
    ```kotlin
    oci.copySpec {
        from(files)
        from(files) {
            from(files) // not allowed anymore
            from(files) { // not allowed anymore
            }
            into("dir")
            into("dir") { // not allowed anymore
            }
        }
        into("dir") // not allowed anymore
        into("dir") {
            from(files)
            from(files) {
            }
            into("dir") // not allowed anymore
            into("dir") {
            }
        }
    }
    ```
  - All methods return the current `OciCopySpec`, never a child, to avoid confusing chaining

### 🐞 Bug fixes
- Fix configuration cache incompatibility

### ℹ️ Miscellaneous
- Updated dependencies


## 0.22.0

_2025-02-11_

### ✨ Improvements
- Use `oci.registry.mirror.` prefix for URL mapping property


## 0.21.0

_2025-02-03_

### ✨ Improvements
- Remove `layers {}` from `OciImageDefinition.Variant(Scope)` and move `layer(name) {}` methods one level up
- Append platform to tags in `manifest.json` in OCI image layouts (`OciImagesLayoutTask`) to disambiguate multiple platforms

### 🐞 Bug fixes
- Fix `docker` command not found on Windows


## 0.20.2

_2025-01-31_

### ✨ Improvements
- The `LoadOciImage(s)Task` and `DockerLayerTask` now search more reliably for the Docker executable in `System.getenv("PATH")`
  For example, when the Gradle daemon is started via IntelliJ on MacOS, the `PATH` is usually only `/usr/bin:/bin:/usr/sbin:/sbin`, missing `/usr/local/bin` to find `docker`.

### ℹ️ Miscellaneous
- Updated dependencies


## 0.20.1

_2025-01-27_

### 🐞 Buf fixes
- Fix `LoadOciImagesTask` when selecting all platforms


## 0.20.0

_2025-01-27_

### 🌟 Features
- Added `OciImagesLayoutTask` and `OciImageLayoutTask` that create OCI image layouts
  - An `...OciImageLayout` task is registered for every image definition
  - An `...OciImageLayoutTar` task is registered for every `OciImagesLayoutTask`
  - Compatible with `docker load` both with the old format and with the containerd feature enabled

### ✨ Improvements
- Support loading images to the Docker daemon with a different platform
- Support running `DockerLayerTask`s using Docker with the containerd feature enabled


## 0.19.0

_2025-01-22_

### 🌟 Features
- Added `LoadOciImagesTask` and `LoadOciImageTask` that allow loading OCI images to the Docker daemon
  - A `load...OciImage` task is registered for every image definition
  - Aligned naming of `OciPushTask` and `OciPushSingleTask` to `PushOciImagesTask` and `PushOciImageTask`

### ✨ Improvements
- improved convention for createdBy layer metadata to contain more context from `gradle-oci: $layerName` to `$group:$name:$version[ > $imageDefName image][ > $layerName] (gradle-oci)`

### ℹ️ Miscellaneous
- Updated dependencies


## 0.18.0

_2024-12-13_

### 🌟 Features
- Support to build layers with docker for easier migration of existing images (for example with `RUN apt install ...` commands)

### ℹ️ Miscellaneous
- Updated dependencies


## 0.17.0

_2024-12-02_

### 🌟 Features
- Better modeling of OCI variants and their attributes that fits better with both the OCI model and the Gradle model
  - Only 1 OCI variant for each platform instead of 2 of which one was internal previously
  - Differentiation between an OCI image variant (with layers) and an OCI image index variant
    The `io.github.sgtsilvio.gradle.distributiontype` attribute can have the value `oci-image-index` in addition to `oci-image`
  - The `io.github.sgtsilvio.gradle.platform` attribute does not have weird non-platform values `universal` and `multi` anymore
    `universal` is modeled by not setting the attribute which fits well to the semantics of Gradle attributes
    `multi` is handled via the `oci-image-index` distribution type
  - The new model allows for a more robust image dependency resolution. The previous model was a bit hacky and required some workarounds.
- Support Gradle 8.11
  - Support `requireFeature `new in Gradle 8.11 (https://docs.gradle.org/8.11/release-notes.html#api-for-selecting-variants-by-feature-name)
  - Avoid deprecation warnings

### ✨ Improvements
- Changed `OciImageDefinition.capabilities` to a `SetProperty<Capability>`

### ℹ️ Miscellaneous
- Require Gradle 7.6.4 or 8.3 or higher (instead of 7.4 or higher)
- Updated dependencies


## 0.16.0

_2024-09-09_

### 🌟 Features
- New and improved extension of test suites and test tasks: `OciTestExtension`
  (accessible via `OciExtension.of(TestSuite/TaskProvider<Test>)`)
  Example of old version:
  ```kotlin
  ociImageDependencies.forTest(tasks.test) {
      runtime("foo:bar:1.2.3")
      val scope2Runtime = runtimeScope("scope2")
      scope2Runtime("foo:bar:2.3.4")
  }
  tasks.named("testOciRegistryData", oci.imagesTaskClass) {
      platformSelector = oci.platformSelector(oci.platform("linux", "amd64"))
  }
  ```
  Example of new version:
  ```kotlin
  oci.of(tasks.test) {
      imageDependencies {
          runtime("foo:bar:1.2.3")
      }
      imageDependencies("scope2") {
          runtime("foo:bar:2.3.4")
      }
      platformSelector = platformSelector(platform("linux", "amd64"))
  }
  ```
  - Added `platformSelector` property
  - Improved declaration of multiple image dependency scopes: `imageDependencies`, `imageDependencies(scope)`
  - Allow configuration on test suite and individual test tasks at the same time
    This allows to restrict platforms on different test suite targets

### ✨ Improvements
- Improve recognizability of parent images as dependencies inside an image definition
  Example of old version:
  ```kotlin
  //imageDefinition.register("main") {
      //allPlatforms {
          parentImages {
              add("foo:bar:1.2.3")
          }
  ```
  Example of new version:
  ```kotlin
  //imageDefinition.register("main") {
      //allPlatforms {
          dependencies {
              runtime("foo:bar:1.2.3")
          }

### ℹ️ Miscellaneous
- Updated dependencies


## 0.15.1

_2024-07-29_

### 🐞 Bug fixes
- Removed unnecessary print statement


## 0.15.0

_2024-07-29_

### 🐞 Bug fixes
- Fixed resolving images from registries where one variant contains the same layer multiple times by duplicating these files


## 0.14.0

_2024-07-28_

### 🌟 Features
- Added `OciExtension.imagesTaskClass` and `pushSingleTaskClass` to avoid importing task classes in build scripts
- Enable registry content filtering without the need to access the underlying repository:
  - Added `OciRegistries.exclusiveContent(Action<in InclusiveRepositoryContentDescriptor>)`
  - Added `OciRegistry.content(Action<in RepositoryContentDescriptor>)`

### 🐞 Bug fixes
- Fixed resolving images from an empty configuration
- Fixed resolving images where one variant contains the same layer artifact file multiple times



## 0.13.0

_2024-07-23_

### 🌟 Features
- Support the GitHub Container Registry
  - Add `OciRegistries.gitHubContainerRegistry {}` convenience function
  - Support registry tokens that are not JWTs
  - Remove authentication challenge validation because the GitHub Container Registry creates unexpected authentication challenges

### ✨ Improvements
- Support duplicate manifest descriptors in image index


## 0.12.0

_2024-07-22_

### 🐞 Bug fixes
- Fixed resolving image inputs where 2 (or more) variants share the same layer artifact file

### ℹ️ Miscellaneous
- Updated dependencies


## 0.11.0

_2024-07-18_

### 🌟 Features
- Fine-grained variants for each platform (more detailed information will be added later)
- Enable selection of a subset of platforms via `PlatformSelector`
- Allow configuring the same layer via multiple scopes (allPlatforms, platformsMatching, specificPlatform)

### ✨ Improvements
- Improved handling of unexpected manifest, config and layer media types by filtering out the corresponding image (that is actually not a real container image, rather a different artifact)
- Improved registry URL encoding/escaping in repository URL for better readability

### 🐞 Bug fixes
- Fixed delayed creation of the destination directory of an `OciCopySpec`

### ℹ️ Miscellaneous
- Updated dependencies

<!---
Added attribute `io.github.sgtsilvio.gradle.platform` (`multi`, `universal` (compatible with all), `<os>,<arch>[,<variant>[,<osVersion>[,<osFeature>(,<osFeature>)*]]]`)

split single variant "OciComponent" into multiple variants: one "OciSinglePlatformVariant" per platform + "OciMultiPlatformVariant" or "OciUniversalVariant"
new variant format in gradle module metadata
new repository api scheme
download only layers of used platforms

added PlatformSelector
added OciExtension.platformSelector(Platform)
Platform is not Comparable anymore

removed OciImageDefinition.configuration
removed OciImageDefinition.component
renamed OciImageDefinition.Bundle(Scope) -> Variant(Scope)

removed ResolvableOciImageDependencies.rootCapabilities
removed ResolvableOciImageDependencies.Reference
added `OciImageReferenceSpec`

removed `OciComponent`
removed `OciComponent.Bundle`, added `OciMetadata`
removed `OciComponent.Bundle.Command`
removed `OciComponent.Bundle.Layer`, added `OciLayerMetadata`
removed `OciComponent.Bundle.Layer.Descriptor`, added `OciLayerDescriptor`

renamed `OciImageMapping.VariantSpec` -> `FeatureSpec`
renamed `OciImageMapping.VariantSpec.featureVariant` -> `featureName`
removed `OciImageMapping.FeatureVariantSpec`

rename `OciImagesInputTask` -> `OciImagesTask`
removed `OciImagesInput`
added `OciImagesTask.ImagesInput`
added `OciImagesTask.VariantInput`
removed `OciImagesTask.imagesInputs`
added `OciImagesTask.images`
added `OciImagesTask.platformSelector`
added `--platform` CLI option to `OciImagesTask`
Selects the platform specified in the format: <os>,<arch>[,<variant>[,<osVersion>[,<osFeature>(,<osFeature>)*]]]. Option can be specified multiple times. If not specified, all supported platforms are selected.
added `OciMultiPlatformImage`, `OciImage`, `OciVariant`, `OciLayer`

renamed `OciComponentTask` -> `OciMetadataTask`
-->


## 0.10.0

_2024-05-31_

### 🌟 Features
- Enable reuse of `OciCopySpec` similar to `org.gradle.api.file.CopySpec`
  - Added `OciExtension.copySpec()` and `OciExtension.copySpec(Action<in OciCopySpec>)` factory methods
  - Added `OciCopySpec.with(OciCopySpec)`
- New features for layer creation in `OciLayerTask`:
  - Enable configuration of digest algorithm via `digestAlgorithm` property of type `OciDigestAlgorithm` with options `SHA_256` (default) and `SHA_512`
  - Enable configuration of layer compression via `compression` property of type `OciLayerCompression` with options `NONE` and `GZIP` (default)
  - Added `mediaType` provider of type `String` derived from `compression`
  - Added `extension` property of type `String` with convention derived from `compression` (`tar` for `NONE`, `tgz` for `GZIP`)
  - Replaced `digestFile` with `digest` provider of type `OciDigest`
  - Replaced `diffIdFile` with `diffId` provider of type `OciDigest`
  - Added `size` provider of type `Long`
- Enable access to the `org.gradle.api.artifacts.Configuration` that belongs to an image definition via `OciImageDefinition.configuration`
- Enable use of providers for capabilities via `OciImageDefinition.Capabilities.add(Provider<String>)`

### ✨ Improvements
- More robust detection of component and layer files in resolved OCI image dependencies
  - Allows different layer artifacts with the same digest
  - Allows different variants to reference the same layer artifact
- Added normalization of some platform variants to support images produced with `containerd` normalization (related issue: https://github.com/docker-library/official-images/issues/16859):
  - The default variant for the architecture `arm64` is `v8`, so for example `linux/arm64` is the same as `linux/arm64/v8`
  - The default variant for the architecture `arm` is `v7`, so for example `linux/arm` is the same as `linux/arm/v7`
- The destination directory of an `OciCopySpec` is only created if there are source files
- Simplified build output of layers
  - Removed one subfolder level: `oci/images/$imageDefName/$layerName` => `oci/images/$imageDefName`
  - Replaced `.diffId` and `.digest` files with a single `.properties` file
- Improved naming of layers downloaded from a registry
  - Include the layer digest (truncated) into the filename instead of a counter so the name is not dependent on the order of layers
  - Include file extension derived from the media type
- Transformation of image from a registry to an OCI component is now also deterministic in the edge case of duplicate platforms in the image index
- Renamed `OciLayerTask.tarFile` to `file`
- Renamed `OciComponentTask.componentFile` to `file`
- Renamed `OciDigestAlgorithm.ociPrefix` to `id`
- Renamed `OciDigestAlgorithm.algorithmName` to `standardName`

### 🐞 Bug fixes
- The default capability for image definitions with a name other than `main` is now added to the Gradle configuration and not only to the OCI component

### ℹ️ Miscellaneous
- Updated dependencies


## 0.9.0

_2024-03-28_

### 🌟 Features
- Added `ociImageDependencies` extension
  - Can be used to declare dependencies for test tasks:
    ```
    ociImageDependencies.forTest(tasks.test) {
        runtime(...)
    }
    ```
    Replaces the old syntax:
    ```
    oci {
        imageDependencies.forTest(tasks.test) {
            add(...)
        }
    }
    ```
  - Can be used to declare dependencies for test suites:
    ```
    testing {
        suites {
            "test"(JvmTestSuite::class) {
                ociImageDependencies {
                    runtime(...)
                }
            }
        }
    }
    ```

### ℹ️ Miscellaneous
- Updated dependencies


## 0.8.0

_2024-03-16_

### 🌟 Features
- Added support for multiple tags on an OCI image dependency
  - Existing APIs for a single tag:
    - `.tag("tag1")`
    - `.tag(provider { "tag1" })`
  - Additional APIs for multiple tags:
    - `.tag("tag1", "tag2")`
    - `.tag(setOf("tag1", "tag2"))`
    - `.tag(provider { setOf("tag1", "tag2") })`
  - All above APIs can be called in a chain multiple times, for example `.tag("tag1").tag("tag2", "tag3")`
  - `"."` is a placeholder for the default tag of the dependency, for example `.tag(".", "latest")` keeps the tag and additionally adds a `latest` tag (previously this was only possible by declaring the dependency twice, once without any call to `tag` and secondly with `.tag("latest")`)
- Added command line options registry, url, credentials for tasks of type `OciPushTask`:
  - `--registry`: Pushes to the registry defined with the specified name in `oci.registries`.
  - `--url`: Pushes to the specified registry URL.
  - `--credentials`: Authenticates to the registry using the credentials with the specified id.
- Added `push{imageDefinitionName}OciImage` tasks of type `OciPushSingleTask` for every image definition (task name is `pushOciImage` for the `main` image definition) with command line options:
  - `--name`: Names the image. If not specified, the imageName defined in the image definition is used.
  - `--tag`: Tags the image. Option can be specified multiple times. The value `.` translates to the imageTag defined in the image definition. If not specified, the imageTag defined in the image definition is used.
- Added `OciRegistry.optionalCredentials()`

### ✨ Improvements
- Improved syntax for adding constraints to `OciImagesDependencies` (similar to Gradle's [strongly-typed dependencies block](https://docs.gradle.org/8.7-rc-3/release-notes.html#support-for-constraints-in-jvm-test-suite-dependencies-block))
  - `constraint(DependencyConstraint)` →
    `add(DependencyConstraint)`
  - `constraint(CharSequence)` →
    `add(constraint(CharSequence))`
  - `constraint(Project)` →
    `add(constraint(Project))`
  - `constraint(Provider<MinimalExternalModuleDependency>)` →
    `add(constraint(Provider<MinimalExternalModuleDependency>))`
  - `constraint(ProviderConvertible<MinimalExternalModuleDependency>)` →
    `add(constraint(ProviderConvertible<MinimalExternalModuleDependency>))`
  - New APIs:
    - `add(DependencyConstraint)`
    - `add(DependencyConstraint, Action<in DependencyConstraint>)`
    - `add(Provider<out DependencyConstraint>)`
    - `add(Provider<out DependencyConstraint>, Action<in DependencyConstraint>)`
    - Factories for dependency constraints:
      - `constraint(CharSequence)`
      - `constraint(Project)`
      - `constraint(Provider<out MinimalExternalModuleDependency>)`
      - `constraint(ProviderConvertible<out MinimalExternalModuleDependency>)`

### 🐞 Bug fixes
- Fix possible layer corruption during download because of invalid retries after partial data has already been received
- Fix compatibility with Configuration Cache (`java.time.Instant` could not be serialized)

### ℹ️ Miscellaneous
- Updated dependencies


## 0.7.0

_2024-01-20_

### ✨ Improvements
- `OciRegistryDataTask` only stores necessary layers (previously unnecessary layers could be stored when a parent image has more architectures then the final image)

### ℹ️ Miscellaneous
- Updated dependencies


## 0.6.0

_2024-01-03_

### 🌟 Features
- Set classifier of artifacts (`OciComponent` and `OciLayer`) when publishing OCI image variants
- Added `classifier` property to `OciLayer` and `OciComponentTask`
- Added `destinationDirectory` property to `OciComponentTask`
- Renamed `outputDirectory` property to `destinationDirectory` in `OciLayerTask`

### ✨ Improvements
- Improved repository proxies for OCI registries
  - Better component and layer file names and urls
  - Use Ivy instead of Maven repository as proxy
- Rename layer extension from `tar.gz` to `tgz`
- Improve camel and kebab casing of names


## 0.5.0

_2023-12-20_

### ✨ Improvements
- Improve repository proxies for OCI registries


## 0.4.0

_2023-12-18_

### 🌟 Features
- Added `OciRegistry.credentials()` that automatically uses the registry name as the credentials identity
- Allow mapping of `OciRegistry.url` by default
  - Via a Gradle property with the url as key
  - Example: `https\://registry-1.docker.io=<my-docker-hub-mirror>` in `~/.gradle.properties`
  - Added `OciRegistry.finalUrl` that exposes the mapped `url`
- Allow to specify digests as a version
  - Example: `add("library:eclipse-temurin:sha256!56be7e97bc4d2fffafdda7e8198741fd96513bc12f05d6da9f18c2577a1d5649")`
  - If the version is a digest, it will be automatically verified

### ✨ Improvements
- Removed usage of `afterEvaluate`
- Support `-` in digests (theoretically allowed to be used, although not currently)

### ℹ️ Miscellaneous
- Updated dependencies


## 0.3.0

_2023-12-14_

### ✨ Improvements
- Compatibility with Gradle 8.5
- Refactored `oci.imageDependencies`
  - Refactored image dependency tagging
    - Before vs now:
      `add("library:eclipse-temurin:20.0.1_9-jre-jammy", tag("library/eclipse-temurin:20"))`
      `add("library:eclipse-temurin:20.0.1_9-jre-jammy").tag("20")`
    - Before vs now:
      `add("library:eclipse-temurin:20.0.1_9-jre-jammy", tag("eclipse-temurin:20"))`
      `add("library:eclipse-temurin:20.0.1_9-jre-jammy").name("eclipse-temurin").tag("20")`
    - No internal API or additional tasks (`OciTagComponentTask`) required
  - Removed `OciImageDependenciesContainer`
    - Before vs now:
      `oci.imageDependencies.register("images") { default("library:eclipse-temurin:20.0.1_9-jre-jammy") }`
      `oci.imageDependencies.register("images") { add("library:eclipse-temurin:20.0.1_9-jre-jammy") }`
    - Before vs now:
      `oci.imageDependencies.register("images") { scope("v2")("library:eclipse-temurin:20.0.1_9-jre-jammy") }`
      `oci.imageDependencies.register("imagesV2") { add("library:eclipse-temurin:20.0.1_9-jre-jammy") }`
    - Before vs now:
      `oci.imageDependencies.forTest(tasks.test) { default("library:eclipse-temurin:20.0.1_9-jre-jammy") }`
      `oci.imageDependencies.forTest(tasks.test) { add("library:eclipse-temurin:20.0.1_9-jre-jammy") }`
    - Before vs now:
      `oci.imageDependencies.forTest(tasks.test) { scope("v2")("library:eclipse-temurin:20.0.1_9-jre-jammy") }`
      `oci.imageDependencies.forTest(tasks.test, "v2") { add("library:eclipse-temurin:20.0.1_9-jre-jammy") }`
- Added `OciPushTask.Registry`
  - Moved `OciPushTask.registryUrl` to `OciPushTask.registry.url`
  - Moved `OciPushTask.credentials` to `OciPushTask.registry.credentials`
  - Added `OciPushTask.registry { }`
  - Added `OciPushTask.registry.from(OciRegistry)`

### ℹ️ Miscellaneous
- Updated dependencies


## 0.2.0

_2023-11-12_

### ✨ Improvements
- Updated netty to incorporate the fix "Prevent classloader leak via JNI"
- Split `OciImageDefinition.imageReference` into `imageName` and `imageTag`
- Compatibility with Gradle 8.4 (adapt to change of `ProjectDependencyPublicationResolver.resolve` internal api)

### ℹ️ Miscellaneous
- Updated dependencies
- Rename build output directory `oci/registry` to `oci/registries`


## 0.1.0

_2023-09-11_
