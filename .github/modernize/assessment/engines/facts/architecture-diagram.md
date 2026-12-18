# Architecture Diagram

This document maps the production Java application in `main/src/main/java/videoapp`. The complete UML class diagram includes one top-level type for each of the 39 Java source files; private nested implementation details are omitted.

## Application Architecture

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
~~~mermaid
flowchart TD
    subgraph UI["Presentation - Swing"]
        Frame["VideoPlayerFrame"]
        Panel["VideoPanelRenderer"]
    end
    subgraph Core["Playback Core"]
        Player["VideoPlayer"]
        Thread["PlaybackThread"]
        Source["VideoSource"]
    end
    subgraph Overlays["Overlay Processing"]
        Importer["CsvOverlayImporter"]
        CsvLoader["CsvOverlayLoader"]
        Payload["OverlayPayload"]
        Renderer["OverlayRenderer"]
        Heatmap["HeatmapOverlay"]
    end
    subgraph Utilities["Utilities"]
        Chooser["ChooserUtils"]
        Prefs["AppPrefs"]
    end
    subgraph Local["Local and Native Resources"]
        Files[("CSV and video files")]
        UserPrefs[("Java Preferences")]
        OpenCV["OpenCV native library"]
    end

    Frame -->|"controls"| Player
    Frame -->|"hosts"| Panel
    Frame -->|"coordinates CSV import"| Importer
    Frame -->|"opens files"| Chooser
    Player -->|"runs"| Thread
    Thread -->|"reads frames"| Source
    Thread -->|"renders frames"| Panel
    Source -->|"decodes video"| OpenCV
    Importer -->|"parses CSV"| CsvLoader
    Importer -->|"creates"| Payload
    CsvLoader -->|"reads"| Files
    Chooser -->|"selects"| Files
    Panel -->|"draws gaze points"| Renderer
    Panel -->|"draws heatmap"| Heatmap
    Prefs -->|"persists settings"| UserPrefs
~~~

### Technology Stack Summary

| Layer | Technology | Version | Purpose |
|---|---|---:|---|
| Language/runtime | Java | 25 | Desktop application runtime |
| User interface | Swing | JDK 25 | Video player window and controls |
| Video processing | OpenPnP OpenCV | 4.9.0-0 | Video capture and frame decoding |
| Windows file dialogs | JNA Platform | 5.12.0 | Native Windows file selection |
| Build | Maven | Project configuration | Compilation, dependencies, and test execution |
| Tests | JUnit Jupiter | 5.10.0 | Unit and component tests |

### Data Storage & External Services

The application uses local CSV and video files and does not declare a database, cache, or remote API. User preferences are stored through the JDK Preferences API. OpenCV provides native video processing, while JNA supports native Windows file dialogs.

### Key Architectural Decisions

- Playback is separated from Swing presentation through the `VideoRenderer` interface.
- CSV parsing and overlay construction are separated from rendering so static and time-based gaze points can share the player workflow.
- File selection, path discovery, frame conversion, and preference storage are grouped in utility classes.

## Component Relationships

<!-- mermaid-checked: no \n, no em-dash/en-dash, no {} in labels, subgraphs are id["label"], arrows are -->|"label"|, all subgraphs closed by end, ids unique -->
~~~mermaid
flowchart LR
    subgraph cPresentation["Presentation"]
        cFrame["VideoPlayerFrame"]
        cPanel["VideoPanelRenderer"]
        cProgress["ProgressBar"]
        cImporter["CsvOverlayImporter"]
    end
    subgraph cPlayback["Playback"]
        cPlayer["VideoPlayer"]
        cThread["PlaybackThread"]
        cSource["VideoSource"]
        cRenderer["VideoRenderer"]
    end
    subgraph cOverlay["Overlay Model"]
        cLoader["CsvOverlayLoader"]
        cPayload["OverlayPayload"]
        cPoints["OverlayPoint and TimedOverlayPoint"]
        cOverlayRenderer["OverlayRenderer"]
        cHeatmap["HeatmapOverlay"]
    end
    subgraph cSupport["Utilities and Settings"]
        cChooser["ChooserUtils and delegates"]
        cPrefs["AppPrefs and OverlayOffsetStore"]
        cTheme["ThemeController and ThemePalette"]
        cFullscreen["FullscreenManager"]
    end

    cFrame -->|"owns UI workflow"| cPanel
    cFrame -->|"connects controls"| cProgress
    cFrame -->|"coordinates import"| cImporter
    cFrame -->|"controls playback"| cPlayer
    cFrame -->|"applies theme and fullscreen"| cTheme
    cFrame -->|"uses"| cFullscreen
    cImporter -->|"loads"| cLoader
    cImporter -->|"builds"| cPayload
    cLoader -->|"creates"| cPoints
    cPayload -->|"contains"| cPoints
    cPanel -->|"implements"| cRenderer
    cPlayer -->|"runs"| cThread
    cThread -->|"reads"| cSource
    cThread -->|"renders through"| cRenderer
    cPanel -->|"draws"| cOverlayRenderer
    cPanel -->|"draws"| cHeatmap
    cChooser -->|"remembers folders"| cPrefs
