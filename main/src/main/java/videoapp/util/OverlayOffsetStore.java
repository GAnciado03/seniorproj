package videoapp.util;

import java.io.File;
import java.util.prefs.Preferences;

/**
 * Stores per-CSV overlay time offsets.
 *
 * @author Glenn Anciado
 * @version 1.0
 */

public final class OverlayOffsetStore {
    private static final Preferences PREFS = Preferences.userNodeForPackage(OverlayOffsetStore.class);
    private OverlayOffsetStore() {}

    private static String keyFor(File csv) {
        if (csv == null) return null;
        String path = csv.getAbsolutePath();
        int h = path.hashCode();
        return "offset." + Integer.toHexString(h);
    }

    public static Long get(File csv) {
        try {
            String key = keyFor(csv);
            if (key == null) return null;
            String v = PREFS.get(key, null);
            return v != null ? Long.parseLong(v) : null;
        } catch (SecurityException | IllegalArgumentException ignore) {
            return null;
        }
    }

    public static void put(File csv, long offsetMs) {
        try {
            String key = keyFor(csv);
            if (key == null) return;
            PREFS.put(key, Long.toString(offsetMs));
        } catch (SecurityException | IllegalArgumentException ignore) {}
    }
}

