package net.yqloss.awdawdawdawd

import com.odtheking.odin.config.ModuleConfig
import com.odtheking.odin.features.ModuleManager
import net.yqloss.awdawdawdawd.features.impl.floor7.SuperFunnyMelodyMessage
import net.fabricmc.api.ClientModInitializer

object OdinAddon : ClientModInitializer {

    override fun onInitializeClient() {
        println("Odin Addon initialized!")

        ModuleManager.registerModules(ModuleConfig("superfunnymelodymessage.json"),
          SuperFunnyMelodyMessage
        )
    }
}
