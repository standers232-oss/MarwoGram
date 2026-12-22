package com.radolyn.ayugram.sync;

public class AyuSyncController extends AyuSyncControllerEmpty {
    private static volatile AyuSyncController instance;

    public static AyuSyncController getInstance() {
        if (instance == null) {
            synchronized (AyuSyncController.class) {
                if (instance == null) {
                    instance = new AyuSyncController();
                }
            }
        }
        return instance;
    }
}
