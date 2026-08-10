/*
 * Copyright (C) 2024 The Android Open Source Project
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

package com.google.android.setupdesign.template;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Build.VERSION_CODES;
import android.os.PersistableBundle;
import android.util.AttributeSet;
import android.util.Log;
import android.view.InflateException;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.view.ViewStub;
import android.widget.Button;
import android.widget.FrameLayout;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;
import com.google.android.material.button.MaterialButton;
import com.google.android.setupcompat.internal.TemplateLayout;
import com.google.android.setupcompat.partnerconfig.PartnerConfig;
import com.google.android.setupcompat.partnerconfig.PartnerConfigHelper;
import com.google.android.setupcompat.template.Mixin;
import com.google.android.setupcompat.util.KeyboardHelper;
import com.google.android.setupdesign.R;
import com.google.android.setupdesign.util.HeaderAreaStyler;
import com.google.android.setupdesign.util.ItemStyler;
import com.google.android.setupdesign.util.PartnerStyleHelper;

/** A {@link Mixin} for controlling back button on the template layout. */
public class FloatingBackButtonMixin implements Mixin {

  private final TemplateLayout templateLayout;
  private static final String TAG = "FloatingBackButtonMixin";

  @VisibleForTesting static final String KEY_BACK_BUTTON_ON_CLICK_COUNT = "BackButton_onClickCount";

  @Nullable private OnClickListener listener;

  @VisibleForTesting boolean tryInflatingBackButton = false;

  private BackButtonListener backButtonListener;

  private int clickCount = 0;

  /** Whether the floating back button should be shown. Default is true. */
  private boolean showFloatingBackButton = true;

  /** Interface definition for a callback to be invoked. */
  public interface BackButtonListener {

    /** Called when the back button has been clicked. */
    void onBackPressed();
  }

  /**
   * A {@link Mixin} for setting and getting the back button.
   *
   * @param layout The template layout that this Mixin is a part of
   * @param attrs XML attributes given to the layout
   * @param defStyleAttr The default style attribute as given to the constructor of the layout
   */
  public FloatingBackButtonMixin(TemplateLayout layout, AttributeSet attrs, int defStyleAttr) {
    templateLayout = layout;

    TypedArray a =
        layout
            .getContext()
            .obtainStyledAttributes(
                attrs, R.styleable.SudFloatingBackButtonMixin, defStyleAttr, /* defStyleRes= */ 0);

    showFloatingBackButton =
        a.getBoolean(R.styleable.SudFloatingBackButtonMixin_sudShowFloatingBackButton, true);

    a.recycle();
  }

  /** Returns whether the floating back button should be shown. */
  public boolean isShowFloatingBackButton() {
    return showFloatingBackButton;
  }

  /**
   * Sets the visibility of the back button. gone map to 8 invisible map to 4 visible map to 0
   *
   * @param visibility Set it visible or not
   */
  public void setVisibility(int visibility) {
    final Button backbutton = getBackButton();
    if (backbutton != null) {
      backbutton.setVisibility(visibility);
      getContainerView().setVisibility(visibility);
    }
  }

  /** Sets the {@link OnClickListener} of the back button. */
  public void setOnClickListener(@Nullable OnClickListener listener) {
    final Button backbutton = getBackButton();
    if (backbutton != null) {
      this.listener = listener;
      backbutton.setOnClickListener(
          v -> {
            if (listener != null) {
              listener.onClick(v);
              clickCount++;
            }

            if (backButtonListener != null) {
              backButtonListener.onBackPressed();
            }
          });
    }
  }

  public void setOnBackPressedCallback(BackButtonListener buttonEventListener) {
    this.backButtonListener = buttonEventListener;
  }

  /** Tries to apply the partner customization to the back button. */
  public void tryApplyPartnerCustomizationStyle() {
    if (PartnerConfigHelper.isSuwUseDesktopLayoutEnabled(templateLayout.getContext())) {
      // Do not apply the partner customization to the back button in desktop mode.
      return;
    }
    if (!PartnerStyleHelper.shouldApplyPartnerResource(templateLayout)) {
      return;
    }

    if (getContainerView() != null) {
      HeaderAreaStyler.applyPartnerCustomizationBackButtonStyle(getContainerView());
    }

    Context context = templateLayout.getContext();
    PartnerConfigHelper partnerConfigHelper = PartnerConfigHelper.get(context);

    Button backButton = getBackButton();
    if (!(backButton instanceof MaterialButton materialButton)) {
      Log.w(TAG, "Back button is not a MaterialButton, skip applying partner customization.");
      return;
    }

    if (partnerConfigHelper.isPartnerConfigAvailable(PartnerConfig.CONFIG_BACK_BUTTON_ICON)) {
      Drawable icon =
          partnerConfigHelper.getDrawable(context, PartnerConfig.CONFIG_BACK_BUTTON_ICON);
      if (icon != null) {
        materialButton.setIcon(icon);
      }
    }

    if (partnerConfigHelper.isPartnerConfigAvailable(PartnerConfig.CONFIG_BACK_BUTTON_ICON_SIZE)) {
      int iconSize =
          (int)
              partnerConfigHelper.getDimension(context, PartnerConfig.CONFIG_BACK_BUTTON_ICON_SIZE);
      if (iconSize > 0) {
        int defaultIconSize =
            context
                .getResources()
                .getDimensionPixelSize(R.dimen.sud_glif_expressive_back_button_icon_size);
        materialButton.setIconSize(iconSize);
        int defaultMinSize =
            context
                .getResources()
                .getDimensionPixelSize(R.dimen.sud_glif_expressive_back_button_min_size);
        int paddingOverhead = defaultMinSize - defaultIconSize;
        int newButtonSize = iconSize + paddingOverhead;
        materialButton.setMinimumWidth(newButtonSize);
        materialButton.setMinimumHeight(newButtonSize);
        ViewGroup.LayoutParams layoutParams = materialButton.getLayoutParams();
        if (layoutParams != null) {
          layoutParams.width = newButtonSize;
          layoutParams.height = newButtonSize;
          materialButton.setLayoutParams(layoutParams);
        }
      }
    }

    boolean applyDynamicColor = PartnerStyleHelper.useDynamicColor(templateLayout);
    if (!applyDynamicColor
        && partnerConfigHelper.isPartnerConfigAvailable(
            PartnerConfig.CONFIG_BACK_BUTTON_BG_COLOR)) {
      int color = partnerConfigHelper.getColor(context, PartnerConfig.CONFIG_BACK_BUTTON_BG_COLOR);
      if (Color.alpha(color) != 0) {
        if (Color.alpha(color) != 255) {
          color = Color.rgb(Color.red(color), Color.green(color), Color.blue(color));
        }
        materialButton.setBackgroundTintList(ColorStateList.valueOf(color));
      }
    }
  }

