package com.riceclient.borderless.util;

import java.awt.Toolkit;
import com.sun.jna.platform.win32.User32;
import com.sun.jna.platform.win32.WinDef.HWND;

public final class Util {
	
	public static void makeBorderless(HWND hWnd) throws Exception {
        int screenWidth = Toolkit.getDefaultToolkit().getScreenSize().width;
        int screenHeight = Toolkit.getDefaultToolkit().getScreenSize().height;

        // remove all decoration style
        int GWL_STYLE = -16;
        int style = User32.INSTANCE.GetWindowLong(hWnd, GWL_STYLE);
        int WS_CAPTION = 0x00C00000;
        int WS_THICKFRAME = 0x00040000;
        int WS_BORDER = 0x00800000;
        int WS_SYSMENU = 0x00080000;
        int WS_MINIMIZEBOX = 0x00020000;
        int WS_MAXIMIZEBOX = 0x00010000;
        int newStyle = style & ~(WS_CAPTION | WS_THICKFRAME | WS_BORDER | WS_SYSMENU | WS_MINIMIZEBOX | WS_MAXIMIZEBOX);
        User32.INSTANCE.SetWindowLong(hWnd, GWL_STYLE, newStyle);

        // force Windows update non-client area
        int SWP_NOMOVE = 0x0002;
        int SWP_NOSIZE = 0x0001;
        int SWP_NOZORDER = 0x0004;
        int SWP_FRAMECHANGED = 0x0020;

        User32.INSTANCE.SetWindowPos(hWnd, null,
                0, 0, screenWidth, screenHeight, 
                SWP_NOZORDER | SWP_FRAMECHANGED);
    }
}
