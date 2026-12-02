package dev.slne.surf.building.gui.view

import dev.slne.surf.api.core.messages.adventure.playSound
import dev.slne.surf.api.core.messages.builder.SurfComponentBuilder
import dev.slne.surf.api.core.util.dateTimeFormatter
import dev.slne.surf.api.paper.builder.buildItem
import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.api.paper.util.BukkitSound
import dev.slne.surf.api.paper.util.toOfflinePlayers
import dev.slne.surf.building.permission.PermissionRegistry
import dev.slne.surf.building.util.translate
import dev.slne.surf.building.world.BuildingWorld
import dev.slne.surf.building.world.Warp
import me.devnatan.inventoryframework.View
import me.devnatan.inventoryframework.context.SlotClickContext
import org.bukkit.Material
import org.bukkit.entity.Player

fun backItem(language: String) = buildItem(Material.BARRIER) {
    displayName(translate(language, "building-tools.menu.back"))
}

fun previousItem(language: String) = buildItem(Material.ARROW) {
    displayName(translate(language, "building-tools.menu.previous-page"))
}

fun nextItem(language: String) = buildItem(Material.ARROW) {
    displayName(translate(language, "building-tools.menu.next-page"))
}

fun View.createWorldItem(language: String, buildingWorld: BuildingWorld) = buildItem(buildingWorld.displayItem) {
    displayName {
        variableValue(buildingWorld.buildingWorldName)
    }

    buildLore {
        emptyLine()
        +translate(
            language,
            if (buildingWorld.status.allowBuild) "building-tools.menu.world.editing" else "building-tools.menu.world.not-editing"
        )
        emptyLine()
        +translate(language, "building-tools.menu.world.creator", "creator" to buildingWorld.authorName)

        +if (buildingWorld.members.isEmpty()) {
            translate(language, "building-tools.menu.world.members-none")
        } else {
            translate(
                language, "building-tools.menu.world.members",
                "count" to buildingWorld.members.size,
                "members" to buildingWorld.members.toOfflinePlayers().joinToString(", ") { it.name ?: "#null" }
            )
        }

        +if (buildingWorld.warps.isEmpty()) {
            translate(language, "building-tools.menu.world.warps-none")
        } else {
            translate(
                language, "building-tools.menu.world.warps",
                "count" to buildingWorld.warps.size,
                "warps" to buildingWorld.warps.joinToString { it.name }
            )
        }

        +translate(language, "building-tools.menu.world.type", "type" to buildingWorld.type.displayName(language))
        +translate(language, "building-tools.menu.world.status", "status" to buildingWorld.status.displayName(language))
        emptyLine()
        +translate(
            language, "building-tools.menu.world.created-at",
            "date" to buildingWorld.createdAt.format(dateTimeFormatter)
        )
        line {
            spacer("#${buildingWorld.buildingWorldId}")
        }
    }
}

fun View.createWarpItem(warp: Warp) = buildItem(warp.displayItem) {
    displayName {
        variableValue(warp.name)
    }

    buildLore {
        emptyLine()
        line {
            spacer("»")
            appendSpace()
            variableKey("X: ")
            variableValue(warp.x)
        }
        line {
            spacer("»")
            appendSpace()
            variableKey("Y: ")
            variableValue(warp.y)
        }
        line {
            spacer("»")
            appendSpace()
            variableKey("Z: ")
            variableValue(warp.z)
        }
    }
}

fun SurfComponentBuilder.appendBlob() = append {
    darkSpacer("▪")
    appendSpace()
}

fun SlotClickContext.playLockedSound() {
    player.playSound(true) {
        type(BukkitSound.BLOCK_CHEST_LOCKED)
    }
}

fun SlotClickContext.playGeneralClickSound() {
    player.playSound(true) {
        type(BukkitSound.UI_BUTTON_CLICK)
    }
}

fun SlotClickContext.playNewPageSound() {
    player.playSound(true) {
        type(BukkitSound.ENTITY_CHICKEN_EGG)
    }
}

fun Player.canModifyBuildingWorld() = this.hasPermission(
    PermissionRegistry.BUILDER
)