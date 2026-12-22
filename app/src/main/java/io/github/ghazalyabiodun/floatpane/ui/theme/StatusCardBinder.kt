package io.github.ghazalyabiodun.floatpane.ui.theme

import android.content.res.ColorStateList
import android.widget.ImageView
import android.widget.TextView
import com.google.android.material.R as MaterialR
import com.google.android.material.card.MaterialCardView
import io.github.ghazalyabiodun.floatpane.R

object StatusCardBinder {
    fun bind(
        card: MaterialCardView,
        badge: ImageView,
        title: TextView,
        summary: TextView,
        chevron: ImageView?,
        ready: Boolean,
        iconRes: Int,
        titleText: CharSequence,
        summaryText: CharSequence
    ) {
        val context = card.context
        val container = ThemeColors.color(
            context,
            if (ready) MaterialR.attr.colorPrimaryContainer else MaterialR.attr.colorTertiaryContainer
        )
        val onContainer = ThemeColors.color(
            context,
            if (ready) MaterialR.attr.colorOnPrimaryContainer else MaterialR.attr.colorOnTertiaryContainer
        )
        val badgeColor = ThemeColors.color(
            context,
            if (ready) MaterialR.attr.colorPrimary else MaterialR.attr.colorTertiary
        )
        val onBadge = ThemeColors.color(
            context,
            if (ready) MaterialR.attr.colorOnPrimary else MaterialR.attr.colorOnTertiary
        )

        card.setCardBackgroundColor(container)
        badge.backgroundTintList = ColorStateList.valueOf(badgeColor)
        badge.imageTintList = ColorStateList.valueOf(onBadge)
        badge.setImageResource(iconRes)
        title.setTextColor(onContainer)
        summary.setTextColor(onContainer)
        chevron?.imageTintList = ColorStateList.valueOf(onContainer)
        title.text = titleText
        summary.text = summaryText
        card.contentDescription = context.getString(R.string.status_card_description, titleText, summaryText)
    }
}
