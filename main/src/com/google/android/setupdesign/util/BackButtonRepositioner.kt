/*
 * Copyright (C) 2026 The Android Open Source Project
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

package com.google.android.setupdesign.util

import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.setupcompat.PartnerCustomizationLayout
import com.google.android.setupcompat.internal.TemplateLayout
import com.google.android.setupcompat.partnerconfig.PartnerConfig
import com.google.android.setupcompat.partnerconfig.PartnerConfigHelper
import com.google.android.setupcompat.template.FooterBarMixin
import com.google.android.setupdesign.R
import com.google.android.setupdesign.template.FloatingBackButtonMixin

/**
 * A utility object to reposition the floating back button to the desired position. Used for the new
 * Desktop layout.
 */
object BackButtonRepositioner {

  @JvmStatic
  fun repositionFloatingBackButton(templateLayout: TemplateLayout?) {
    if (templateLayout == null) {
      return
    }

    val mixin = templateLayout.getMixin(FloatingBackButtonMixin::class.java)
    if (mixin == null || mixin.visibility != View.VISIBLE) {
      return
    }

    val context: Context = templateLayout.context
    val buttonContainer: View? =
      templateLayout.findManagedViewById(R.id.sud_layout_floating_back_button_container)
    var targetParent: FrameLayout? =
      templateLayout.findManagedViewById(R.id.suc_intrinsic_size_layout)

    if (buttonContainer == null) {
      return
    }

    // If the target parent is not found, use the status layout as the default parent.
    // because as desktop support freeform window, the screen size maybe small and the
    // suc_intrinsic_size_layout may not exist and we use the compact layout instead.
    if (targetParent == null) {
      targetParent = templateLayout.findManagedViewById(R.id.suc_layout_status)
    }

    if (targetParent == null) {
      return
    }
    if (buttonContainer.parent != targetParent) {
      (buttonContainer.parent as? ViewGroup)?.removeView(buttonContainer)
      targetParent.addView(buttonContainer)
    }

    val partnerConfigHelper = PartnerConfigHelper.get(context)
    var paddingBottom =
      partnerConfigHelper
        .getDimension(context, PartnerConfig.CONFIG_FOOTER_BUTTON_PADDING_BOTTOM)
        .toInt()
    val paddingStart =
      partnerConfigHelper.getDimension(context, PartnerConfig.CONFIG_LAYOUT_MARGIN_START).toInt()

    if (!PartnerConfigHelper.isSuwUseModalDialogEnabled(context)) {
      val footerBarMixin = templateLayout.getMixin(FooterBarMixin::class.java)

      // If the back button is visible on a desktop layout, force the footer bar to be
      // inflated and visible to prevent the scrollable content from overlapping the button.
      if (PartnerConfigHelper.isSuwUseDesktopLayoutEnabled(context)) {
        footerBarMixin?.forceFooterBarVisible()
      }

      paddingBottom =
        if (footerBarMixin != null && footerBarMixin.visibility != View.GONE) {
          paddingBottom + getWindowInsetsBottom(templateLayout)
        } else if (getWindowInsetsBottom(templateLayout) > 0) {
          0
        } else {
          paddingBottom
        }
    }

    val lp = buttonContainer.layoutParams as FrameLayout.LayoutParams
    val targetGravity = Gravity.START or Gravity.BOTTOM
    if (
      lp.gravity != targetGravity ||
        lp.leftMargin != paddingStart ||
        lp.bottomMargin != paddingBottom
    ) {
      lp.gravity = targetGravity
      lp.setMargins(paddingStart, 0, 0, paddingBottom)
      buttonContainer.layoutParams = lp
    }

    val footerBarMixin = templateLayout.getMixin(FooterBarMixin::class.java)
    val footerBar = footerBarMixin?.getButtonContainer()
    if (footerBar != null) {
      FooterBarMixin.elevateBackButton(buttonContainer, footerBar)
      // Pull the back button into the footer focus flow for screen readers (e.g. TalkBack)
      buttonContainer.accessibilityTraversalBefore = footerBar.id
    }
  }

  private fun getWindowInsetsBottom(templateLayout: TemplateLayout): Int {
    val activity = PartnerCustomizationLayout.lookupActivityFromContext(templateLayout.context)
    var shouldAdjustForIme = true
    activity?.window?.attributes?.softInputMode?.let { mode ->
      val adjustFlags = mode and WindowManager.LayoutParams.SOFT_INPUT_MASK_ADJUST
      if (adjustFlags == WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING) {
        shouldAdjustForIme = false
      }
    }
    val insets = ViewCompat.getRootWindowInsets(templateLayout)
    val types =
      if (shouldAdjustForIme) {
        WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
      } else {
        WindowInsetsCompat.Type.systemBars()
      }

    return insets?.getInsets(types)?.bottom ?: 0
  }
}
