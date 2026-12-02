package dev.slne.surf.building.gui.dialog

import dev.slne.surf.api.paper.dialog.search.searchDialog
import dev.slne.surf.api.paper.inventory.framework.viewFrame
import dev.slne.surf.building.gui.GuiState
import dev.slne.surf.building.gui.view.CentralMenu
import dev.slne.surf.building.util.translate
import org.bukkit.entity.Player

@Suppress("UnstableApiUsage")
fun searchWorldDialog(language: String, initial: String) = searchDialog(
    title = {
        append(translate(language, "building-tools.dialog.search.title"))
    },
    searchInput = {
        initialValue = initial
    },
    body = {
        plainMessage {
            append(translate(language, "building-tools.dialog.search.body"))
        }
    },
    onSearch = { player, query ->
        search(player, query)
    },
    onClose = { player, query ->
        search(player, query)
    }
)

private fun search(player: Player, query: String) {
    GuiState.setSearch(player.uniqueId, query)
    viewFrame.open(CentralMenu::class.java, player)
}
