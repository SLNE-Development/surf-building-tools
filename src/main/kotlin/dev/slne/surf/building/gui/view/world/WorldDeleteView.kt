package dev.slne.surf.building.gui.view.world

import dev.slne.surf.api.paper.builder.buildItem
import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.api.paper.inventory.framework.outlineItem
import dev.slne.surf.building.gui.view.backItem
import dev.slne.surf.building.gui.view.createWorldItem
import dev.slne.surf.building.util.languageOf
import dev.slne.surf.building.util.translate
import dev.slne.surf.building.world.BuildingWorld
import me.devnatan.inventoryframework.View
import me.devnatan.inventoryframework.ViewConfigBuilder
import me.devnatan.inventoryframework.context.OpenContext
import me.devnatan.inventoryframework.context.RenderContext
import org.bukkit.Material

object WorldDeleteView : View() {
    private val worldHolder = initialState<BuildingWorld>("world")

    override fun onInit(config: ViewConfigBuilder) {
        config.size(3)
            .layout(
                "OOOOOOOOO",
                "OOAOIOCOO",
                "OOOOBOOOO"
            ).cancelInteractions()
    }

    override fun onOpen(open: OpenContext) {
        open.modifyConfig().title(translate(languageOf(open.player), "building-tools.menu.world-delete.title"))
    }

    override fun onFirstRender(render: RenderContext) {
        val language = languageOf(render.player)

        render.layoutSlot('O', outlineItem)
        render.layoutSlot('B', backItem(language))
        render.layoutSlot('C', confirmItem(language))
        render.layoutSlot('A', cancelItem(language))
        render.layoutSlot('I', createWorldItem(language, worldHolder.get(render)))
    }

    private fun confirmItem(language: String) = buildItem(Material.LIME_STAINED_GLASS_PANE) {
        displayName(translate(language, "building-tools.menu.world-delete.confirm-name"))

        buildLore {
            emptyLine()
            +translate(language, "building-tools.menu.world-delete.confirm-lore")
        }
    }

    private fun cancelItem(language: String) = buildItem(Material.RED_STAINED_GLASS_PANE) {
        displayName(translate(language, "building-tools.menu.world-delete.cancel-name"))
    }
}
