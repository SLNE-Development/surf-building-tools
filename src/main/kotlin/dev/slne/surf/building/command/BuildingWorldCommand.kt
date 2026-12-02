package dev.slne.surf.building.command

import com.github.shynixn.mccoroutine.folia.launch
import dev.jorel.commandapi.kotlindsl.*
import dev.slne.surf.api.paper.command.executors.playerExecutorSuspend
import dev.slne.surf.api.paper.inventory.framework.viewFrame
import dev.slne.surf.building.buildingConfig
import dev.slne.surf.building.command.argument.buildingWorldArgument
import dev.slne.surf.building.gui.view.CentralMenu
import dev.slne.surf.building.permission.PermissionRegistry
import dev.slne.surf.building.plugin
import dev.slne.surf.building.service.WorldManager
import dev.slne.surf.building.util.languageOf
import dev.slne.surf.building.util.sendTranslated
import dev.slne.surf.building.util.translate
import dev.slne.surf.building.world.BuildingWorld
import net.kyori.adventure.text.event.ClickEvent
import org.bukkit.Bukkit

fun buildingWorldCommand() = commandTree("buildingworld") {
    withAliases("bWorld", "bw")
    withPermission(PermissionRegistry.COMMAND)

    playerExecutor { player, _ ->
        viewFrame.open(CentralMenu::class.java, player)
    }

    literalArgument("create") {
        stringArgument("name") {
            playerExecutorSuspend { player, args ->
                val name: String by args

                val success =
                    WorldManager.createWorld(
                        name, player.name, player.uniqueId,
                        BuildingWorld.Type.VOID
                    )

                if (success != null) {
                    val language = languageOf(player)
                    val joinButton = translate(language, "building-tools.command.create.join-button")
                        .clickEvent(ClickEvent.callback {
                            plugin.launch {
                                WorldManager.joinAndOrLoadBuildingWorld(
                                    player,
                                    success.buildingWorldId
                                )
                            }
                        })

                    player.sendMessage(
                        translate(language, "building-tools.command.create.success", "join" to joinButton)
                    )
                } else {
                    player.sendTranslated("building-tools.command.create.failed")
                }
            }
        }
    }

    literalArgument("join") {
        buildingWorldArgument("bWorld") {
            playerExecutorSuspend { player, args ->
                val bWorld: BuildingWorld by args

                val success =
                    WorldManager.joinAndOrLoadBuildingWorld(player, bWorld.buildingWorldId)

                if (success) {
                    player.sendTranslated("building-tools.command.join.success")
                } else {
                    player.sendTranslated("building-tools.command.join.failed")
                }
            }
        }
    }

    literalArgument("delete") {
        buildingWorldArgument("bWorld") {
            playerExecutor { player, args ->
                val bWorld: BuildingWorld by args

                plugin.launch {
                    val success = WorldManager.deleteBuildingWorld(bWorld.buildingWorldId)

                    if (success) {
                        player.sendTranslated("building-tools.command.delete.success")
                    } else {
                        player.sendTranslated("building-tools.command.delete.failed")
                    }
                }
            }
        }
    }

    literalArgument("load") {
        buildingWorldArgument("bWorld") {
            playerExecutorSuspend { player, args ->
                val bWorld: BuildingWorld by args

                val success = WorldManager.loadBuildingWorld(
                    bWorld.buildingWorldId
                )

                if (success) {
                    player.sendTranslated("building-tools.command.load.success")
                } else {
                    player.sendTranslated("building-tools.command.load.failed")
                }
            }
        }
    }

    literalArgument("done") {
        buildingWorldArgument("bWorld") {
            playerExecutor { player, args ->
                val bWorld: BuildingWorld by args

                val success = WorldManager.changeStatus(
                    bWorld, BuildingWorld.Status.DONE
                )

                if (success) {
                    player.sendTranslated("building-tools.command.done.success")
                } else {
                    player.sendTranslated("building-tools.command.done.already")
                }
            }
        }
    }

    literalArgument("published") {
        buildingWorldArgument("bWorld") {
            playerExecutor { player, args ->
                val bWorld: BuildingWorld by args

                val success = WorldManager.changeStatus(
                    bWorld, BuildingWorld.Status.PUBLISHED
                )

                if (success) {
                    player.sendTranslated("building-tools.command.published.success")
                } else {
                    player.sendTranslated("building-tools.command.published.already")
                }
            }
        }
    }

    literalArgument("lobby") {
        playerExecutor { player, _ ->
            player.teleportAsync(
                Bukkit.getWorld(buildingConfig.lobbyWorldName)?.spawnLocation
                    ?: error("Lobby world not found")
            ).thenRun {
                player.sendTranslated("building-tools.command.lobby.success")
            }
        }
    }
}