~~~

### Complete UML Class Diagram

The PlantUML diagram below contains every top-level type in `src/main/java/videoapp`, with its source filename shown in the node. Solid arrows indicate inheritance or interface implementation; dashed arrows indicate a dependency or collaboration visible in the source.

```plantuml
@startuml
left to right direction
skinparam packageStyle rectangle
hide empty members

package "videoapp" {
  class "Driver\nDriver.java" as Driver
}

package "videoapp.core" {
  class "PlaybackConfig\nPlaybackConfig.java" as PlaybackConfig
  class "PlaybackThread\nPlaybackThread.java" as PlaybackThread
  interface "ProgressListener\nProgressListener.java" as ProgressListener
  class "VideoPlayer\nVideoPlayer.java" as VideoPlayer
  interface "VideoRenderer\nVideoRenderer.java" as VideoRenderer
  class "VideoSource\nVideoSource.java" as VideoSource
}

package "videoapp.ui" {
  interface "CsvChooserDelegate\nCsvChooserDelegate.java" as CsvChooserDelegate
  class "CsvOverlayImporter\nCsvOverlayImporter.java" as CsvOverlayImporter
  class "DefaultCsvChooserDelegate\nDefaultCsvChooserDelegate.java" as DefaultCsvChooserDelegate
  class "FlatButtonUI\nFlatButtonUI.java" as FlatButtonUI
  class "FullscreenIcon\nFullscreenIcon.java" as FullscreenIcon
  class "FullscreenManager\nFullscreenManager.java" as FullscreenManager
  class "GearIcon\nGearIcon.java" as GearIcon
  class "HeatmapOverlay\nHeatmapOverlay.java" as HeatmapOverlay
  class "LoadingOverlay\nLoadingOverlay.java" as LoadingOverlay
  class "OverlayPayload\nOverlayPayload.java" as OverlayPayload <<record>>
  class "OverlayPoint\nOverlayPoint.java" as OverlayPoint
  class "OverlayRenderer\nOverlayRenderer.java" as OverlayRenderer
  class "PlayPauseIcon\nPlayPauseIcon.java" as PlayPauseIcon
  class "PlaybackSettings\nPlaybackSettings.java" as PlaybackSettings
  class "ProgressBar\nProgressBar.java" as ProgressBar
  class "SettingsMenu\nSettingsMenu.java" as SettingsMenu
  class "SwingLabelRenderer\nSwingLabelRenderer.java" as SwingLabelRenderer
  class "ThemeController\nThemeController.java" as ThemeController
  enum "ThemePalette\nThemePalette.java" as ThemePalette
  class "TimedOverlayPoint\nTimedOverlayPoint.java" as TimedOverlayPoint
  class "VideoChooseHandler\nVideoChooseHandler.java" as VideoChooseHandler
  class "VideoDrawArea\nVideoDrawArea.java" as VideoDrawArea <<record>>
  class "VideoPanelRenderer\nVideoPanelRenderer.java" as VideoPanelRenderer
  class "VideoPlayerFrame\nVideoPlayerFrame.java" as VideoPlayerFrame
}

package "videoapp.util" {
  class "AppPrefs\nAppPrefs.java" as AppPrefs
  class "ChooserUtils\nChooserUtils.java" as ChooserUtils
  class "CsvOverlayLoader\nCsvOverlayLoader.java" as CsvOverlayLoader
  class "FrameConverter\nFrameConverter.java" as FrameConverter
  class "OpenCvHelpers\nOpenCvHelpers.java" as OpenCvHelpers
  class "OverlayOffsetStore\nOverlayOffsetStore.java" as OverlayOffsetStore
  class "ProjectPaths\nProjectPaths.java" as ProjectPaths
  class "WindowsFileDialog\nWindowsFileDialog.java" as WindowsFileDialog
}

Driver ..> VideoPlayerFrame : creates
Driver ..> VideoPanelRenderer : creates
Driver ..> VideoPlayer : creates
Driver ..> FullscreenManager : creates
Driver ..> CsvOverlayLoader : creates

VideoPlayerFrame --|> JFrame
VideoPlayerFrame ..> VideoPanelRenderer
VideoPlayerFrame ..> VideoPlayer
VideoPlayerFrame ..> FullscreenManager
VideoPlayerFrame ..> CsvOverlayImporter
VideoPlayerFrame ..> CsvOverlayLoader
VideoPlayerFrame ..> CsvChooserDelegate
VideoPlayerFrame ..> DefaultCsvChooserDelegate
VideoPlayerFrame ..> VideoChooseHandler
VideoPlayerFrame ..> ProgressBar
VideoPlayerFrame ..> SettingsMenu
VideoPlayerFrame ..> ThemeController
VideoPlayerFrame ..> FlatButtonUI
VideoPlayerFrame ..> OverlayOffsetStore

VideoPlayer ..> PlaybackThread
VideoPlayer ..> VideoSource
VideoPlayer ..> PlaybackConfig
VideoPlayer ..> VideoRenderer
VideoPlayer ..> ProgressListener
PlaybackThread --|> Thread
PlaybackThread ..> VideoSource
PlaybackThread ..> VideoRenderer
PlaybackThread ..> PlaybackConfig
PlaybackThread ..> ProgressListener
PlaybackThread ..> FrameConverter
VideoPanelRenderer --|> JPanel
VideoPanelRenderer ..|> VideoRenderer
SwingLabelRenderer ..|> VideoRenderer

CsvOverlayImporter ..> VideoPlayer
CsvOverlayImporter ..> VideoPanelRenderer
CsvOverlayImporter ..> CsvOverlayLoader
CsvOverlayImporter ..> CsvChooserDelegate
CsvOverlayImporter ..> OverlayPayload
CsvOverlayLoader ..> OverlayPoint
CsvOverlayLoader ..> TimedOverlayPoint
TimedOverlayPoint --|> OverlayPoint
OverlayPayload ..> OverlayPoint
OverlayPayload ..> TimedOverlayPoint
VideoPanelRenderer ..> OverlayRenderer
VideoPanelRenderer ..> HeatmapOverlay
VideoPanelRenderer ..> LoadingOverlay
VideoPanelRenderer ..> OverlayPayload
VideoPanelRenderer ..> VideoDrawArea
OverlayRenderer ..> OverlayPoint
OverlayRenderer ..> TimedOverlayPoint
OverlayRenderer ..> VideoDrawArea
HeatmapOverlay ..> OverlayPoint

DefaultCsvChooserDelegate ..|> CsvChooserDelegate
DefaultCsvChooserDelegate ..> ChooserUtils
VideoChooseHandler ..> VideoPlayer
VideoChooseHandler ..> ChooserUtils
ChooserUtils ..> AppPrefs
ChooserUtils ..> ProjectPaths
ChooserUtils ..> WindowsFileDialog
ThemeController ..> VideoPanelRenderer
ThemeController ..> ProgressBar
ThemeController ..> ThemePalette
ThemeController ..> AppPrefs
ThemeController ..> FlatButtonUI
ProgressBar --|> JPanel
ProgressBar ..> ThemePalette
ProgressBar ..> FlatButtonUI
ProgressBar ..> PlayPauseIcon
ProgressBar ..> FullscreenIcon
ProgressBar ..> GearIcon
SettingsMenu --|> JPopupMenu
@enduml
```

