package com.asmax.world.redesign

import com.asmax.world.redesign.bluetooth.DiscoveredDevice
import com.asmax.world.redesign.ui.state.AppTab
import com.asmax.world.redesign.ui.state.AsmaxUiState
import com.asmax.world.redesign.ui.state.EncLevel
import com.asmax.world.redesign.ui.state.EqPreset
import com.asmax.world.redesign.ui.state.LedMode
import com.asmax.world.redesign.ui.state.MeshMode
import com.asmax.world.redesign.ui.state.OtaStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AsmaxAppLogicTest {

    @Test
    fun defaultStateIsCleanAndDisconnected() {
        val state = AsmaxUiState()
        assertEquals(AppTab.HOME, state.selectedTab)
        assertFalse(state.isConnected)
        assertNull(state.connectedDeviceName)
        assertEquals(MeshMode.GROUP, state.meshMode)
        assertEquals(EqPreset.HIGHWAY, state.eqPreset)
        assertEquals(EncLevel.MAX, state.encLevel)
        assertEquals(LedMode.BREATHING, state.ledMode)
        assertEquals(OtaStatus.UPDATE_AVAILABLE, state.otaStatus)
        assertEquals(60, state.audioDuckingPercent)
        assertTrue(state.hiMaxVoiceEnabled)
        assertTrue(state.autoAnswerCalls)
        assertTrue(state.crashSosEnabled)
    }

    @Test
    fun tabsAndModesContainExpectedEntries() {
        assertEquals(listOf("Home", "Sound", "Settings"), AppTab.entries.map { it.label })
        assertEquals(listOf("Free Mesh", "Group Mesh", "CloudTalk 5G"), MeshMode.entries.map { it.label })
        assertEquals(listOf("Balanced", "Highway", "Bass", "Vocal"), EqPreset.entries.map { it.label })
    }

    @Test
    fun discoveredDevicesPrioritizeAsmaxAndBonded() {
        val devices = listOf(
            DiscoveredDevice("00:01", "Generic Speaker", isBonded = false, isAsmax = false),
            DiscoveredDevice("00:02", "Car Audio", isBonded = true, isAsmax = false),
            DiscoveredDevice("00:03", "ASMAX F1 Pro", isBonded = true, isAsmax = true),
            DiscoveredDevice("00:04", "ASMAX Z1", isBonded = false, isAsmax = true),
        )
        val sorted = devices.sortedWith(
            compareByDescending<DiscoveredDevice> { it.isAsmax }
                .thenByDescending { it.isBonded }
                .thenBy { it.name.lowercase() },
        )
        assertEquals("ASMAX F1 Pro", sorted[0].name)
        assertEquals("ASMAX Z1", sorted[1].name)
        assertEquals("Car Audio", sorted[2].name)
        assertEquals("Generic Speaker", sorted[3].name)
    }
}
