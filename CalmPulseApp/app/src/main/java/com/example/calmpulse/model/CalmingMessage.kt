package com.example.calmpulse.model

import androidx.annotation.StringRes
import com.example.calmpulse.R

/**
 * A short, calming text for the quiet mode screen: a title (large) and a gentle line under it ([subtitleRes]).
 * Both are string resources (`calm_title_N` / `calm_subtitle_N`), so they follow the system language.
 */
data class CalmingMessage(@StringRes val titleRes: Int, @StringRes val subtitleRes: Int)

/**
 * Messages shown on the quiet mode screen, one per visit (see `CalmPulseViewModel.nextCalmingMessage`).
 * Rules for new ones (in every language, see LocalizationTest): short, warm, no demands and no "should" (the user is already overloaded), no exclamation marks.
 * The first one is also the default, so keep it as it is.
 */
val calmingMessages: List<CalmingMessage> = listOf(
    CalmingMessage(R.string.calm_title_1, R.string.calm_subtitle_1),
    CalmingMessage(R.string.calm_title_2, R.string.calm_subtitle_2),
    CalmingMessage(R.string.calm_title_3, R.string.calm_subtitle_3),
    CalmingMessage(R.string.calm_title_4, R.string.calm_subtitle_4),
    CalmingMessage(R.string.calm_title_5, R.string.calm_subtitle_5),
    CalmingMessage(R.string.calm_title_6, R.string.calm_subtitle_6),
    CalmingMessage(R.string.calm_title_7, R.string.calm_subtitle_7),
    CalmingMessage(R.string.calm_title_8, R.string.calm_subtitle_8),
    CalmingMessage(R.string.calm_title_9, R.string.calm_subtitle_9),
    CalmingMessage(R.string.calm_title_10, R.string.calm_subtitle_10),
    CalmingMessage(R.string.calm_title_11, R.string.calm_subtitle_11),
    CalmingMessage(R.string.calm_title_12, R.string.calm_subtitle_12),
)
