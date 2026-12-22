package io.github.isaquefontinele.recipes.ui.recipelist

import androidx.annotation.StringRes
import io.github.isaquefontinele.recipes.R

enum class ServingsOption(val range: IntRange?, @param:StringRes val label: Int) {
    ANY(range = null, label = R.string.filter_servings_any),
    ONE_TO_TWO(range = 1..2, label = R.string.filter_servings_1_2),
    THREE_TO_FOUR(range = 3..4, label = R.string.filter_servings_3_4),
    FIVE_OR_MORE(range = 5..Int.MAX_VALUE, label = R.string.filter_servings_5_plus),
}
