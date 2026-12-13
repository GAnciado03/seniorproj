package videoapp.util;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.WString;
import com.sun.jna.platform.win32.COM.Unknown;
import com.sun.jna.platform.win32.Guid.GUID;
import com.sun.jna.platform.win32.Ole32;
import com.sun.jna.platform.win32.WTypes;
import com.sun.jna.platform.win32.WinNT.HRESULT;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import com.sun.jna.win32.StdCallLibrary;

import java.awt.EventQueue;
import java.awt.SecondaryLoop;
import java.awt.Toolkit;
import java.awt.Window;
import java.io.File;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;

import static com.sun.jna.platform.win32.COM.COMUtils.checkRC;

/**
 * Opens the Windows Shell file picker.
 *
 * @version 1.0
 */
final class WindowsFileDialog {
    private static final GUID FILE_OPEN_DIALOG_CLASS = new GUID("DC1C5A9C-E88A-4DDE-A5A1-60F82A20AEF7");
    private static final GUID FILE_OPEN_DIALOG_INTERFACE = new GUID("D57C7288-D4AD-4768-BE02-9D969532D960");
    private static final GUID SHELL_ITEM_INTERFACE = new GUID("43826D1E-E718-42EE-BC55-A1E261C37BFE");

    // IFileOpenDialog inherits the IUnknown, IModalWindow and IFileDialog methods in this order.
    private static final int SHOW = 3;
    private static final int SET_FILE_TYPES = 4;
    private static final int SET_FILE_TYPE_INDEX = 5;
    private static final int SET_OPTIONS = 9;
    private static final int GET_OPTIONS = 10;
    private static final int SET_FOLDER = 12;
    private static final int SET_TITLE = 17;
    private static final int GET_RESULT = 20;
    private static final int SHELL_ITEM_GET_DISPLAY_NAME = 5;

    private static final int NO_CHANGE_DIRECTORY = 0x00000008;
    private static final int FORCE_FILE_SYSTEM = 0x00000040;
    private static final int FILE_SYSTEM_PATH = 0x80058000;
    private static final int CANCELLED = 0x800704C7;

    private WindowsFileDialog() {}

    static File choose(Window owner, String title, File directory, boolean csv) {
        Pointer ownerHandle = owner != null && owner.isDisplayable() ? Native.getWindowPointer(owner) : null;
        if (!EventQueue.isDispatchThread()) {
            return open(ownerHandle, title, directory, csv);
        }

        // Keep Swing dispatching events while the picker runs its own modal COM loop.
        SecondaryLoop loop = Toolkit.getDefaultToolkit().getSystemEventQueue().createSecondaryLoop();
        FutureTask<File> selection = new FutureTask<>(() -> open(ownerHandle, title, directory, csv)) {
            @Override
            protected void done() {
                EventQueue.invokeLater(loop::exit);
            }
        };
        Thread.ofPlatform().name("windows-file-dialog").daemon().start(selection);
        loop.enter();
        try {
            return selection.get();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while waiting for the Windows file dialog", e);
        } catch (ExecutionException e) {
            throw switch (e.getCause()) {
                case RuntimeException failure -> failure;
                case Error failure -> throw failure;
                default -> new IllegalStateException("Windows file dialog failed", e.getCause());
            };
        }
    }

    private static File open(Pointer owner, String title, File directory, boolean csv) {
        Ole32 ole32 = Ole32.INSTANCE;
        checkRC(ole32.CoInitializeEx(null, Ole32.COINIT_APARTMENTTHREADED | Ole32.COINIT_DISABLE_OLE1DDE));
        try (ComObject dialog = createDialog(ole32)) {
            configure(dialog, title, directory, csv);
            HRESULT result = dialog.call(SHOW, owner);
            if (result.intValue() == CANCELLED) {
                return null;
            }
            checkRC(result);
            PointerByReference selection = new PointerByReference();
            checkRC(dialog.call(GET_RESULT, selection));
            try (ComObject item = new ComObject(selection.getValue())) {
                return fileSystemPath(ole32, item);
            }
        } finally {
            ole32.CoUninitialize();
        }
    }

    private static ComObject createDialog(Ole32 ole32) {
        PointerByReference dialog = new PointerByReference();
        checkRC(ole32.CoCreateInstance(FILE_OPEN_DIALOG_CLASS, null, WTypes.CLSCTX_INPROC_SERVER,
                FILE_OPEN_DIALOG_INTERFACE, dialog));
        return new ComObject(dialog.getValue());
    }

    private static void configure(ComObject dialog, String title, File directory, boolean csv) {
        IntByReference options = new IntByReference();
        checkRC(dialog.call(GET_OPTIONS, options));
        checkRC(dialog.call(SET_OPTIONS, options.getValue() | NO_CHANGE_DIRECTORY | FORCE_FILE_SYSTEM));
        if (title != null) {
            checkRC(dialog.call(SET_TITLE, new WString(title)));
        }

        FilterSpec[] filters = (FilterSpec[]) new FilterSpec().toArray(csv ? 2 : 1);
        if (csv) {
            filters[0].set("CSV files (*.csv)", "*.csv");
        }
        filters[filters.length - 1].set("All files (*.*)", "*.*");
        checkRC(dialog.call(SET_FILE_TYPES, filters.length, filters));
        checkRC(dialog.call(SET_FILE_TYPE_INDEX, 1));

        if (directory != null && directory.isDirectory()) {
            PointerByReference folder = new PointerByReference();
            checkRC(ShellItems.INSTANCE.SHCreateItemFromParsingName(new WString(directory.getAbsolutePath()),
                    null, SHELL_ITEM_INTERFACE, folder));
            try (ComObject item = new ComObject(folder.getValue())) {
                checkRC(dialog.call(SET_FOLDER, item.getPointer()));
            }
        }
    }

    private static File fileSystemPath(Ole32 ole32, ComObject item) {
        PointerByReference path = new PointerByReference();
        checkRC(item.call(SHELL_ITEM_GET_DISPLAY_NAME, FILE_SYSTEM_PATH, path));
        Pointer text = path.getValue();
        try {
            return new File(text.getWideString(0));
        } finally {
            ole32.CoTaskMemFree(text);
        }
    }

    private interface ShellItems extends StdCallLibrary {
        ShellItems INSTANCE = Native.load("shell32", ShellItems.class);

        HRESULT SHCreateItemFromParsingName(WString path, Pointer bindContext, GUID interfaceId,
                                             PointerByReference item);
    }

    @Structure.FieldOrder({"name", "pattern"})
    public static class FilterSpec extends Structure {
        public WString name;
        public WString pattern;

        private void set(String name, String pattern) {
            this.name = new WString(name);
            this.pattern = new WString(pattern);
        }
    }

    private static final class ComObject extends Unknown implements AutoCloseable {
        private ComObject(Pointer pointer) {
            super(pointer);
        }

        private HRESULT call(int slot, Object... args) {
            Object[] parameters = new Object[args.length + 1];
            parameters[0] = getPointer();
            System.arraycopy(args, 0, parameters, 1, args.length);
            return new HRESULT(_invokeNativeInt(slot, parameters));
        }

        @Override
        public void close() {
            Release();
        }
    }
}
