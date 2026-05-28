/*
 * Copyright (C) 2015 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.android.setupdesign.items;

import android.content.Context;
import android.content.res.TypedArray;
import androidx.appcompat.widget.SwitchCompat;
import android.util.AttributeSet;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.CompoundButton;
import androidx.annotation.Nullable;
import com.google.android.setupcompat.partnerconfig.PartnerConfigHelper;
import com.google.android.setupdesign.R;

/**
 * An item that is displayed with a switch, with methods to manipulate and listen to the checked
 * state of the switch. Clicking the item will change the on-off state. The click behavior can be
 * intercepted by {@link OnItemClickInterceptor}.
 */
public class SwitchItem extends Item
    implements CompoundButton.OnCheckedChangeListener, OnClickListener {

  /** Listener for check state changes of this switch item. */
  public interface OnCheckedChangeListener {

    /**
     * Callback when checked state of a {@link SwitchItem} is changed.
     *
     * @see #setOnCheckedChangeListener(OnCheckedChangeListener)
     */
    void onCheckedChange(SwitchItem item, boolean isChecked);
  }

  /**
   * Interface definition for a callback to intercept item click events. Return true to consume the
   * click and prevent the default switch toggle.
   */
  public interface OnItemClickInterceptor {
    /**
     * Called when this switch item is clicked.
     *
     * @param item The switch item that was clicked.
     * @return True to consume the click event (skips default toggle behavior), false otherwise.
     */
    boolean onInterceptClick(SwitchItem item);
  }

  private boolean checked = false;
  private OnCheckedChangeListener listener;
  private OnItemClickInterceptor clickInterceptor;

  /** Creates a default switch item. */
  public SwitchItem() {
    super();
  }

  public SwitchItem(Context context) {
    super();
    if (PartnerConfigHelper.isGlifExpressiveEnabled(context)) {
      // TODO: b/506082733 - Update to use focus ring theme always.
      if (PartnerConfigHelper.isSuwUseFocusRingThemeEnabled(context)) {
        setLayoutResource(R.layout.sud_items_switch_expressive_focusrings);
      } else {
        setLayoutResource(R.layout.sud_items_switch_expressive);
      }
    }
  }

  /**
   * Creates a switch item. This constructor is used for inflation from XML.
   *
   * @param context The context which this item is inflated in.
   * @param attrs The XML attributes defined on the item.
   */
  public SwitchItem(Context context, AttributeSet attrs) {
    super(context, attrs);
    if (PartnerConfigHelper.isGlifExpressiveEnabled(context)) {
      // TODO: b/506082733 - Update to use focus ring theme always.
      if (PartnerConfigHelper.isSuwUseFocusRingThemeEnabled(context)) {
        setLayoutResource(R.layout.sud_items_switch_expressive_focusrings);
      } else {
        setLayoutResource(R.layout.sud_items_switch_expressive);
      }
    }
    final TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.SudSwitchItem);
    checked = a.getBoolean(R.styleable.SudSwitchItem_android_checked, false);
    a.recycle();
  }

  /** Sets whether this item should be checked. */
  public void setChecked(boolean checked) {
    if (this.checked != checked) {
      this.checked = checked;
      notifyItemChanged();
      if (listener != null) {
        listener.onCheckedChange(this, checked);
      }
    }
  }

  /** @return True if this switch item is currently checked. */
  public boolean isChecked() {
    return checked;
  }

  @Override
  protected int getDefaultLayoutResource() {
    return R.layout.sud_items_switch;
  }

  /**
   * Toggle the checked state of the switch, without invalidating the entire item.
   *
   * @param view The root view of this item, typically from the argument of onItemClick.
   */
  public void toggle(View view) {
    checked = !checked;
    final SwitchCompat switchView = (SwitchCompat) view.findViewById(R.id.sud_items_switch);
    switchView.setChecked(checked);
  }

  @Override
  public void onBindView(View view) {
    super.onBindView(view);
    view.setOnClickListener(this);

    final SwitchCompat switchView = (SwitchCompat) view.findViewById(R.id.sud_items_switch);
    switchView.setOnCheckedChangeListener(null);
    switchView.setChecked(checked);

    // The android:textOn and android:textOff properties can be null for certain Switch
    // configurations, which leads to a crash during binding.
    if (switchView.getTextOn() == null) {
      switchView.setTextOn("");
    }
    if (switchView.getTextOff() == null) {
      switchView.setTextOff("");
    }

    switchView.setOnCheckedChangeListener(this);
    switchView.setEnabled(isEnabled());
  }

  /**
   * Sets a listener to listen for changes in checked state. This listener is invoked in both user
   * toggling the switch and calls to {@link #setChecked(boolean)}.
   */
  public void setOnCheckedChangeListener(OnCheckedChangeListener listener) {
    this.listener = listener;
  }

  /**
   * Sets a listener to intercept click events on this item. If the listener returns true, the
   * default behavior (toggling the switch) is skipped.
   *
   * @param clickInterceptor The interceptor to handle clicks, or null to restore default behavior.
   */
  public void setOnItemClickInterceptor(@Nullable OnItemClickInterceptor clickInterceptor) {
    this.clickInterceptor = clickInterceptor;
  }

  /**
   * Returns the callback registered to intercept click events.
   *
   * @return The registered interceptor, or null if none is set.
   */
  @Nullable
  public OnItemClickInterceptor getOnItemClickInterceptor() {
    return clickInterceptor;
  }

  @Override
  public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
    checked = isChecked;
    if (listener != null) {
      listener.onCheckedChange(this, isChecked);
    }
  }

  @Override
  public void onClick(View v) {
    // If the interceptor is set and consumes the event (returns true),
    // skip the default toggle behavior.
    if (clickInterceptor != null && clickInterceptor.onInterceptClick(this)) {
      return;
    }
    toggle(v);
  }
}