### Component Inventory

| Component | Layer | Type | Responsibility |
|---|---|---|---|
| `Driver.java` - `Driver` | Application | Class | Loads OpenCV and creates the player window and its main collaborators. |
| `core/PlaybackConfig.java` - `PlaybackConfig` | Core | Class | Holds playback and output configuration. |
| `core/PlaybackThread.java` - `PlaybackThread` | Core | Class | Reads, converts, and presents video frames on a worker thread. |
| `core/ProgressListener.java` - `ProgressListener` | Core | Interface | Receives playback progress updates. |
| `core/VideoPlayer.java` - `VideoPlayer` | Core | Class | Controls playback, seeking, pause state, and resolution. |
| `core/VideoRenderer.java` - `VideoRenderer` | Core | Interface | Defines the frame-rendering contract. |
| `core/VideoSource.java` - `VideoSource` | Core | Class | Opens and reads video frames through OpenCV. |
| `ui/CsvChooserDelegate.java` - `CsvChooserDelegate` | UI | Interface | Defines CSV selection and chooser configuration behavior. |
| `ui/CsvOverlayImporter.java` - `CsvOverlayImporter` | UI | Class | Loads CSV overlay data and applies the resulting payload to the player view. |
| `ui/DefaultCsvChooserDelegate.java` - `DefaultCsvChooserDelegate` | UI | Class | Implements the standard CSV file chooser workflow. |
| `ui/FlatButtonUI.java` - `FlatButtonUI` | UI | Class | Supplies the custom flat Swing button UI. |
| `ui/FullscreenIcon.java` - `FullscreenIcon` | UI | Class | Draws the enter and exit fullscreen icons. |
| `ui/FullscreenManager.java` - `FullscreenManager` | UI | Class | Enters and exits fullscreen while preserving window state. |
| `ui/GearIcon.java` - `GearIcon` | UI | Class | Draws the settings gear icon. |
| `ui/HeatmapOverlay.java` - `HeatmapOverlay` | UI | Class | Builds and paints the gaze-density heatmap. |
| `ui/LoadingOverlay.java` - `LoadingOverlay` | UI | Class | Paints the loading indicator over the video panel. |
| `ui/OverlayPayload.java` - `OverlayPayload` | UI | Record | Carries overlay points, heatmap data, source file, and status information. |
| `ui/OverlayPoint.java` - `OverlayPoint` | UI | Class | Represents a normalized gaze point. |
| `ui/OverlayRenderer.java` - `OverlayRenderer` | UI | Class | Draws static and time-based gaze points over video frames. |
| `ui/PlayPauseIcon.java` - `PlayPauseIcon` | UI | Class | Draws the play and pause icons. |
| `ui/PlaybackSettings.java` - `PlaybackSettings` | UI | Class | Stores playback speed and decoding settings and notifies listeners. |
| `ui/ProgressBar.java` - `ProgressBar` | UI | Class | Displays playback position and playback, seek, settings, and fullscreen controls. |
| `ui/SettingsMenu.java` - `SettingsMenu` | UI | Class | Builds the playback speed, resolution, and theme menu. |
| `ui/SwingLabelRenderer.java` - `SwingLabelRenderer` | UI | Class | Adapts the renderer contract to a Swing label. |
| `ui/ThemeController.java` - `ThemeController` | UI | Class | Applies and stores the selected interface theme. |
| `ui/ThemePalette.java` - `ThemePalette` | UI | Enum | Defines the light and dark color palettes. |
| `ui/TimedOverlayPoint.java` - `TimedOverlayPoint` | UI | Class | Adds timing and fixation metadata to an overlay point. |
| `ui/VideoChooseHandler.java` - `VideoChooseHandler` | UI | Class | Selects video files and starts playback. |
| `ui/VideoDrawArea.java` - `VideoDrawArea` | UI | Record | Describes the video image's drawing bounds. |
| `ui/VideoPanelRenderer.java` - `VideoPanelRenderer` | UI | Class | Renders video frames, gaze overlays, heatmaps, and loading state. |
| `ui/VideoPlayerFrame.java` - `VideoPlayerFrame` | UI | Class | Builds the main window and coordinates player controls and CSV import. |
| `util/AppPrefs.java` - `AppPrefs` | Utilities | Class | Stores application preferences and last-used folders. |
| `util/ChooserUtils.java` - `ChooserUtils` | Utilities | Class | Provides shared file chooser, filter, and initial-directory behavior. |
| `util/CsvOverlayLoader.java` - `CsvOverlayLoader` | Utilities | Class | Parses CSV rows into static or time-based overlay points. |
| `util/FrameConverter.java` - `FrameConverter` | Utilities | Class | Converts OpenCV matrices into images for rendering. |
| `util/OpenCvHelpers.java` - `OpenCvHelpers` | Utilities | Class | Provides OpenCV initialization helpers. |
| `util/OverlayOffsetStore.java` - `OverlayOffsetStore` | Utilities | Class | Persists overlay time-offset values. |
| `util/ProjectPaths.java` - `ProjectPaths` | Utilities | Class | Resolves project and test-data locations. |
| `util/WindowsFileDialog.java` - `WindowsFileDialog` | Utilities | Class | Wraps the native Windows file-open dialog. |
