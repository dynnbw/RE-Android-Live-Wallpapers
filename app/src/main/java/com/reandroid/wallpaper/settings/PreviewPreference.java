package com.reandroid.wallpaper.settings;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESPreviewView;
import com.reandroid.wallpaper.gles.GLESScene;

public class PreviewPreference extends Preference {
    private GLESPreviewView.SceneFactory mSceneFactory;
    private GLESPreviewView mPreviewView;

    public PreviewPreference(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        setLayoutResource(R.layout.pref_live_preview);
        setSelectable(true);
    }

    public void setSceneFactory(GLESPreviewView.SceneFactory factory) {
        mSceneFactory = factory;
        notifyChanged();
    }

    /**
     * 获取当前的Scene对象（用于实时更新）
     */
    public GLESScene getScene() {
        return mPreviewView != null ? mPreviewView.getScene() : null;
    }

    @Override
    public void onBindViewHolder(PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        FrameLayout container = (FrameLayout) holder.findViewById(R.id.preview_container);
        if (container == null || mSceneFactory == null) return;
        if (container.getChildCount() > 0) return;

        mPreviewView = new GLESPreviewView(getContext(), mSceneFactory);
        mPreviewView.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        container.addView(mPreviewView);
    }
}
