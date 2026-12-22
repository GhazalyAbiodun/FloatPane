// IControlService.aidl
package io.github.ghazalyabiodun.floatpane;

// Declare any non-default types here with import statements
import io.github.ghazalyabiodun.floatpane.bean.MotionEventBean;
import io.github.ghazalyabiodun.floatpane.callback.IOnRotationChangedListener;
import io.github.ghazalyabiodun.floatpane.callback.IAppRunningListener;
import android.view.MotionEvent;

interface IControlService {
    boolean init();
    void pressBack(int displayId);
    void touch(in MotionEventBean motionEventBean);
    boolean moveStack(int displayId);
    boolean execShell(String command);
}