  /**
   * Check the back button exist or not. If exists, return the button. Otherwise try to inflate it
   * and check again.
   */
  @Nullable
  @VisibleForTesting
  Button getBackButton() {
    final Button button = findBackButton();
    if (button != null) {
      return button;
    }

    // Try to inflate the back button if it's not inflated before.
    if (!tryInflatingBackButton) {
      tryInflatingBackButton = true;
      final ViewStub buttonViewStub =
          (ViewStub) templateLayout.findManagedViewById(R.id.sud_floating_back_button_stub);
      if (buttonViewStub != null) {
        try {
          inflateButton(buttonViewStub);
        } catch (InflateException e) {
          Log.w(TAG, "Incorrect theme:" + e.toString());
          return null;
        }
      }
    }
    return findBackButton();
  }

  private Button findBackButton() {
    Button backbutton = templateLayout.findManagedViewById(R.id.sud_floating_back_button);
    if (backbutton == null) {
      Log.w(TAG, "Can't find the back button.");
    }
    return backbutton;
  }

  @VisibleForTesting
  void inflateButton(ViewStub viewStub) {
    if (PartnerConfigHelper.isSuwUseDesktopLayoutEnabled(templateLayout.getContext())) {
      viewStub.setLayoutResource(R.layout.sud_back_button_desktop);
      ViewGroup.LayoutParams layoutParams = viewStub.getLayoutParams();
      if (layoutParams != null) {
        layoutParams.width = ViewGroup.LayoutParams.WRAP_CONTENT;
        layoutParams.height = ViewGroup.LayoutParams.WRAP_CONTENT;
        viewStub.setLayoutParams(layoutParams);
      }
    }
    LayoutInflater inflater = LayoutInflater.from(templateLayout.getContext());

    viewStub.setLayoutInflater(inflater);
    viewStub.inflate();

    Button backButton = templateLayout.findManagedViewById(R.id.sud_floating_back_button);
    View titleView = templateLayout.findManagedViewById(R.id.suc_layout_title);
    if (backButton != null) {
      ItemStyler.applyFocusRingDrawable(
          backButton.getContext(), backButton, ItemStyler.FocusIndicatorShape.CIRCLE, null);
      if (titleView != null
          && !PartnerConfigHelper.isSuwUseDesktopLayoutEnabled(templateLayout.getContext())) {
        backButton.setAccessibilityTraversalBefore(titleView.getId());
      }

      if (KeyboardHelper.isKeyboardFocusEnhancementEnabled(templateLayout.getContext())) {
        View a11yBtn = templateLayout.findManagedViewById(R.id.accessibility_button);
        if (a11yBtn != null
            && PartnerConfigHelper.isSuwUseA11yShortcutEnabled(templateLayout.getContext())
            && PartnerConfigHelper.shouldApplyModalDialog(templateLayout.getContext())) {
          a11yBtn.setAccessibilityTraversalBefore(backButton.getId());
          a11yBtn.setNextFocusForwardId(backButton.getId());
          backButton.setAccessibilityTraversalAfter(a11yBtn.getId());
        }
      }
    }
  }

  protected FrameLayout getContainerView() {
    return templateLayout.findManagedViewById(R.id.sud_layout_floating_back_button_container);
  }

  /** Returns the current visibility of the back button. */
  public int getVisibility() {
    final Button backbutton = getBackButton();
    return (backbutton != null) ? getBackButton().getVisibility() : View.GONE;
  }

  /** Gets the {@link OnClickListener} of the back button. */
  public OnClickListener getOnClickListener() {
    return this.listener;
  }

  public BackButtonListener getBackButtonListener() {
    return this.backButtonListener;
  }

  /**
   * Returns back button related metrics bundle for PartnerCustomizationLayout to log to
   * SetupWizard.
   */
  @TargetApi(VERSION_CODES.Q)
  public PersistableBundle getMetrics() {
    PersistableBundle bundle = new PersistableBundle();
    bundle.putInt(KEY_BACK_BUTTON_ON_CLICK_COUNT, clickCount);
    return bundle;
  }
}
