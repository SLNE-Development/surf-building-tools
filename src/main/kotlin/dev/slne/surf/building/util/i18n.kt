package dev.slne.surf.building.util

import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import net.kyori.adventure.audience.Audience
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer

/** The namespace of this plugin's texts (`src/main/resources/i18n/building-tools`). */
const val TRANSLATION_NAMESPACE = "building-tools"

/** The language of [audience] (`de` / `en`). */
fun languageOf(audience: Audience): String = SurfTranslationsApi.language(audience)

/** The text [key] in [language]. */
fun translate(language: String, key: String, vararg placeholders: Pair<String, Any?>): Component =
    SurfTranslationsApi.translate(language, key, *placeholders)

/** Sends the text [key] to this audience in its language. */
fun Audience.sendTranslated(key: String, vararg placeholders: Pair<String, Any?>) =
    SurfTranslationsApi.sendTranslated(this, key, *placeholders)

/**
 * The text [key] in [language] as plain string, for texts that are coloured in code (custom
 * colours, small caps or builder calls that take a string).
 */
fun translatePlain(language: String, key: String, vararg placeholders: Pair<String, Any?>): String =
    PlainTextComponentSerializer.plainText().serialize(translate(language, key, *placeholders))
