package dev.slne.surf.building.gui.view

import com.github.shynixn.mccoroutine.folia.launch
import dev.slne.surf.api.core.font.toSmallCaps
import dev.slne.surf.api.core.messages.adventure.buildText
import dev.slne.surf.api.paper.builder.buildItem
import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.api.paper.inventory.framework.outlineItem
import dev.slne.surf.building.gui.GuiState
import dev.slne.surf.building.gui.dialog.searchWorldDialog
import dev.slne.surf.building.gui.guiState
import dev.slne.surf.building.gui.view.world.WorldView
import dev.slne.surf.building.plugin
import dev.slne.surf.building.service.WorldManager
import dev.slne.surf.building.util.languageOf
import dev.slne.surf.building.util.translate
import dev.slne.surf.building.world.BuildingWorld
import me.devnatan.inventoryframework.View
import me.devnatan.inventoryframework.ViewConfigBuilder
import me.devnatan.inventoryframework.context.OpenContext
import me.devnatan.inventoryframework.context.RenderContext
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Material
import org.bukkit.entity.Player

object CentralMenu : View() {
    private val selectedSort = mutableState(GuiState.Sorting.CREATED_AT_DESC)

    override fun onInit(config: ViewConfigBuilder) {
        config.size(6).layout(
            "OOOOOOOOO",
            "ORRRRRRRO",
            "ORRRRRRRO",
            "ORRRRRRRO",
            "ORRRRRRRO",
            "SFOPCNOOO"
        ).cancelInteractions()
    }

    override fun onOpen(open: OpenContext) {
        open.modifyConfig().title(translate(languageOf(open.player), "building-tools.menu.central.title"))
    }

    private val paginationState = buildLazyPaginationState { context ->
        getBuildingWorlds(
            context.player.guiState().currentSortOrDefault,
            context.player.guiState().currentSearch
        ).toMutableList()
    }.elementFactory { context, builder, _, world ->
        builder.withItem(createWorldItem(languageOf(context.player), world)).onClick { context ->
            context.playGeneralClickSound()

            if (context.player.canModifyBuildingWorld()) {
                if (context.isRightClick) {
                    context.openForPlayer(WorldView::class.java, mutableMapOf("world" to world))
                } else {
                    plugin.launch {
                        WorldManager.joinAndOrLoadBuildingWorld(
                            context.player,
                            world.buildingWorldId
                        )
                    }

                }
                return@onClick
            }

            plugin.launch {
                WorldManager.joinAndOrLoadBuildingWorld(
                    context.player,
                    world.buildingWorldId
                )
            }
        }
    }.layoutTarget('R').build()

    override fun onFirstRender(render: RenderContext) {
        val player = render.player
        val language = languageOf(player)
        val pagination = paginationState.get(render)

        selectedSort.set(player.guiState().currentSortOrDefault, render)

        render.layoutSlot('O', outlineItem)
        render.layoutSlot('S')
            .updateOnClick()
            .renderWith { sortItem(player, language) }
            .onClick { context ->
                context.playGeneralClickSound()
                if (context.isRightClick) {
                    selectedSort.set(selectedSort.get(render).previous(), render)
                } else {
                    selectedSort.set(selectedSort.get(render).next(), render)
                }

                GuiState.setSort(context.player.uniqueId, selectedSort.get(render))
                render.openForPlayer(CentralMenu::class.java)
            }

        render.layoutSlot('F', searchItem(player, language)).onClick { context ->
            context.playGeneralClickSound()
            if (context.isShiftClick) {
                GuiState.setSearch(context.player.uniqueId, null)
                render.openForPlayer(CentralMenu::class.java)
                return@onClick
            }

            player.closeInventory()
            player.showDialog(searchWorldDialog(language, player.guiState().currentSearch ?: ""))
        }

        render
            .layoutSlot('P')
            .renderWith {
                if (pagination.canBack()) {
                    previousItem(language)
                } else {
                    outlineItem
                }
            }
            .watch(paginationState)
            .onClick { context ->
                if (!pagination.canBack()) {
                    return@onClick
                }

                context.playNewPageSound()
                pagination.back()
            }

        render
            .layoutSlot('N')
            .renderWith {
                if (pagination.canAdvance()) {
                    nextItem(language)
                } else {
                    outlineItem
                }
            }
            .watch(paginationState)
            .onClick { context ->
                if (!pagination.canAdvance()) {
                    return@onClick
                }

                context.playNewPageSound()
                pagination.advance()
            }
    }

    private fun getBuildingWorlds(
        sortType: GuiState.Sorting,
        search: String?
    ): List<BuildingWorld> {
        val base = WorldManager.findBuildingWorlds()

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

    private fun searchItem(player: Player, language: String) = buildItem(Material.BRUSH) {
        displayName(translate(language, "building-tools.menu.central.search-name"))

        val search = player.guiState().currentSearch

        buildLore {
            emptyLine()

            if (search != null) {
                +translate(language, "building-tools.menu.central.search-current", "search" to search)

                emptyLine()
            }

            +translate(
                language, "building-tools.menu.central.search-reset",
                "shift" to buildText { white("SHIFT".toSmallCaps()) }
            )
        }
    }

    private fun sortItem(player: Player, language: String) = buildItem(Material.COMPARATOR) {
        displayName(translate(language, "building-tools.menu.central.sort-name"))

        val sort = player.guiState().currentSort ?: GuiState.Sorting.CREATED_AT_DESC

        buildLore {
            emptyLine()
            +translate(language, "building-tools.menu.central.sort-header")

            GuiState.Sorting.entries.forEach {
                line {
                    if (it == sort) {
                        appendSpace()
                        spacer("-")
                        appendSpace()
                        append(it.displayName(language)).decorate(TextDecoration.BOLD)
                    } else {
                        spacer("-")
                        appendSpace()
                        append(it.displayName(language))
                    }
                }
            }
        }
    }
}