package dev.slne.surf.building.gui.view.warp

import dev.slne.surf.api.core.messages.adventure.playSound
import dev.slne.surf.api.paper.builder.buildItem
import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.api.paper.inventory.framework.outlineItem
import dev.slne.surf.api.paper.util.BukkitSound
import dev.slne.surf.building.gui.util.MenuHeads
import dev.slne.surf.building.gui.view.*
import dev.slne.surf.building.util.languageOf
import dev.slne.surf.building.util.translate
import dev.slne.surf.building.world.BuildingWorld
import dev.slne.surf.building.world.Warp
import me.devnatan.inventoryframework.View
import me.devnatan.inventoryframework.ViewConfigBuilder
import me.devnatan.inventoryframework.context.OpenContext
import me.devnatan.inventoryframework.context.RenderContext
import org.bukkit.Material
import org.bukkit.entity.Player

object WarpView : View() {
    private val warpHolder = initialState<Warp>("warp")
    private val worldHolder = initialState<BuildingWorld>("world")

    override fun onInit(config: ViewConfigBuilder) {
        config.size(3).layout(
            "OOOOIOOOO",
            "OSOOWOODO",
            "OOOOBOOOO"
        ).cancelInteractions()
    }

    override fun onOpen(open: OpenContext) {
        open.modifyConfig().title(translate(languageOf(open.player), "building-tools.menu.warp.title"))
    }

    override fun onFirstRender(render: RenderContext) {
        val world = worldHolder.get(render)
        val warp = warpHolder.get(render)
        val language = languageOf(render.player)

        render.layoutSlot('O', outlineItem)
        render.layoutSlot('D', deleteItem(render.player, language))
        render.layoutSlot('I', createWarpItem(warp))
        render.layoutSlot('W', teleportItem(language)).onClick { click ->
            click.player.teleportAsync(warp.location(world.world)).thenRun {
                click.player.playSound(true) {
                    type(BukkitSound.ENTITY_ENDERMAN_TELEPORT)
                }
            }
        }
        render.layoutSlot('B', backItem(language)).onClick { click ->
            click.playGeneralClickSound()
            click.openForPlayer(WarpsView::class.java)
        }
    }

    private fun teleportItem(language: String) = buildItem(Material.ENDER_EYE) {
        displayName(translate(language, "building-tools.menu.warp.teleport-name"))

        buildLore {
            emptyLine()
            +translate(language, "building-tools.menu.warp.teleport-lore")
        }
    }

    private fun deleteItem(player: Player, language: String) = MenuHeads.DELETE.clone().apply {
        displayName(translate(language, "building-tools.menu.warp.delete-name"))

        buildLore {
            emptyLine()
            if (player.canModifyBuildingWorld()) {
                +translate(language, "building-tools.menu.warp.delete-lore")
            } else {
                +translate(language, "building-tools.menu.warp.delete-builders-only")
            }
        }
    }
}
