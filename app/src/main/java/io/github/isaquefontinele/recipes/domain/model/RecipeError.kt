package io.github.isaquefontinele.recipes.domain.model

sealed class RecipeError(message: String, cause: Throwable? = null) : Exception(message, cause) {
    class NotFound(id: String) : RecipeError("Recipe $id not found")
    class Unavailable(cause: Throwable) : RecipeError("Recipes are unavailable", cause)
    class InvalidData(cause: Throwable) : RecipeError("Received malformed recipe data", cause)
    class Unknown(cause: Throwable) : RecipeError("Unexpected error", cause)
}
