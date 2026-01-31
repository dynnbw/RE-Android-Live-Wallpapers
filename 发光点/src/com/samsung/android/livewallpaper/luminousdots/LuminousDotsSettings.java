package com.samsung.android.livewallpaper.luminousdots;

import android.app.ActionBar;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.view.KeyEvent;
import android.view.MenuItem;
import com.samsung.android.livewallpaper.luminousdots.classes.SeekBarPreference;

public class LuminousDotsSettings extends PreferenceActivity implements SharedPreferences.OnSharedPreferenceChangeListener {
    @Override // android.preference.PreferenceActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        getPreferenceManager().setSharedPreferencesName("luminousdots");
        addPreferencesFromResource(2130968576);
        ActionBar actionBar = getActionBar();
        if (actionBar != null) {
            actionBar.setDisplayOptions(4, 4);
        }
    }

    @Override // android.preference.PreferenceActivity, android.app.Activity
    public boolean onOptionsItemSelected(MenuItem menuItem) {
        switch (menuItem.getItemId()) {
            case 16908332:
                setResult(-1, new Intent());
                finish();
                return true;
            default:
                return super.onOptionsItemSelected(menuItem);
        }
    }

    @Override // android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int i, KeyEvent keyEvent) {
        int selectedItemPosition = getSelectedItemPosition();
        int preferenceCount = getPreferenceScreen().getPreferenceCount();
        if (selectedItemPosition >= 0 && selectedItemPosition < preferenceCount) {
            Preference preference = getPreferenceScreen().getPreference(selectedItemPosition);
            if (!(preference instanceof SeekBarPreference)) {
                return super.onKeyDown(i, keyEvent);
            }
            switch (i) {
                case 21:
                case 22:
                    ((SeekBarPreference) preference).onKeyDown(i, keyEvent);
                    break;
            }
        }
        return super.onKeyDown(i, keyEvent);
    }

    @Override // android.app.Activity
    protected void onResume() {
        getPreferenceScreen().getSharedPreferences().registerOnSharedPreferenceChangeListener(this);
        super.onResume();
    }

    @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String str) {
        SharedPreferences.Editor edit = sharedPreferences.edit();
        if (str.equals("scaleRate")) {
            edit.putInt("scaleRate", sharedPreferences.getInt(str, 16));
        } else if (str.equals("selectColor")) {
            edit.putString("selectColor", sharedPreferences.getString(str, "0"));
        } else if (str.equals("speedRate")) {
            edit.putInt("speedRate", sharedPreferences.getInt(str, 0));
        } else if (str.equals("unitCnt")) {
            edit.putInt("unitCnt", sharedPreferences.getInt(str, 0));
        } else if (str.equals("unitPattern")) {
            edit.putString("unitPattern", sharedPreferences.getString(str, "0"));
        }
        edit.commit();
    }

    @Override // android.preference.PreferenceActivity, android.app.ListActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        getPreferenceScreen().getSharedPreferences().unregisterOnSharedPreferenceChangeListener(this);
    }
}