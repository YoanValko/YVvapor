package gg.vape.input;

import gg.vape.input.BindCaptureThread;
import gg.vape.unmap.Bendable;
import java.util.Collections;

public abstract class BindCaptureTask
implements Runnable {
    private static volatile BindCaptureTask activeTask;
    private BindCaptureThread captureThread;
    private Bendable bendable;

    @Override
    public void run() {
        if (this.captureThread == null) {
            activeTask = this;
            this.captureThread = new BindCaptureThread(this, null);
            this.captureThread.start();
        }
    }

    public BindCaptureTask(Bendable bendable) {
        this.bendable = bendable;
    }

    public void setBendable(Bendable bendable) {
        this.bendable = bendable;
    }

    public boolean isCapturing() {
        return this.captureThread != null;
    }

    public final void finishCapture() {
        this.captureThread = null;
        if (activeTask == this) {
            activeTask = null;
        }
        this.onCaptureComplete();
    }

    /** Receives a native key-down immediately, avoiding a missed quick tap in the polling thread. */
    public static void recordNativeKeyPress(int keyCode) {
        BindCaptureTask task = activeTask;
        if (task != null && keyCode > 0) {
            task.getBendable().setBoundInputs(Collections.singletonList(keyCode));
            task.finishCapture();
        }
    }

    Bendable getBendable() {
        return this.bendable;
    }

    public abstract void onCaptureComplete();
}
