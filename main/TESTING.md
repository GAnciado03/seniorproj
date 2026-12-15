# Tests and performance checks

Run these commands from the repository root in Git Bash or PowerShell. Forward slashes work in both terminals.

## Run the full test suite

```bash
mvn -f main/pom.xml test
```

The regular suite runs the deterministic unit tests. The video performance benchmark is skipped unless a video path is supplied.

## Run one test class

Use the `-Dtest` option with any test class listed below. For example:

```bash
mvn -f main/pom.xml -Dtest=CsvOverlayLoaderTest test
```

| Test class | Functionality verified |
| --- | --- |
| [VideoSourceTest](src/test/java/videoapp/core/VideoSourceTest.java) | Seek frame mapping, target boundaries, and missing video metadata. |
| [OverlayPayloadBuilderTest](src/test/java/videoapp/ui/OverlayPayloadBuilderTest.java) | Construction of static and timed overlay payloads. |
| [OverlayRendererTest](src/test/java/videoapp/ui/OverlayRendererTest.java) | Fixation selection and rendering on a shared frame boundary. |
| [PlaybackSettingsTest](src/test/java/videoapp/ui/PlaybackSettingsTest.java) | Playback settings listener registration, notification, and removal. |
| [SettingsMenuTest](src/test/java/videoapp/ui/SettingsMenuTest.java) | Playback speed, resolution display, and dark-mode callbacks. |
| [CsvOverlayLoaderTest](src/test/java/videoapp/util/CsvOverlayLoaderTest.java) | Fixation and gaze CSV parsing, frame ranges, relative timestamps, offsets, and invalid coordinates. |
| [VideoPerformanceBenchmarkTest](src/test/java/videoapp/core/VideoPerformanceBenchmarkTest.java) | Optional seek latency and sequential video decode-throughput measurements. |

## Run the video benchmark

Provide a video path to run ten seek samples and decode up to 300 frames. For example:

```bash
mvn -f main/pom.xml "-Dvideoapp.benchmark.video=../jgs-testing-data/person 13/P13 world.mp4" -Dtest=VideoPerformanceBenchmarkTest test
```

