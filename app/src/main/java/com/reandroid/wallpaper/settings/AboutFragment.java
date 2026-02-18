package com.reandroid.wallpaper.settings;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.core.net.MailTo;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import com.reandroid.wallpaper.BuildConfig;
import com.reandroid.wallpaper.R;

/* loaded from: classes.dex */
public class AboutFragment extends PreferenceFragmentCompat {
    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle bundle, String str) {
        setPreferencesFromResource(R.xml.prefs_about, str);
        Preference findPreference = findPreference("about_version");
        if (findPreference != null) {
            findPreference.setSummary(BuildConfig.VERSION_NAME);
        }
        Preference findPreference2 = findPreference("about_official_website");
        if (findPreference2 != null) {
            findPreference2.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.AboutFragment$$ExternalSyntheticLambda0
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return AboutFragment.this.m256x35ad32b3(preference);
                }
            });
        }
        Preference findPreference3 = findPreference("about_email");
        if (findPreference3 != null) {
            findPreference3.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.AboutFragment$$ExternalSyntheticLambda1
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return AboutFragment.this.m257x6f77d492(preference);
                }
            });
        }
        Preference findPreference4 = findPreference("about_bilibili");
        if (findPreference4 != null) {
            findPreference4.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.AboutFragment$$ExternalSyntheticLambda2
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return AboutFragment.this.m258xa9427671(preference);
                }
            });
        }
        Preference findPreference5 = findPreference("about_qq");
        if (findPreference5 != null) {
            findPreference5.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.AboutFragment$$ExternalSyntheticLambda3
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return AboutFragment.this.m259xe30d1850(preference);
                }
            });
        }
        Preference findPreference6 = findPreference("about_feedback");
        if (findPreference6 != null) {
            findPreference6.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.AboutFragment$$ExternalSyntheticLambda4
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return AboutFragment.this.m260x1cd7ba2f(preference);
                }
            });
        }
    }

    /* renamed from: lambda$onCreatePreferences$0$com-reandroid-wallpaper-settings-AboutFragment, reason: not valid java name */
    /* synthetic */ boolean m256x35ad32b3(Preference preference) {
        openUrl(getString(R.string.about_official_website_url));
        return true;
    }

    /* renamed from: lambda$onCreatePreferences$1$com-reandroid-wallpaper-settings-AboutFragment, reason: not valid java name */
    /* synthetic */ boolean m257x6f77d492(Preference preference) {
        sendEmail(getString(R.string.about_email_address));
        return true;
    }

    /* renamed from: lambda$onCreatePreferences$2$com-reandroid-wallpaper-settings-AboutFragment, reason: not valid java name */
    /* synthetic */ boolean m258xa9427671(Preference preference) {
        openUrl("https://space.bilibili.com/470023065");
        return true;
    }

    /* renamed from: lambda$onCreatePreferences$3$com-reandroid-wallpaper-settings-AboutFragment, reason: not valid java name */
    /* synthetic */ boolean m259xe30d1850(Preference preference) {
        copyToClipboard(getString(R.string.about_qq_number));
        Toast.makeText(getContext(), R.string.copied_to_clipboard, 0).show();
        return true;
    }

    /* renamed from: lambda$onCreatePreferences$4$com-reandroid-wallpaper-settings-AboutFragment, reason: not valid java name */
    /* synthetic */ boolean m260x1cd7ba2f(Preference preference) {
        Toast.makeText(getContext(), R.string.about_feedback_contact, 0).show();
        return true;
    }

    private void openUrl(String str) {
        try {
            startActivity(new Intent("android.intent.action.VIEW", Uri.parse(str)));
        } catch (ActivityNotFoundException unused) {
            Toast.makeText(getContext(), R.string.no_browser_found, 0).show();
        }
    }

    private void sendEmail(String str) {
        Intent intent = new Intent("android.intent.action.SENDTO");
        intent.setData(Uri.parse(MailTo.MAILTO_SCHEME + str));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException unused) {
            Toast.makeText(getContext(), R.string.no_email_found, 0).show();
        }
    }

    private void copyToClipboard(String str) {
        ((ClipboardManager) requireContext().getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText("label", str));
    }
}
