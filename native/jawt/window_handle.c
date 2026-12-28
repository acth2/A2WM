#include <jni.h>
#include <jawt.h>
#include <jawt_md.h>
#include <stdint.h>

JNIEXPORT jlong JNICALL
Java_fr_acth2_a2wm_x11_JAWTBridge_getWindowId(
    JNIEnv *env,
    jobject self,
    jobject component) {

    JAWT awt;
    awt.version = JAWT_VERSION_1_4;

    if (!JAWT_GetAWT(env, &awt)) {
        return 0;
    }

    JAWT_DrawingSurface *ds = awt.GetDrawingSurface(env, component);
    if (ds == NULL) {
        return 0;
    }

    jlong result = 0;
    jint lock = ds->Lock(ds);

    if (!(lock & JAWT_LOCK_ERROR)) {
        JAWT_DrawingSurfaceInfo *dsi = ds->GetDrawingSurfaceInfo(ds);
        if (dsi != NULL) {
            JAWT_X11DrawingSurfaceInfo *x11Info = (JAWT_X11DrawingSurfaceInfo *) dsi->platformInfo;
            if (x11Info != NULL) {
                result = (jlong) x11Info->drawable;
            }
            ds->FreeDrawingSurfaceInfo(dsi);
        }

        ds->Unlock(ds);
    }

    awt.FreeDrawingSurface(ds);
    return result;
}
