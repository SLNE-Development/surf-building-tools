package dev.slne.surf.building.gui.view.world

import com.github.shynixn.mccoroutine.folia.launch
import dev.slne.surf.api.core.messages.adventure.buildText
import dev.slne.surf.api.paper.builder.buildItem
import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.api.paper.inventory.framework.outlineItem
import dev.slne.surf.building.gui.dialog.showBuildingWorldCreateNameDialog
import dev.slne.surf.building.gui.view.CentralMenu
import dev.slne.surf.building.gui.view.backItem
import dev.slne.surf.building.gui.view.playGeneralClickSound
import dev.slne.surf.building.plugin
import dev.slne.surf.building.service.WorldManager
import dev.slne.surf.building.util.languageOf
import dev.slne.surf.building.util.sendTranslated
import dev.slne.surf.building.util.translate
import dev.slne.surf.building.util.translatePlain
import dev.slne.surf.building.world.BuildingWorld
import me.devnatan.inventoryframework.View
import me.devnatan.inventoryframework.ViewConfigBuilder
import me.devnatan.inventoryframework.context.OpenContext
import me.devnatan.inventoryframework.context.RenderContext
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Material

object WorldCreateView : View() {
    private val nameHolder = initialState<String?>("name")
    private val typeHolder = initialState<BuildingWorld.Type?>("type")
    private val displayItemHolder = initialState<Material?>("displayItem")

    private const val NOT_SET_KEY = "building-tools.menu.world-create.not-set"

    override fun onInit(config: ViewConfigBuilder) {
        config.size(3)
            .layout(
                "OOOOOOOOO",
                "ON  T  IO",
                "BOOOCOOOO",
            )
            .cancelInteractions()
    }

    override fun onOpen(open: OpenContext) {
        open.modifyConfig().title(translate(languageOf(open.player), "building-tools.menu.world-create.title"))
    }

    override fun onFirstRender(render: RenderContext) {
        val language = languageOf(render.player)

        render.layoutSlot('B', backItem(language)).onClick { click ->
            click.playGeneralClickSound()
            click.openForPlayer(CentralMenu::class.java)
        }
        render.layoutSlot('O', outlineItem)
        render.layoutSlot('N').renderWith { nameItem(language, nameHolder.get(render)) }.onClick { click ->
            click.playGeneralClickSound()
            click.closeForPlayer()
            click.player.showDialog(
                showBuildingWorldCreateNameDialog(
                    language,
                    nameHolder.get(click),
                    typeHolder.get(click),
                    displayItemHolder.get(click)
                )
            )
        }
        render.layoutSlot('T').renderWith { typeItem(language, typeHolder.get(render)) }.updateOnClick()
            .onClick { click ->
                click.playGeneralClickSound()
                val currentType = typeHolder.get(click) ?: BuildingWorld.Type.entries.first()

                if (click.isLeftClick) {
                    typeHolder.set(currentType.next(), render)
                } else {
                    typeHolder.set(currentType.previous(), render)
                }
            }
        render.layoutSlot('I').renderWith { displayItem(language, displayItemHolder.get(render)) }
            .onClick { click ->
                click.playGeneralClickSound()
                click.openForPlayer(
                    WorldCreateItemView::class.java, mutableMapOf(
                        "name" to nameHolder.get(click),
                        "type" to typeHolder.get(click),
                        "displayItem" to displayItemHolder.get(click)
                    )
                )
            }
        render.layoutSlot('C').renderWith {
            createItem(
                language,
                nameHolder.get(render),
                typeHolder.get(render),
                displayItemHolder.get(render)
            )
        }.onClick { click ->
            click.playGeneralClickSound()
            val name = nameHolder.get(click)
            val type = typeHolder.get(click)
            val displayItem = displayItemHolder.get(click)

            if (name != null && type != null && displayItem != null) {
                click.openForPlayer(CentralMenu::class.java)
                click.player.sendTranslated("building-tools.menu.world-create.creating")

                plugin.launch {
                    val world = WorldManager.createWorld(
                        name,
                        click.player.name,
                        click.player.uniqueId,
                        type,
                        displayItem
                    )

                    if (world == null) {
                        click.player.sendTranslated("building-tools.menu.world-create.failed")
                    } else {
                        click.player.sendTranslated("building-tools.menu.world-create.success")
                    }
                }
            }
        }
    }

    private fun nameItem(language: String, current: String?) = buildItem(Material.NAME_TAG) {
        displayName(
            translate(
                language, "building-tools.menu.world-create.name-name",
                "name" to (current ?: translatePlain(language, NOT_SET_KEY))
            )
        )

        buildLore {
            emptyLine()
            +translate(language, "building-tools.menu.world-create.name-lore")
        }
    }

    private fun typeItem(language: String, current: BuildingWorld.Type?) = buildItem(Material.COMPASS) {
        displayName(
            translate(
                language, "building-tools.menu.world-create.type-name",
                "type" to (current?.displayName(language) ?: translatePlain(language, NOT_SET_KEY))
            )
        )

        buildLore {
            emptyLine()
            BuildingWorld.Type.entries.forEach {
                line {
                    if (current == it) {
                        appendSpace()
                        appendSpace()
                        spacer("-")
                        appendSpace()
                        variableValue(it.displayName(language), TextDecoration.BOLD)
                    } else {
                        spacer("»")
                        appendSpace()
                        variableValue(it.displayName(language))
                    }
                }
            }
        }
    }

    /** The display block's name, or "not set" in the colour of [notSetColor]. */
    private fun blockName(
        language: String,
        current: Material?,
        notSetColor: (String) -> Component
    ): Component =
        if (current != null) {
            Component.translatable(current.translationKey())
        } else {
            notSetColor(translatePlain(language, NOT_SET_KEY))
        }

    private fun displayItem(language: String, current: Material?) = buildItem(current ?: Material.GRASS_BLOCK) {
        displayName(
            translate(
                language, "building-tools.menu.world-create.display-item-name",
                "block" to blockName(language, current) { buildText { info(it) } }
            )
        )

        buildLore {
            emptyLine()
            +translate(language, "building-tools.menu.world-create.display-item-lore")
        }
    }

    private fun createItem(language: String, name: String?, type: BuildingWorld.Type?, displayItem: Material?) =
        buildItem(Material.GREEN_CONCRETE) {
            displayName(translate(language, "building-tools.menu.world-create.create-name"))

            buildLore {
                +translate(
                    language, "building-tools.menu.world-create.create-name-line",
                    "name" to (name ?: translatePlain(language, NOT_SET_KEY))
                )
                +translate(
                    language, "building-tools.menu.world-create.create-type-line",
                    "type" to (type?.displayName(language) ?: translatePlain(language, NOT_SET_KEY))
                )
                +translate(
                    language, "building-tools.menu.world-create.create-display-item-line",
                    "block" to blockName(language, displayItem) { buildText { note(it) } }
                )

                if (name == null || type == null || displayItem == null) {
                    +translate(language, "building-tools.menu.world-create.create-missing")
                } else {
                    +translate(language, "building-tools.menu.world-create.create-click")
                }
            }
        }
}
