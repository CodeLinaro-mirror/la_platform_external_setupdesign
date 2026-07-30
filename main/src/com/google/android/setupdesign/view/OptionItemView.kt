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

package com.google.android.setupdesign.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.core.view.ViewCompat
import com.google.android.setupcompat.partnerconfig.PartnerConfig
import com.google.android.setupcompat.partnerconfig.PartnerConfigHelper
import com.google.android.setupdesign.R
import com.google.android.setupdesign.util.ItemStyler
import com.google.android.setupdesign.util.LayoutStyler
import com.google.android.setupdesign.util.ThemeHelper

/**
 * A standalone view element that mimics the visual appearance of an an item but does not require an
 * ItemHierarchy or RecyclerView/Adapter.
 */
open class OptionItemView
@JvmOverloads
constructor(
  context: Context,
  attrs: AttributeSet? = null,
  defStyleAttr: Int = R.attr.sudItemContainerStyle,
) : LinearLayout(context, attrs, defStyleAttr) {

  var icon: Drawable? = null
    set(value) {
      if (field == value) return
      field = value
      updateView()
    }

  var summary: CharSequence? = null
    set(value) {
      if (field == value) return
      field = value
      updateView()
    }

  var title: CharSequence? = null
    set(value) {
      if (field == value) return
      field = value
      updateView()
    }

  var itemStateDescription: CharSequence? = null
    set(value) {
      if (field == value) return
      field = value
      updateView()
    }

  var itemClickable: Boolean? = null
    set(value) {
      if (field == value) return
      field = value
      updateView()
    }

  @ColorInt
  var iconTint: Int = Color.TRANSPARENT
    set(value) {
      if (field == value) return
      field = value
      updateView()
    }

  var iconGravity: Int = Gravity.CENTER_VERTICAL
    set(value) {
      if (field == value) return
      field = value
      updateView()
    }

  var focusIndicatorShape: ItemStyler.FocusIndicatorShape = ItemStyler.FocusIndicatorShape.RECTANGLE
    set(value) {
      if (field == value) return
      field = value
      updateView()
    }

  var isTopRoundedCorner: Boolean = false
    set(value) {
      if (field == value) return
      field = value
      updateView()
    }

  var isBottomRoundedCorner: Boolean = false
    set(value) {
      if (field == value) return
      field = value
      updateView()
    }

  private val iconView: ImageView?
  private val chevronIconView: ImageView?
  private val titleView: TextView?
  private val summaryView: TextView?
  private val iconContainer: View?

  init {
    orientation = HORIZONTAL
    isBaselineAligned = false
    View.inflate(context, R.layout.sud_option_item, this)

    val clickAttrs = intArrayOf(android.R.attr.clickable, android.R.attr.focusable)
    val clickArray = context.obtainStyledAttributes(attrs, clickAttrs)
    val clickableAttr = clickArray.getBoolean(0, true)
    @SuppressLint("ResourceType") val focusableAttr = clickArray.getBoolean(1, clickableAttr)
    isClickable = clickableAttr
    isFocusable = focusableAttr
    clickArray.recycle()

    val a = context.obtainStyledAttributes(attrs, R.styleable.SudItem, defStyleAttr, 0)
    isEnabled = a.getBoolean(R.styleable.SudItem_android_enabled, true)
    icon = a.getDrawable(R.styleable.SudItem_android_icon)

    title = a.getText(R.styleable.SudItem_android_title)
    summary = a.getText(R.styleable.SudItem_android_summary)
    val contentDesc = a.getText(R.styleable.SudItem_android_contentDescription)
    if (contentDesc != null) {
      contentDescription = contentDesc
    }
    val isVisible = a.getBoolean(R.styleable.SudItem_android_visible, true)
    visibility = if (isVisible) View.VISIBLE else View.GONE
    iconTint = a.getColor(R.styleable.SudItem_sudIconTint, Color.TRANSPARENT)

    iconGravity = a.getInt(R.styleable.SudItem_sudIconGravity, Gravity.CENTER_VERTICAL)
    isTopRoundedCorner = a.getBoolean(R.styleable.SudItem_sudTopRoundedCorner, false)
    isBottomRoundedCorner = a.getBoolean(R.styleable.SudItem_sudBottomRoundedCorner, false)
    a.recycle()

    iconView = findViewById(R.id.sud_items_icon)
    iconContainer = findViewById(R.id.sud_items_icon_container)
    titleView = findViewById(R.id.sud_items_title)
    summaryView = findViewById(R.id.sud_items_summary)
    chevronIconView = findViewById(R.id.sud_items_chevron)

    updateView()
  }

  private fun getFirstBackground(context: Context): Drawable? {
    val a = context.theme.obtainStyledAttributes(intArrayOf(R.attr.sudItemBackgroundFirst))
    val firstBackground = a.getDrawable(0)
    a.recycle()
    return firstBackground
  }

  private fun getLastBackground(context: Context): Drawable? {
    val a = context.theme.obtainStyledAttributes(intArrayOf(R.attr.sudItemBackgroundLast))
    val lastBackground = a.getDrawable(0)
    a.recycle()
    return lastBackground
  }

  private fun getSingleBackground(context: Context): Drawable? {
    val a = context.theme.obtainStyledAttributes(intArrayOf(R.attr.sudItemBackgroundSingle))
    val singleBackground = a.getDrawable(0)
    a.recycle()
    return singleBackground
  }

  private fun hasSummary(summary: CharSequence?): Boolean {
    return !summary.isNullOrEmpty()
  }

  private fun updateView() {
    titleView?.text = title

    itemClickable?.let {
      isClickable = it
      isFocusable = it
    }

    if (summaryView != null) {
      val summaryText = summary
      if (hasSummary(summaryText)) {
        summaryView.text = summaryText
        summaryView.visibility = View.VISIBLE
      } else {
        summaryView.visibility = View.GONE
      }
    }

    ViewCompat.setStateDescription(this, itemStateDescription)

    if (iconContainer != null && iconView != null) {
      val currentIcon = icon
      if (currentIcon != null) {
        iconView.setImageDrawable(null)
        onMergeIconStateAndLevels(iconView, currentIcon)
        iconView.setImageDrawable(currentIcon)
        if (iconTint != Color.TRANSPARENT) {
          iconView.setColorFilter(iconTint)
        } else {
          iconView.clearColorFilter()
        }
        val layoutParams = iconContainer.layoutParams
        if (layoutParams is LayoutParams) {
          layoutParams.gravity = iconGravity
        }
        iconContainer.visibility = View.VISIBLE
      } else {
        iconContainer.visibility = View.GONE
      }
    }

    chevronIconView?.visibility = if (isClickable) View.VISIBLE else View.GONE

    if (!PartnerConfigHelper.isGlifExpressiveEnabled(context)) {
      LayoutStyler.applyPartnerCustomizationLayoutPaddingStyle(this)
    }

    ItemStyler.applyPartnerCustomizationItemStyle(this)
    ItemStyler.applyPartnerCustomizationItemViewBackgroundColor(this)
    ItemStyler.applyFocusRingDrawable(context, this, focusIndicatorShape, null)

    var backgroundDrawable = background
    var clickDrawable: Drawable? = null
    if (backgroundDrawable is LayerDrawable && backgroundDrawable.numberOfLayers >= 2) {
      clickDrawable = backgroundDrawable.getDrawable(1)
      backgroundDrawable = backgroundDrawable.getDrawable(0)
    }

    if (isTopRoundedCorner || isBottomRoundedCorner) {
      val cornerRadius = resources.getDimension(R.dimen.sud_glif_expressive_item_corner_radius)
      val groupCornerRadius =
        PartnerConfigHelper.get(context)
          .getDimension(context, PartnerConfig.CONFIG_ITEMS_GROUP_CORNER_RADIUS, cornerRadius)

      if (isTopRoundedCorner && isBottomRoundedCorner) {
        backgroundDrawable = getSingleBackground(context)
      } else if (isTopRoundedCorner) {
        backgroundDrawable = getFirstBackground(context)
      } else if (isBottomRoundedCorner) {
        backgroundDrawable = getLastBackground(context)
      }

      if (backgroundDrawable is GradientDrawable) {
        // Must mutate the drawable before modifying color or corner radii, otherwise it modifies
        // the shared ConstantState for all instances of this theme attribute in the app.
        backgroundDrawable = backgroundDrawable.mutate() as GradientDrawable

        var topCornerRadius = cornerRadius
        var bottomCornerRadius = cornerRadius
        if (isTopRoundedCorner) {
          topCornerRadius = groupCornerRadius
        }
        if (isBottomRoundedCorner) {
          bottomCornerRadius = groupCornerRadius
        }
        backgroundDrawable.cornerRadii =
          floatArrayOf(
            topCornerRadius,
            topCornerRadius,
            topCornerRadius,
            topCornerRadius,
            bottomCornerRadius,
            bottomCornerRadius,
            bottomCornerRadius,
            bottomCornerRadius,
          )

        // The item's background was replaced with a new GradientDrawable from the system theme
        // to support rounded corners. If dynamic color is disabled, we need to manually re-apply
        // the partner's custom background color, otherwise it will be overwritten.
        if (!ThemeHelper.shouldApplyDynamicColor(context)) {
          PartnerConfigHelper.get(context).run {
            if (isPartnerConfigAvailable(PartnerConfig.CONFIG_ITEMS_BACKGROUND_COLOR)) {
              backgroundDrawable.setColor(
                getColor(context, PartnerConfig.CONFIG_ITEMS_BACKGROUND_COLOR)
              )
            }
          }
        }
      }
    }

    if (isClickable) {
      if (clickDrawable == null) {
        val a =
          context.theme.obtainStyledAttributes(intArrayOf(android.R.attr.selectableItemBackground))
        clickDrawable = a.getDrawable(0)
        a.recycle()
      }

      if (backgroundDrawable != null && clickDrawable != null) {
        val layers = arrayOf(backgroundDrawable, clickDrawable)
        background = LayerDrawable(layers)
      } else if (clickDrawable != null) {
        background = clickDrawable
      }
    } else {
      if (backgroundDrawable != null) {
        background = backgroundDrawable
      }
    }
  }

  protected open fun onMergeIconStateAndLevels(iconView: ImageView, icon: Drawable) {
    iconView.setImageState(icon.state, false /* merge */)
    iconView.setImageLevel(icon.level)
  }
}
