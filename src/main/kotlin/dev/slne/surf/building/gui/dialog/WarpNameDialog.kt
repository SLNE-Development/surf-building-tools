package dev.slne.surf.building.gui.dialog

import dev.slne.surf.api.core.messages.adventure.playSound
import dev.slne.surf.api.paper.dialog.base
import dev.slne.surf.api.paper.dialog.builder.actionButton
import dev.slne.surf.api.paper.dialog.dialog
import dev.slne.surf.api.paper.dialog.type
import dev.slne.surf.building.util.primaryColored
import dev.slne.surf.building.util.sendTranslated
import dev.slne.surf.building.util.translate
import dev.slne.surf.building.util.translatePlain
import dev.slne.surf.building.world.BuildingWorld
import dev.slne.surf.building.world.Warp
import org.bukkit.Sound

@Suppress("UnstableApiUsage")
fun showWarpNameDialog(
    language: String,
    buildingWorld: BuildingWorld,
    currentWarp: Warp?,
    onComplete: (String?) -> Unit
) = dialog {
    base {
        title {
            primaryColored(
                translatePlain(
                    language,
                    if (currentWarp == null) "building-tools.dialog.warp.create-title" else "building-tools.dialog.warp.rename-title"
                )
            )
        }
        body {
            plainMessage {
                append(translate(language, "building-tools.dialog.warp.body"))
            }

            input {
                text("warp_name") {
                    label { primaryColored(translatePlain(language, "building-tools.dialog.warp.name-label")) }
                    width(300)
                    initial(currentWarp?.name ?: "")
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
                        onComplete(null)
                    }
                }
            }, actionButton {
                label { append(translate(language, "building-tools.dialog.confirm")) }
                tooltip { append(translate(language, "building-tools.dialog.confirm-hover")) }
                width(200)

                action {
                    customPlayerClick { response, player ->
                        val name = response.getText("warp_name")?.trim()?.replace(" ", "-")

                        if (name.isNullOrEmpty() || name == "-") {
                            player.sendTranslated("building-tools.dialog.invalid-name")
                            player.playSound(true) {
                                type(Sound.ENTITY_VILLAGER_NO)
                            }
                            player.closeDialog()
                            onComplete(null)
                            return@customPlayerClick
                        }

                        player.closeDialog()
                        onComplete(name)
                    }
                }
            })
        }
    }
}
