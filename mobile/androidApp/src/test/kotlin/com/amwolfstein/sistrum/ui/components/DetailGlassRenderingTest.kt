package com.amwolfstein.sistrum.ui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.InspectableValue
import dev.chrisbanes.haze.HazeState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DetailGlassRenderingTest {
    @Test
    fun `detailGlassSource registers a Haze source and is a no-op without a state`() {
        assertEquals(Modifier, Modifier.detailGlassSource(hazeState = null))

        val properties =
            Modifier
                .detailGlassSource(hazeState = HazeState(), zIndex = 1f, key = "artist-artwork")
                .foldIn(emptyMap<String, Any?>()) { properties, element ->
                    val inspectable = element as? InspectableValue
                    inspectable?.inspectableElements.orEmpty().fold(properties) { updated, property ->
                        updated + (property.name to property.value)
                    }
                }
        assertEquals(1f, properties["zIndex"])
        assertEquals("artist-artwork", properties["key"])
        assertTrue("expected hazeSource properties, got ${properties.keys}", properties.containsKey("inputSharingOutsets"))
    }
}
