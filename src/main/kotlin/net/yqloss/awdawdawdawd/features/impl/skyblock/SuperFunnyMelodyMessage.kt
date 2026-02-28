package net.yqloss.awdawdawdawd.features.impl.skyblock

import com.odtheking.odin.clickgui.settings.Setting.Companion.withDependency
import com.odtheking.odin.clickgui.settings.impl.BooleanSetting
import com.odtheking.odin.clickgui.settings.impl.StringSetting
import com.odtheking.odin.events.ChatPacketEvent
import com.odtheking.odin.events.TerminalEvent
import com.odtheking.odin.events.WorldEvent
import com.odtheking.odin.events.core.on
import com.odtheking.odin.events.core.onReceive
import com.odtheking.odin.features.Module
import com.odtheking.odin.features.impl.floor7.termsim.TermSimGUI
import com.odtheking.odin.features.impl.render.ClickGUIModule
import com.odtheking.odin.utils.equalsOneOf
import com.odtheking.odin.utils.network.WebUtils.gson
import com.odtheking.odin.utils.network.webSocket
import com.odtheking.odin.utils.render.getStringWidth
import com.odtheking.odin.utils.render.textDim
import com.odtheking.odin.utils.sendCommand
import com.odtheking.odin.utils.skyblock.LocationUtils
import com.odtheking.odin.utils.skyblock.dungeon.DungeonUtils
import com.odtheking.odin.utils.skyblock.dungeon.M7Phases
import com.odtheking.odin.utils.skyblock.dungeon.terminals.TerminalTypes
import com.odtheking.odin.utils.skyblock.dungeon.terminals.TerminalUtils
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket
import net.minecraft.world.item.Items
import java.util.concurrent.ConcurrentHashMap
import kotlin.collections.component1
import kotlin.collections.component2

object SuperFunnyMelodyMessage : Module(
  name = "Super Funny Melody Message",
  description = "Helpful messages for the melody terminal in floor 7 with customizable 25 50 75 messages."
) {
  private val melodyMessage by StringSetting("Melody Message", "pc Melody Terminal start!", 256, desc = "")
  private val melodyMessage25 by StringSetting("Melody Message 25", "pc Melody 25%", 256, desc = "")
  private val melodyMessage50 by StringSetting("Melody Message 50", "pc Melody 50%", 256, desc = "")
  private val melodyMessage75 by StringSetting("Melody Message 75", "pc Melody 75%", 256, desc = "")

  private val lastSent = MelodyData(null, null, null)

  init {
    on<TerminalEvent.Open> {
      if (DungeonUtils.getF7Phase() != M7Phases.P3 || terminal.type != TerminalTypes.MELODY || mc.screen is TermSimGUI) return@on
      if (melodyMessage.isNotBlank()) sendCommand(melodyMessage)
    }

    onReceive<ClientboundContainerSetSlotPacket> {
      onSlotUpdate(this)
    }

    on<TerminalEvent.Close> {
      if (terminal.type != TerminalTypes.MELODY) return@on
    }
  }

  private fun onSlotUpdate(packet: ClientboundContainerSetSlotPacket) {
    val term = TerminalUtils.currentTerm ?: return
    if (DungeonUtils.getF7Phase() != M7Phases.P3 || term.type != TerminalTypes.MELODY || mc.screen is TermSimGUI) return

    val item = packet.item?.item ?: return
    if (item == Items.LIME_TERRACOTTA) {
      val position = packet.slot / 9
      if (lastSent.clay == position) return
      when (position) {
        2 -> if (melodyMessage25.isNotBlank()) sendCommand(melodyMessage25)
        3 -> if (melodyMessage50.isNotBlank()) sendCommand(melodyMessage50)
        4 -> if (melodyMessage75.isNotBlank()) sendCommand(melodyMessage75)
      }
      lastSent.clay = position
      return
    }
  }

  private data class MelodyData(var purple: Int?, var pane: Int?, var clay: Int?)
}
