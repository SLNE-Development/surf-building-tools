package dev.slne.surf.buildsystem.gui.view

import com.github.shynixn.mccoroutine.folia.launch
import dev.slne.surf.api.core.util.random
import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.api.paper.inventory.framework.view.*
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIcon
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIconColor
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIconType
import dev.slne.surf.api.paper.inventory.framework.view.pagination.pagination
import dev.slne.surf.api.paper.inventory.framework.view.settings.PaginationViewRows
import dev.slne.surf.buildsystem.gui.GuiState
import dev.slne.surf.buildsystem.gui.dialog.searchWorldDialog
import dev.slne.surf.buildsystem.gui.guiState
import dev.slne.surf.buildsystem.gui.view.world.worldCreateView
import dev.slne.surf.buildsystem.gui.view.world.worldView
import dev.slne.surf.buildsystem.lobby.LobbyService
import dev.slne.surf.buildsystem.plugin
import dev.slne.surf.buildsystem.service.WorldManager
import dev.slne.surf.buildsystem.util.buildPrimary
import dev.slne.surf.buildsystem.util.canAccessBuildingWorld
import dev.slne.surf.buildsystem.world.BuildingWorld
import me.devnatan.inventoryframework.context.RenderContext
import me.devnatan.inventoryframework.context.SlotClickContext
import org.bukkit.Material
import org.bukkit.entity.Player

val centralMenu: AbstractSurfView = paginatedSurfView("Bau-Welten") {
    settings {
        paginationViewRows(PaginationViewRows.FIVE)
        navigateBackOnOutsideClick(false)
    }

    layoutTarget('I')

    pagination<BuildingWorld> {
        lazySource { context -> getBuildingWorlds(context.player, archived = false) }
        itemFactory { world ->
            withItem(createWorldItem(world, true)).onClick { context -> context.joinOrOpenWorld(world) }
        }
    }

    onFirstRender {
        sortAndSearchSlots(archived = false)

        slot(6, 9, createItem).onClick { context ->
            context.playGeneralClickSound()

            if (!context.player.canCreateBuildingWorld()) {
                context.playLockedSound()
                return@onClick
            }

            context.openForPlayer(
                worldCreateView::class.java,
                mapOf(
                    "name" to "bauwelt-${context.player.name}-${random.nextInt(0, 100000)}",
                    "type" to BuildingWorld.Type.VOID,
                    "displayItem" to Material.GRASS_BLOCK
                )
            )
        }
    }
}

val archiveMenu: AbstractSurfView = paginatedSurfView("Bau-Welten-Archiv") {
    settings {
        paginationViewRows(PaginationViewRows.FIVE)
        navigateBackOnOutsideClick(false)
    }

    layoutTarget('I')

    pagination<BuildingWorld> {
        lazySource { context -> getBuildingWorlds(context.player, archived = true) }
        itemFactory { world ->
            withItem(createWorldItem(world, true)).onClick { context -> context.joinOrOpenWorld(world) }
        }
    }

    onFirstRender {
        sortAndSearchSlots(archived = true)
    }
}

fun worldListMenu(archived: Boolean) = if (archived) archiveMenu else centralMenu

private fun SlotClickContext.joinOrOpenWorld(world: BuildingWorld) {
    playGeneralClickSound()

    if (player.canManageWarps(world) && isRightClick) {
        openForPlayer(worldView::class.java, mapOf("world" to world))
        return
    }

    val player = player
    closeForPlayer()
    plugin.launch {
        if (!WorldManager.joinAndOrLoadBuildingWorld(player, world.buildingWorldId)) {
            LobbyService.openMenuLater(player)
        }
    }
}

private fun RenderContext.sortAndSearchSlots(archived: Boolean) {
    slot(6, 1, sortItem(player)).onClick { context ->
        context.playGeneralClickSound()

        val current = context.player.guiState().currentSortOrDefault
        GuiState.setSort(
            context.player.uniqueId,
            if (context.isRightClick) current.previous() else current.next()
        )
        context.openForPlayer(worldListMenu(archived)::class.java)
    }

    slot(6, 2, searchItem(player)).onClick { context ->
        context.playGeneralClickSound()

        if (context.isShiftClick) {
            GuiState.setSearch(context.player.uniqueId, null)
            context.openForPlayer(worldListMenu(archived)::class.java)
            return@onClick
        }

        context.closeForPlayer()
        context.player.showDialog(
            searchWorldDialog(
                context.player.guiState().currentSearch ?: "",
                archived
            )
        )
    }
}

private fun getBuildingWorlds(player: Player, archived: Boolean): List<BuildingWorld> {
    val state = player.guiState()
    val sortType = state.currentSortOrDefault
    val search = state.currentSearch

    val base = WorldManager.findBuildingWorlds()
        .filter { (it.status == BuildingWorld.Status.ARCHIVED) == archived }
        .filter { player.canAccessBuildingWorld(it) }

    val filtered = if (search.isNullOrBlank()) {
        base
    } else {
        val terms = search
            .trim()
            .lowercase()
            .split(' ')
            .filter { it.isNotEmpty() }

        base.filter { world ->
            val authorName = world.authorName.lowercase()
            val worldName = world.buildingWorldName.lowercase()

            terms.all { term ->
                if (term.startsWith("@")) {
                    val authorSearch = term.removePrefix("@")
                    authorSearch.isEmpty() || authorName.contains(authorSearch)
                } else {
                    authorName.contains(term) || worldName.contains(term)
                }
            }
        }
    }

    return GuiState.Sorting.sort(filtered, sortType)
}

private val createItem
    get() = ViewIcon(ViewIconType.PLUS, ViewIconColor.GREEN).build {
        displayName {
            success("Bau-Welt erstellen")
        }

        buildLore {
            emptyLine()
            hint("Klicke, um eine neue Bau-Welt zu erstellen.")
        }
    }

private fun searchItem(player: Player) = ViewIcon(ViewIconType.SEARCH, ViewIconColor.YELLOW).build {
    displayName {
        buildPrimary("Suchen")
    }

    val search = player.guiState().currentSearch

    buildLore {
        if (search != null) {
            section("Suche")
            entry("Suchbegriff", search)
        }

        emptyLine()
        hint("Nutze @Name für die Ersteller-Suche.")
        action("Shift", "zum Zurücksetzen")
    }
}

private fun sortItem(player: Player) = ViewIcon(ViewIconType.COG, ViewIconColor.YELLOW).build {
    displayName {
        buildPrimary("Sortieren")
    }

    val sort = player.guiState().currentSortOrDefault

    buildLore {
        section("Sortierung")
        selection(GuiState.Sorting.entries.map { it.label }, sort.ordinal)

        emptyLine()
        action("Linksklick", "nächste Sortierung")
        action("Rechtsklick", "vorherige Sortierung")
    }
}
