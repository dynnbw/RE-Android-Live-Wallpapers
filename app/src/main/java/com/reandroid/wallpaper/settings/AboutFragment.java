package com.reandroid.wallpaper.settings;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

import com.reandroid.wallpaper.BuildConfig;
import com.reandroid.wallpaper.R;

public class AboutFragment extends PreferenceFragmentCompat {
    @Override
    public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
        setPreferencesFromResource(R.xml.prefs_about, rootKey);

        // 版本号
        Preference versionPref = findPreference("about_version");
        if (versionPref != null) {
            versionPref.setSummary(BuildConfig.VERSION_NAME);
        }

        // 官网
        Preference website = findPreference("about_official_website");
        if (website != null) {
            website.setOnPreferenceClickListener(pref -> {
                openUrl(getString(R.string.about_official_website_url));
                return true;
            });
        }
        // 邮箱
        Preference email = findPreference("about_email");
        if (email != null) {
            email.setOnPreferenceClickListener(pref -> {
                sendEmail(getString(R.string.about_email_address));
                return true;
            });
        }
        // QQ
        Preference qq = findPreference("about_qq");
        if (qq != null) {
            qq.setOnPreferenceClickListener(pref -> {
                copyToClipboard(getString(R.string.about_qq_number));
                Toast.makeText(getContext(), R.string.copied_to_clipboard, Toast.LENGTH_SHORT).show();
                return true;
            });
        }
        // 微信
        Preference wechat = findPreference("about_wechat");
        if (wechat != null) {
            wechat.setOnPreferenceClickListener(pref -> {
                copyToClipboard(getString(R.string.about_wechat_group));
                Toast.makeText(getContext(), R.string.copied_to_clipboard, Toast.LENGTH_SHORT).show();
                return true;
            });
        }
        // 反馈
        Preference feedback = findPreference("about_feedback");
        if (feedback != null) {
            feedback.setOnPreferenceClickListener(pref -> {
                openUrl(getString(R.string.about_feedback_channel));
                return true;
            });
        }
        // 检查更新
        Preference update = findPreference("about_check_update");
        if (update != null) {
            update.setOnPreferenceClickListener(pref -> {
                openUrl(getString(R.string.about_check_update_url));
                return true;
            });
        }
    }

    private void openUrl(String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(getContext(), R.string.no_browser_found, Toast.LENGTH_SHORT).show();
        }
    }

    private void sendEmail(String email) {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:" + email));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(getContext(), R.string.no_email_found, Toast.LENGTH_SHORT).show();
        }
    }

    private void copyToClipboard(String text) {
        android.content.ClipboardManager clipboard = (android.content.ClipboardManager) requireContext().getSystemService(android.content.Context.CLIPBOARD_SERVICE);
        android.content.ClipData clip = android.content.ClipData.newPlainText("label", text);
        clipboard.setPrimaryClip(clip);
    }
}
