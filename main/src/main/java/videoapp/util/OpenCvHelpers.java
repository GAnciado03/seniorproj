package videoapp.util;

import nu.pattern.OpenCV;
/**
 * Loads the OpenCV native library.
 *
 * @author Glenn Anciado
 * @version 1.0
 */

public class OpenCvHelpers {
    private OpenCvHelpers(){}

    public static void load() {
        OpenCV.loadLocally();
    }
}
