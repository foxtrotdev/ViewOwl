package eu.mokrzycki.viewowl.service;

import android.view.View;

import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ViewModelStoreOwner;
import androidx.lifecycle.ViewTreeLifecycleOwner;
import androidx.lifecycle.ViewTreeViewModelStoreOwner;
import androidx.savedstate.SavedStateRegistryOwner;
import androidx.savedstate.ViewTreeSavedStateRegistryOwner;

/**
 * Java bridge for the Android-only ViewTree owners. Some Kotlin/AGP combinations
 * hide these Android KMP classes from the Kotlin compile classpath even though
 * they are present in the APK.
 */
public final class OverlayViewOwners {
    private OverlayViewOwners() {
    }

    public static void attach(View view, LifecycleOwner owner) {
        ViewTreeLifecycleOwner.set(view, owner);
        if (owner instanceof ViewModelStoreOwner) {
            ViewTreeViewModelStoreOwner.set(view, (ViewModelStoreOwner) owner);
        }
        if (owner instanceof SavedStateRegistryOwner) {
            ViewTreeSavedStateRegistryOwner.set(view, (SavedStateRegistryOwner) owner);
        }
    }
}
