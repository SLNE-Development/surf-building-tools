package dev.slne.surf.building.gui

import dev.slne.surf.api.core.messages.adventure.buildText
import dev.slne.surf.api.core.util.mutableObject2ObjectMapOf
import dev.slne.surf.building.util.translatePlain
import dev.slne.surf.building.world.BuildingWorld
import org.bukkit.entity.Player
import java.util.*

data class GuiState(
    val currentSort: Sorting?,
    val currentSearch: String?
) {
    val currentSortOrDefault get() = currentSort ?: Sorting.CREATED_AT_DESC

    companion object {
        val sortingMap = mutableObject2ObjectMapOf<UUID, Sorting>()
        val searchMap = mutableObject2ObjectMapOf<UUID, String>()

        fun setSort(playerId: UUID, sort: Sorting) {
            sortingMap[playerId] = sort
        }

        fun setSearch(playerId: UUID, search: String?) {
            searchMap[playerId] = search
        }
    }

    enum class Sorting(private val key: String, val sortList: List<BuildingWorld>.() -> List<BuildingWorld>) {
        CREATOR("building-tools.sorting.creator", { sortedBy { it.authorName } }),
        MEMBER_COUNT("building-tools.sorting.member-count", { sortedByDescending { it.members.size } }),
        CREATED_AT_DESC("building-tools.sorting.created-at-desc", { sortedByDescending { it.createdAt } }),
        CREATED_AT_ASC("building-tools.sorting.created-at-asc", { sortedBy { it.createdAt } }),
        NAME("building-tools.sorting.name", { sortedBy { it.buildingWorldName } });

        fun displayName(language: String) = buildText {
            variableValue(translatePlain(language, key))
        }

        fun previous(): Sorting = entries[(ordinal - 1 + entries.size) % entries.size]
        fun next(): Sorting = entries[(ordinal + 1) % entries.size]

        fun sort(worlds: List<BuildingWorld>): List<BuildingWorld> = sortList(worlds)

        companion object {
            fun sort(list: Collection<BuildingWorld>, sort: Sorting) = sort.sort(list.toList())
        }
    }
}

fun Player.guiState() = GuiState(
    currentSort = GuiState.sortingMap[this.uniqueId],
    currentSearch = GuiState.searchMap[this.uniqueId]
)