package com.samsung.android.livewallpaper.luminousdots.classes;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.preference.ListPreference;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Iterator;

public class ShapeListPreference extends ListPreference {
    private CustomListPreferenceAdapter customListPreferenceAdapter;
    private SharedPreferences.Editor editor;
    private CharSequence[] entries;
    private final int[] entryImgId;
    private CharSequence[] entryValues;
    private int focusedindex;
    private Context mContext;
    private LayoutInflater mInflater;
    private SharedPreferences prefs;
    private ArrayList<RadioButton> rButtonList;

    static /* synthetic */ int access$008(ShapeListPreference shapeListPreference) {
        int i = shapeListPreference.focusedindex;
        shapeListPreference.focusedindex = i + 1;
        return i;
    }

    static /* synthetic */ int access$010(ShapeListPreference shapeListPreference) {
        int i = shapeListPreference.focusedindex;
        shapeListPreference.focusedindex = i - 1;
        return i;
    }

    public ShapeListPreference(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.customListPreferenceAdapter = null;
        this.entryImgId = new int[]{2131034120, 2131034121, 2131034122};
        this.mContext = context;
        this.mInflater = LayoutInflater.from(context);
        this.rButtonList = new ArrayList<>();
        this.prefs = this.mContext.getSharedPreferences("luminousdots", 0);
        this.editor = this.prefs.edit();
    }

