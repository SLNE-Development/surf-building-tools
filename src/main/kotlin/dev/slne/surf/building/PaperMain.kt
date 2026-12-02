package dev.slne.surf.building

import com.github.shynixn.mccoroutine.folia.SuspendingJavaPlugin
import dev.slne.surf.api.paper.builder.buildItem
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.api.paper.event.register
import dev.slne.surf.api.paper.inventory.framework.register
import dev.slne.surf.building.command.buildingWorldCommand
import dev.slne.surf.building.config.BuildingConfigHolder
import dev.slne.surf.building.gui.view.CentralMenu
import dev.slne.surf.building.gui.view.warp.WarpView
import dev.slne.surf.building.gui.view.warp.WarpsView
import dev.slne.surf.building.gui.view.world.*
import dev.slne.surf.building.listener.*
import dev.slne.surf.building.service.WorldConfigManager
import dev.slne.surf.building.util.TRANSLATION_NAMESPACE
import dev.slne.surf.building.util.primaryColored
import dev.slne.surf.building.util.translatePlain
import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.core.api.i18n.TranslationRegistration
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.bukkit.plugin.java.JavaPlugin

val plugin get() = JavaPlugin.getPlugin(PaperMain::class.java)

class PaperMain : SuspendingJavaPlugin() {
    override suspend fun onLoadAsync() {
        registerTranslations()

        CentralMenu.register()
        WorldView.register()
        WarpsView.register()
        WarpView.register()
        WorldCreateView.register()
        WorldCreateItemView.register()
        WorldDeleteView.register()
        WorldEditItemView.register()
    }

    override suspend fun onEnableAsync() {
        ConnectionListener.register()
        PlayerWorldListener.register()
        MenuItemListener.register()
        PlayerMoveListener.register()
        PlayerWorldStatusListener.register()

        buildingWorldCommand()

        WorldConfigManager.cacheAllBuildingWorlds()
    }

    private fun registerTranslations() {
        when (val result = SurfTranslationsApi.registerTranslations(TRANSLATION_NAMESPACE, javaClass.classLoader)) {
            is TranslationRegistration.Registered ->
                result.warnings.forEach { logger.warning("Translation problem: $it") }

            else -> logger.severe("Translations of $TRANSLATION_NAMESPACE not registered: $result")
        }
    }

    val menuItemKey by lazy { NamespacedKey(this, "menu-item") }

    /** The hotbar item that opens the building worlds menu, named in [language]. */
    fun menuItem(language: String) = buildItem(Material.COMPASS) {
        displayName {
            primaryColored(translatePlain(language, "building-tools.menu-item.name"))
        }
        editPersistentDataContainer { it.set(menuItemKey, PersistentDataType.BOOLEAN, true) }
    }
}

/** Whether this is the hotbar item of [PaperMain.menuItem], in any language. */
fun ItemStack?.isMenuItem(): Boolean =
    this != null && !isEmpty && persistentDataContainer.has(plugin.menuItemKey, PersistentDataType.BOOLEAN)

val buildingConfigHolder = BuildingConfigHolder()
val buildingConfig get() = buildingConfigHolder.config
