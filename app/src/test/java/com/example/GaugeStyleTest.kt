package com.example

import com.example.data.model.GaugeStyle
import com.example.data.model.VehicleProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GaugeStyleTest {

    @Test
    fun gaugeStyleFromRawResolvesAllModesAndDefaultsSafely() {
        assertEquals(GaugeStyle.CLASSIC_CLUSTER, GaugeStyle.fromRaw(null))
        assertEquals(GaugeStyle.CLASSIC_CLUSTER, GaugeStyle.fromRaw("UNKNOWN_STYLE"))
        assertEquals(GaugeStyle.CLASSIC_CLUSTER, GaugeStyle.fromRaw("CLASSIC_CLUSTER"))
        assertEquals(GaugeStyle.FLAT_DESIGN, GaugeStyle.fromRaw("FLAT_DESIGN"))
        assertEquals(GaugeStyle.DIGITAL_RETRO, GaugeStyle.fromRaw("DIGITAL_RETRO"))
        assertEquals(GaugeStyle.HIGH_CONTRAST_RACING, GaugeStyle.fromRaw("HIGH_CONTRAST_RACING"))
        assertEquals(GaugeStyle.DIGITAL_MINIMAL, GaugeStyle.fromRaw("DIGITAL_MINIMAL"))
    }

    @Test
    fun vehicleProfileResolvesStoredGaugeStyle() {
        val flatProfile = VehicleProfile(gaugeStyle = GaugeStyle.FLAT_DESIGN.name)
        val retroProfile = VehicleProfile(gaugeStyle = GaugeStyle.DIGITAL_RETRO.name)
        val racingProfile = VehicleProfile(gaugeStyle = GaugeStyle.HIGH_CONTRAST_RACING.name)
        val digitProfile = VehicleProfile(gaugeStyle = GaugeStyle.DIGITAL_MINIMAL.name)
        val defaultProfile = VehicleProfile()

        assertEquals(GaugeStyle.FLAT_DESIGN, flatProfile.resolvedGaugeStyle)
        assertEquals(GaugeStyle.DIGITAL_RETRO, retroProfile.resolvedGaugeStyle)
        assertEquals(GaugeStyle.HIGH_CONTRAST_RACING, racingProfile.resolvedGaugeStyle)
        assertEquals(GaugeStyle.DIGITAL_MINIMAL, digitProfile.resolvedGaugeStyle)
        assertEquals(GaugeStyle.CLASSIC_CLUSTER, defaultProfile.resolvedGaugeStyle)
    }

    @Test
    fun gaugeStylesExposeDistinctLabelsAndDescriptions() {
        val entries = GaugeStyle.entries
        assertEquals(5, entries.size)
        assertEquals(5, entries.map { it.label }.toSet().size)
        assertTrue(entries.all { it.description.isNotBlank() })
    }
}
