package dev.slne.surf.building.gui.view.world

import dev.slne.surf.api.paper.builder.buildItem
import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.api.paper.inventory.framework.outlineItem
import dev.slne.surf.building.gui.util.MenuHeads
import dev.slne.surf.building.gui.view.*
import dev.slne.surf.building.util.languageOf
import dev.slne.surf.building.util.translate
import dev.slne.surf.building.world.BuildingWorld
import me.devnatan.inventoryframework.View
import me.devnatan.inventoryframework.ViewConfigBuilder
import me.devnatan.inventoryframework.context.OpenContext
import me.devnatan.inventoryframework.context.RenderContext

object WorldView : View() {
    private val worldHolder = initialState<BuildingWorld>("world")

    override fun onInit(config: ViewConfigBuilder) {
        config.size(3).layout(
            "OOOOIOOOO",
            "OSOOWOODO",
            "OOOOBOOOO"
        ).cancelInteractions()
    }

    override fun onOpen(open: OpenContext) {
        open.modifyConfig().title(translate(languageOf(open.player), "building-tools.menu.world-view.title"))
    }

    override fun onFirstRender(render: RenderContext) {
        val world = worldHolder.get(render)
        val language = languageOf(render.player)

        render.layoutSlot('O', outlineItem)
        render.layoutSlot('D', deleteItem(language))
        render.layoutSlot('I', createWorldItem(language, world))
        render.layoutSlot('S').renderWith {
            statusItem(language, world.status)
        }.updateOnClick()
        render.layoutSlot('B', backItem(language)).onClick { click ->
            click.playGeneralClickSound()
            click.openForPlayer(CentralMenu::class.java)
        }
    }

    private fun deleteItem(language: String) = MenuHeads.DELETE.clone().apply {
        displayName(translate(language, "building-tools.menu.world-view.delete-name"))
    }

    private fun statusItem(language: String, status: BuildingWorld.Status) = buildItem(status.material) {
        displayName(
            translate(language, "building-tools.menu.world-view.status-name", "status" to status.displayName(language))
        )

        buildLore {
            emptyLine()
            +translate(
                language,
                if (status.allowBuild) "building-tools.menu.world-view.can-edit" else "building-tools.menu.world-view.cannot-edit"
            )
            emptyLine()

            BuildingWorld.Status.entries.forEach {
                line {
                    if (it == status) {
                        appendSpace()
                    }
                    appendBlob()
                    variableValue(it.displayName(language))
                }
            }
        }
    }
}
