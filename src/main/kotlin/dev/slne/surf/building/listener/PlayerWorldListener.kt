package dev.slne.surf.building.listener

import dev.slne.surf.api.core.font.toSmallCaps
import dev.slne.surf.api.core.messages.adventure.buildText
import dev.slne.surf.api.core.util.mutableObject2ObjectMapOf
import dev.slne.surf.api.paper.scoreboard.SurfScoreboard
import dev.slne.surf.api.paper.scoreboard.SurfScoreboardApi
import dev.slne.surf.building.plugin
import dev.slne.surf.building.service.WorldManager
import dev.slne.surf.building.service.WorldPlayerDataManager
import dev.slne.surf.building.util.currentBuildingWorld
import dev.slne.surf.building.util.infoColored
import dev.slne.surf.building.util.isBuildingWorld
import dev.slne.surf.building.util.languageOf
import dev.slne.surf.building.util.primaryColored
import dev.slne.surf.building.util.translatePlain
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerChangedWorldEvent
import org.bukkit.event.world.WorldSaveEvent
import java.util.*

object PlayerWorldListener : Listener {
    private val _scoreboards = mutableObject2ObjectMapOf<UUID, SurfScoreboard>()

    @EventHandler
    fun onWorldChange(event: PlayerChangedWorldEvent) {
        val player = event.player
        val toWorld = event.player.world

        hideScoreboard(player)
        WorldManager.buildingWorlds.forEach { it.currentPlayers.remove(player.uniqueId) }

        if (event.from.isBuildingWorld()) {
            WorldManager.getBuildingWorldByWorld(event.from)?.let {
                WorldPlayerDataManager.savePlayerData(player, it)
            }
        }

        if (toWorld.isBuildingWorld()) {
            showScoreboard(player)

            player.currentBuildingWorld()?.let {
                it.currentPlayers.add(player.uniqueId)

                WorldPlayerDataManager.loadPlayerData(player, it)
            }
        } else {
            event.player.inventory.clear()
            event.player.inventory.heldItemSlot = 4
            event.player.inventory.setItem(4, plugin.menuItem(languageOf(event.player)))
        }
    }

    @EventHandler
    fun onSave(event: WorldSaveEvent) {
        event.world.players.forEach {
            val buildingWorld = it.currentBuildingWorld() ?: return@forEach
            WorldPlayerDataManager.savePlayerData(it, buildingWorld)
        }

        WorldManager.buildingWorlds.forEach {
            WorldManager.saveBuildingWorld(it)
        }
    }

    private fun showScoreboard(player: Player) {
        val language = languageOf(player)
        val title = translatePlain(language, "building-tools.scoreboard.title")

        _scoreboards[player.uniqueId] = SurfScoreboardApi.createScoreboard(buildText {
            primaryColored("     $title     ".toSmallCaps(), TextDecoration.BOLD)
        })
            .addEmptyLine()
            .addLine(buildText {
                infoColored(translatePlain(language, "building-tools.scoreboard.world").toSmallCaps())
            })
            .addUpdatableLine {
                buildText {
                    variableValue(
                        player.currentBuildingWorld()?.buildingWorldName
                            ?: translatePlain(language, "building-tools.scoreboard.unknown")
                    )
                }
            }
            .addEmptyLine()
            .addLine(buildText {
                infoColored(translatePlain(language, "building-tools.scoreboard.owner").toSmallCaps())
            })
            .addUpdatableLine {
                buildText {
                    variableValue(player.currentBuildingWorld()?.authorName ?: "/")
                }
            }
            .addEmptyLine()
            .addLine(buildText {
                infoColored(translatePlain(language, "building-tools.scoreboard.status").toSmallCaps())
            })
            .addUpdatableLine {
                buildText {
                    variableValue(player.currentBuildingWorld()?.status?.displayName(language) ?: "/")
                }
            }
            .addEmptyLine()
            .buildAutoUpdatable()

        _scoreboards[player.uniqueId]?.enable()
        _scoreboards[player.uniqueId]?.addViewer(player)
    }

    private fun hideScoreboard(player: Player) {
        _scoreboards[player.uniqueId]?.disable()
        _scoreboards.remove(player.uniqueId)
    }
}