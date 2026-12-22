package io.github.isaquefontinele.recipes.domain.search

import io.github.isaquefontinele.recipes.domain.model.DietaryAttribute
import io.github.isaquefontinele.recipes.domain.model.RecipeQuery
import io.github.isaquefontinele.recipes.domain.model.ServingsRange
import javax.inject.Inject

class RuleBasedQueryInterpreter @Inject constructor() : QueryInterpreter {

    override suspend fun interpret(sentence: String): RecipeQuery {
        var rest = sentence.lowercase().replace('’', '\'')
            .replace(cookingTimePattern, " ")
            .replace(negatedWordPattern, " ")
        val diets = mutableSetOf<DietaryAttribute>()

        dietPatterns.forEach { (attribute, pattern) ->
            if (pattern in rest) {
                diets += attribute
                rest = rest.replace(pattern, " ")
            }
        }

        val included = mutableListOf<String>()
        val excluded = freeFromPattern.findAll(rest).map { it.groupValues[1] }.toMutableList()
        rest = rest.replace(freeFromPattern, " ")

        val servings = servingsPattern.find(rest)?.let { match ->
            rest = rest.removeRange(match.range)
            match.toServings()
        }

        val tool = toolPattern.find(rest)?.let { match ->
            rest = rest.removeRange(match.range)
            match.groupValues.drop(1).first { it.isNotEmpty() }
        }

        val markers = markerPattern.findAll(rest).toList()
        markers.forEachIndexed { index, marker ->
            val end = markers.getOrNull(index + 1)?.range?.first ?: rest.length
            val names = rest.substring(marker.range.last + 1, end).split(separatorPattern).map { it.withoutFiller() }
            if (marker.value in includeMarkers) included += names else excluded += names
        }
        excluded.removeAll { name -> dietByExcludedFood[name]?.let(diets::add) != null }

        return RecipeQuery(
            text = rest.substring(0, markers.firstOrNull()?.range?.first ?: rest.length).withoutFiller(),
            dietaryAttributes = diets,
            servings = servings,
            instructionsText = tool.orEmpty(),
        ).including(included).excluding(excluded)
    }

    private fun MatchResult.toServings(): IntRange? {
        val (first, last) = groupValues.drop(1).filter { it.isNotEmpty() }.map { it.toNumber() }
            .let { it.firstOrNull() to it.getOrNull(1) }
        return when {
            first == null || first < 1 -> null
            last == null || last <= first -> ServingsRange.containing(first)
            else -> first..last
        }
    }

    private fun String.toNumber(): Int? = toIntOrNull() ?: numberWords.indexOf(this).takeIf { it > 0 }

    private fun String.withoutFiller(): String =
        split(nonWordPattern).filter { it.isNotEmpty() && it !in fillerWords }.joinToString(" ")

    private companion object {
        val dietPatterns = listOf(
            DietaryAttribute.VEGAN to Regex("\\b(vegan|plant[ -]based)\\b"),
            DietaryAttribute.VEGETARIAN to Regex("\\b(vegetarian|veggie|meatless)\\b"),
        )

        // RecipeQuery has no filter for time or for words like "not spicy", so they are dropped.
        val cookingTimePattern = Regex(
            "(?:\\b(?:that|which|takes?|ready|in|under|within|for|less than|no more than|up to)\\s+)*" +
                "\\b\\d+\\s*-?\\s*(?:min|hour|hr)\\w*",
        )
        val negatedWordPattern = Regex("\\b(?:not|non)[ -](?:too |very |so )?\\p{L}+")
        val freeFromPattern = Regex("\\b(\\p{L}+)[ -]free\\b")

        val dietByExcludedFood = mapOf(
            "meat" to DietaryAttribute.VEGETARIAN,
            "animal products" to DietaryAttribute.VEGAN,
            "gluten" to DietaryAttribute.GLUTEN_FREE,
            "dairy" to DietaryAttribute.DAIRY_FREE,
            "lactose" to DietaryAttribute.DAIRY_FREE,
        )

        val numberWords =
            listOf("zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine", "ten")

        val number = "(\\d{1,2}|${numberWords.joinToString("|")})\\b"
        const val PEOPLE = "(?:people|persons?|servings?|portions?|adults|friends|guests)\\b"
        val servingsPattern = Regex(
            "\\b(?:for|serves|serving|feeds|(?:family|group|party) of)\\s+$number(?:\\s*(?:-|–|to|or)\\s*$number)?" +
                "(?:\\s+(?:of us|$PEOPLE))?" +
                "|\\b(?:(?:no more than|up to)\\s+)?$number\\s+$PEOPLE",
        )

        const val TOOL = "oven|pan|skillet|blender|grill|wok|pot"
        val toolPattern =
            Regex("\\b(?:in|on|using|with)\\s+(?:the|an?|my)\\s+($TOOL)\\b|\\b($TOOL)[ -](?:baked|roasted|fried)\\b")

        val includeMarkers = setOf("with", "including", "include", "containing", "using", "i have", "i've got")
        val excludeMarkers = setOf(
            "without", "no", "nothing with", "except", "excluding", "exclude", "avoid", "minus", "leave out",
            "allergic to", "hate", "don't like", "don't want", "don't have", "don't eat",
        )
        val markerPattern = Regex("\\b(${(includeMarkers + excludeMarkers).joinToString("|")})\\b")
        val separatorPattern = Regex("[,;.&]|\\b(?:and|or|plus|but|nor)\\b")
        val nonWordPattern = Regex("[^\\p{L}\\p{N}'-]+")

        val fillerWords = (
            "a an the some any something anything i i'd i'm we us me my you please want would like need give show " +
                "find looking get cook make made eat have can could that which is are it in on of to for at and or but " +
                "not too very really quick easy simple healthy good nice tasty delicious lots recipe recipes dish " +
                "dishes meal meals food idea ideas breakfast dinner lunch tonight today night family what cozy light"
            ).split(" ").toSet()
    }
}
