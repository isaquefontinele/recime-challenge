package io.github.isaquefontinele.recipes.ui.recipelist

import androidx.annotation.StringRes
import io.github.isaquefontinele.recipes.R
import io.github.isaquefontinele.recipes.domain.model.ServingsRange

enum class ServingsOption(val range: IntRange?, @param:StringRes val label: Int) {
    ANY(range = null, label = R.string.filter_servings_any),
    ONE_TO_TWO(range = ServingsRange.SMALL, label = R.string.filter_servings_1_2),
    THREE_TO_FOUR(range = ServingsRange.MEDIUM, label = R.string.filter_servings_3_4),
    FIVE_OR_MORE(range = ServingsRange.LARGE, label = R.string.filter_servings_5_plus),
}
