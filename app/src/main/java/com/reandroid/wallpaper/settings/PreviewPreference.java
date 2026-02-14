package com.reandroid.wallpaper.settings;

import android.content.Context;
import android.util.AttributeSet;
import android.widget.FrameLayout;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESPreviewView;

/* loaded from: classes.dex */
public class PreviewPreference extends Preference {
    private GLESPreviewView.SceneFactory mSceneFactory;

    public PreviewPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayoutResource(R.layout.pref_live_preview);
        setSelectable(false);
    }

    public void setSceneFactory(GLESPreviewView.SceneFactory factory) {
        this.mSceneFactory = factory;
        notifyChanged();
    }

    @Override // androidx.preference.Preference
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        FrameLayout container = (FrameLayout) holder.findViewById(R.id.preview_container);
        if (container == null || this.mSceneFactory == null || container.getChildCount() > 0) {
            return;
        }
        GLESPreviewView previewView = new GLESPreviewView(getContext(), this.mSceneFactory);
        previewView.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        container.addView(previewView);
    }
}
