package com.reandroid.wallpaper.settings;

import android.content.Context;
import android.util.AttributeSet;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.preference.Preference;
import androidx.preference.PreferenceManager;
import androidx.preference.PreferenceViewHolder;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESPreviewView;
import com.reandroid.wallpaper.gles.GLESScene;

/* loaded from: classes.dex */
public class PreviewPreference extends Preference {
    private static final String DEFAULT_PREVIEW_RATIO = "9:16";
    private static final String PREF_PREVIEW_RATIO = "pref_preview_ratio";
    private GLESPreviewView mPreviewView;
    private GLESPreviewView.SceneFactory mSceneFactory;

    public PreviewPreference(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        setLayoutResource(R.layout.pref_live_preview);
        setSelectable(true);
    }

    public void setSceneFactory(GLESPreviewView.SceneFactory sceneFactory) {
        this.mSceneFactory = sceneFactory;
        notifyChanged();
    }

    public GLESScene getScene() {
        GLESPreviewView gLESPreviewView = this.mPreviewView;
        if (gLESPreviewView != null) {
            return gLESPreviewView.getScene();
        }
        return null;
    }

    @Override // androidx.preference.Preference
    public void onBindViewHolder(PreferenceViewHolder preferenceViewHolder) {
        super.onBindViewHolder(preferenceViewHolder);
        FrameLayout frameLayout = (FrameLayout) preferenceViewHolder.findViewById(R.id.preview_container);
        if (frameLayout == null || this.mSceneFactory == null) {
            return;
        }
        frameLayout.removeAllViews();
        applyPreviewRatio(frameLayout);
        GLESPreviewView gLESPreviewView = new GLESPreviewView(getContext(), this.mSceneFactory);
        this.mPreviewView = gLESPreviewView;
        gLESPreviewView.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        frameLayout.addView(this.mPreviewView);
    }

    private void applyPreviewRatio(FrameLayout frameLayout) {
        Context context = getContext();
        String str = DEFAULT_PREVIEW_RATIO;
        String string = context != null ? PreferenceManager.getDefaultSharedPreferences(context).getString(PREF_PREVIEW_RATIO, DEFAULT_PREVIEW_RATIO) : DEFAULT_PREVIEW_RATIO;
        if (isValidRatio(string)) {
            str = string;
        }
        ViewGroup.LayoutParams layoutParams = frameLayout.getLayoutParams();
        if (layoutParams instanceof ConstraintLayout.LayoutParams) {
            ConstraintLayout.LayoutParams layoutParams2 = (ConstraintLayout.LayoutParams) layoutParams;
            layoutParams2.dimensionRatio = str;
            frameLayout.setLayoutParams(layoutParams2);
        }
    }

    private boolean isValidRatio(String str) {
        if (str == null) {
            return false;
        }
        String trim = str.trim();
        if (trim.isEmpty()) {
            return false;
        }
        String[] split = trim.split(":");
        if (split.length != 2) {
            return false;
        }
        try {
            return Integer.parseInt(split[0].trim()) > 0 && Integer.parseInt(split[1].trim()) > 0;
        } catch (NumberFormatException unused) {
            return false;
        }
    }
}