    @Override // android.preference.ListPreference, android.preference.DialogPreference
    protected void onPrepareDialogBuilder(AlertDialog.Builder builder) {
        this.focusedindex = 0;
        this.entries = getEntries();
        this.entryValues = getEntryValues();
        if (this.entries == null || this.entryValues == null || this.entries.length != this.entryValues.length) {
            throw new IllegalStateException("ListPreference requires an entries array and an entryValues array which are both the same length");
        }
        this.customListPreferenceAdapter = new CustomListPreferenceAdapter(this, this.mContext);
        builder.setAdapter(this.customListPreferenceAdapter, new DialogInterface.OnClickListener(this) { // from class: com.samsung.android.livewallpaper.luminousdots.classes.ShapeListPreference.1
            final ShapeListPreference this$0;

            {
                this.this$0 = this;
            }

            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
            }
        });
        builder.setOnKeyListener(new DialogInterface.OnKeyListener(this) { // from class: com.samsung.android.livewallpaper.luminousdots.classes.ShapeListPreference.2
            final ShapeListPreference this$0;

            {
                this.this$0 = this;
            }

            @Override // android.content.DialogInterface.OnKeyListener
            public boolean onKey(DialogInterface dialogInterface, int i, KeyEvent keyEvent) {
                if (keyEvent.getAction() == 0) {
                    switch (i) {
                        case 19:
                            if (this.this$0.focusedindex > 0) {
                                ShapeListPreference.access$010(this.this$0);
                                return false;
                            }
                            return false;
                        case 20:
                            if (this.this$0.focusedindex > 2 || this.this$0.focusedindex < 0) {
                                return false;
                            }
                            ShapeListPreference.access$008(this.this$0);
                            return false;
                        case 23:
                        case 66:
                            if (this.this$0.focusedindex <= 2 && this.this$0.focusedindex >= 0) {
                                this.this$0.setValueIndex(this.this$0.focusedindex);
                            }
                            dialogInterface.dismiss();
                            return true;
                        default:
                            return false;
                    }
                }
                return false;
            }
        });
        builder.setPositiveButton((CharSequence) null, (DialogInterface.OnClickListener) null);
    }

    /* loaded from: /data/np/file-convert/20260215125905749e21e6-93a0-4c72-b3bd-0bac4c11621c/20260215125905749e21e6-93a0-4c72-b3bd-0bac4c11621c.dex */
    private class CustomListPreferenceAdapter extends BaseAdapter {
        final ShapeListPreference this$0;

        public CustomListPreferenceAdapter(ShapeListPreference shapeListPreference, Context context) {
            this.this$0 = shapeListPreference;
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return this.this$0.entries.length;
        }

        @Override // android.widget.Adapter
        public Object getItem(int i) {
            return null;
        }

        @Override // android.widget.Adapter
        public long getItemId(int i) {
            return i;
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            if (view == null) {
                View inflate = this.this$0.mInflater.inflate(2130903040, viewGroup, false);
                inflate.setTag(new CustomHolder(this, inflate, i));
                inflate.setClickable(true);
                inflate.setOnClickListener(new View.OnClickListener(this, i) { // from class: com.samsung.android.livewallpaper.luminousdots.classes.ShapeListPreference.CustomListPreferenceAdapter.1
                    final CustomListPreferenceAdapter this$1;
                    final int val$position;

                    {
                        this.this$1 = this;
                        this.val$position = i;
                    }

                    @Override // android.view.View.OnClickListener
                    public void onClick(View view2) {
                        Iterator it = this.this$1.this$0.rButtonList.iterator();
                        while (it.hasNext()) {
                            RadioButton radioButton = (RadioButton) it.next();
                            if (radioButton.getId() != this.val$position) {
                                radioButton.setChecked(false);
                            } else {
                                radioButton.setChecked(true);
                            }
                        }
                        this.this$1.this$0.editor.putString("shapeRate", Integer.valueOf((String) this.this$1.this$0.entryValues[this.val$position]).intValue() + "");
                        this.this$1.this$0.editor.commit();
                        this.this$1.this$0.getDialog().dismiss();
                    }
                });
                return inflate;
            }
            return view;
        }

        /* loaded from: /data/np/file-convert/20260215125905749e21e6-93a0-4c72-b3bd-0bac4c11621c/20260215125905749e21e6-93a0-4c72-b3bd-0bac4c11621c.dex */
        class CustomHolder {
            private ImageView img;
            private RadioButton rButton;
            private TextView text;
            final CustomListPreferenceAdapter this$1;

            CustomHolder(CustomListPreferenceAdapter customListPreferenceAdapter, View view, int i) {
                this.this$1 = customListPreferenceAdapter;
                this.img = null;
                this.text = null;
                this.rButton = null;
                this.img = (ImageView) view.findViewById(2131296258);
                this.img.setImageResource(customListPreferenceAdapter.this$0.entryImgId[i]);
                this.text = (TextView) view.findViewById(2131296259);
                this.text.setText(customListPreferenceAdapter.this$0.entries[i]);
                this.rButton = (RadioButton) view.findViewById(2131296260);
                this.rButton.setId(i);
                if (i == Integer.parseInt(customListPreferenceAdapter.this$0.prefs.getString("shapeRate", "0"))) {
                    this.rButton.setChecked(true);
                }
                customListPreferenceAdapter.this$0.rButtonList.add(this.rButton);
                this.rButton.setOnClickListener(new View.OnClickListener(this, customListPreferenceAdapter, i) { // from class: com.samsung.android.livewallpaper.luminousdots.classes.ShapeListPreference.CustomListPreferenceAdapter.CustomHolder.1
                    final CustomHolder this$2;
                    final int val$position;
                    final CustomListPreferenceAdapter val$this$1;

                    {
                        this.this$2 = this;
                        this.val$this$1 = customListPreferenceAdapter;
                        this.val$position = i;
                    }

                    @Override // android.view.View.OnClickListener
                    public void onClick(View view2) {
                        Iterator it = this.this$2.this$1.this$0.rButtonList.iterator();
                        while (it.hasNext()) {
                            RadioButton radioButton = (RadioButton) it.next();
                            if (radioButton.getId() != this.val$position) {
                                radioButton.setChecked(false);
                            } else {
                                radioButton.setChecked(true);
                            }
                        }
                        this.this$2.this$1.this$0.editor.putString("shapeRate", Integer.valueOf((String) this.this$2.this$1.this$0.entryValues[this.val$position]).intValue() + "");
                        this.this$2.this$1.this$0.editor.commit();
                        this.this$2.this$1.this$0.getDialog().dismiss();
                    }
                });
            }
        }
    }
}