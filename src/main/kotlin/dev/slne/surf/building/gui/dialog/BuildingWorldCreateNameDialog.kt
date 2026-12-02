package dev.slne.surf.building.gui.dialog

import dev.slne.surf.api.paper.dialog.base
import dev.slne.surf.api.paper.dialog.builder.actionButton
import dev.slne.surf.api.paper.dialog.dialog
import dev.slne.surf.api.paper.dialog.type
import dev.slne.surf.api.paper.inventory.framework.viewFrame
import dev.slne.surf.building.gui.view.world.WorldCreateView
import dev.slne.surf.building.util.primaryColored
import dev.slne.surf.building.util.translate
import dev.slne.surf.building.util.translatePlain
import dev.slne.surf.building.world.BuildingWorld
import org.bukkit.Material

@Suppress("UnstableApiUsage")
fun showBuildingWorldCreateNameDialog(
    language: String,
    name: String? = null,
    type: BuildingWorld.Type? = null,
    displayItem: Material? = null
) = dialog {
    base {
        title { primaryColored(translatePlain(language, "building-tools.dialog.world-create.title")) }
        body {
            plainMessage {
                append(translate(language, "building-tools.dialog.world-create.body"))
            }

            input {
                text("bworld_name") {
                    label { primaryColored(translatePlain(language, "building-tools.dialog.world-name-label")) }
                    width(300)
                    name?.let {
                        initial(it)
                    }
                    maxLength(64)
                }
            }
        }

        type {
            confirmation(actionButton {
                label { append(translate(language, "building-tools.dialog.cancel")) }
                tooltip { append(translate(language, "building-tools.dialog.cancel-hover")) }
                width(200)

                action {
                    customPlayerClick { _, player ->
                        player.closeDialog()
                        viewFrame.open(
                            WorldCreateView::class.java, player, mutableMapOf(
                                "name" to name,
                                "type" to type,
                                "displayItem" to displayItem
                            )
                        )
                    }
                }
            }, actionButton {
                label { append(translate(language, "building-tools.dialog.confirm")) }
                tooltip { append(translate(language, "building-tools.dialog.confirm-hover")) }
                width(200)

                action {
                    customPlayerClick { response, player ->
                        val name = response.getText("bworld_name")?.trim()?.replace(" ", "-")

                        player.closeDialog()
                        viewFrame.open(
                            WorldCreateView::class.java, player, mutableMapOf(
                                "name" to name,
                                "type" to type,
                                "displayItem" to displayItem
                            )
                        )
                    }
                }
            })
        }
    }
}
