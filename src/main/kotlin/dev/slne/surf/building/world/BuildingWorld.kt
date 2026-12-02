package dev.slne.surf.building.world

import dev.slne.surf.api.core.util.mutableObjectSetOf
import dev.slne.surf.building.plugin
import dev.slne.surf.building.util.translatePlain
import org.bukkit.Bukkit
import org.bukkit.Material
import org.spongepowered.configurate.objectmapping.ConfigSerializable
import java.time.OffsetDateTime
import java.util.*

data class BuildingWorld(
    val buildingWorldName: String,
    val buildingWorldId: String,
    val worldName: String,
    val worldUuid: UUID,
    val authorName: String,
    val authorUuid: UUID,
    val status: Status,
    val createdAt: OffsetDateTime,
    val type: Type = Type.FLAT,
    val displayItem: Material = Material.GRASS_BLOCK,
    val warps: List<Warp> = emptyList()
) {
    val members = mutableObjectSetOf<UUID>()
    val currentPlayers = mutableObjectSetOf<UUID>()
    val folder = plugin.server.worldContainer.resolve(worldName)
    val worldOrNull get() = Bukkit.getWorld(worldUuid)
    val world get() = worldOrNull ?: error("Die Welt mit der UUID $worldUuid existiert nicht.")

    @ConfigSerializable
    enum class Status(private val key: String, val material: Material, val allowBuild: Boolean) {
        UNKNOWN("building-tools.status.unknown", Material.LIGHT_GRAY_CANDLE, false),
        EDITING("building-tools.status.editing", Material.YELLOW_CANDLE, true),
        DONE("building-tools.status.done", Material.LIGHT_BLUE_CANDLE, false),
        PUBLISHED("building-tools.status.published", Material.LIME_CANDLE, false);

        fun displayName(language: String) = translatePlain(language, key)
    }

    enum class Type(private val key: String) {
        VOID("building-tools.type.void"), FLAT("building-tools.type.flat");

        fun displayName(language: String) = translatePlain(language, key)

        fun next() = entries[(ordinal + 1) % entries.size]
        fun previous() = entries[(ordinal - 1 + entries.size) % entries.size]
    }
}