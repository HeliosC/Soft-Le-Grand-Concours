package org.helios.quizlegrandconcours.model.round

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.helios.quizlegrandconcours.model.round.DeskArrangement.Arrangement.Companion.getTypeOf
import org.helios.quizlegrandconcours.model.round.DeskArrangement.Arrangement.Companion.total
import org.helios.quizlegrandconcours.model.round.DeskArrangement.Arrangement.Companion.totalDesk
import org.helios.quizlegrandconcours.util.repeatElementHorizontally
import org.helios.quizlegrandconcours.util.verticalGrid1Layer
import org.helios.quizlegrandconcours.util.verticalGrid2Layers
import org.helios.quizlegrandconcours.util.verticalGrid3Layers

data class DeskArrangement(
    val layersMaxDeskSize: Int,
    val arrangement: List<List<Arrangement>>
) {
    sealed interface Arrangement {
        val n: Int

        companion object {
            val List<Arrangement>.total
                get() = this.sumOf { it.n }

            val List<Arrangement>.totalDesk
                get() = this.filterIsInstance<Desk>().sumOf { it.n }

            fun List<Arrangement>.getTypeOf(index: Int): ElementType {
                var currentIndex = -1
                var deskIndexInLayer = -1

                for(type in this) {
                    currentIndex += type.n
                    if (type is Desk) {
                        deskIndexInLayer += type.n
                    }

                    if (currentIndex >= index) {
                        return when (type) {
                            is Desk -> ElementType.Desk(deskIndexInLayer - (currentIndex - index))
                            is Space -> ElementType.Space
                        }
                    }
                }

                return ElementType.Space
            }
        }
    }
    data class Desk(override val n: Int): Arrangement
    data class Space(override val n: Int): Arrangement

    sealed interface ElementType {
        data class Desk(val deskIndexInLayer: Int): ElementType
        object Space: ElementType
    }
}


@Composable
fun DesksLayout(
    layout: DeskArrangement,
    elementWeight: Float = 0.45f,
    offset: Float = 0.5f,
    getDesk: @Composable RowScope.(deskIndex: Int) -> Unit
) {
    val getLayerComponent: @Composable RowScope.(layerIndex: Int, layer: List<DeskArrangement.Arrangement>) -> Unit = { layerIndex, layer ->
        repeatElementHorizontally(layer.total, layout.layersMaxDeskSize) { indexInRow ->
            when (val indexInRow = layer.getTypeOf(indexInRow)) {
                is DeskArrangement.ElementType.Desk -> getDesk(
                    layout.arrangement.take(layerIndex).sumOf { it.totalDesk } + indexInRow.deskIndexInLayer
                )
                DeskArrangement.ElementType.Space -> Box(Modifier.weight(1f))
            }
        }
    }

    layout.arrangement.forEachIndexed { layerIndex, layer ->
        when (layout.arrangement.size) {
            1 -> verticalGrid1Layer {
                getLayerComponent(layerIndex, layer)
            }

            2 -> verticalGrid2Layers(layerIndex, elementWeight= elementWeight, offset = offset) {
                getLayerComponent(layerIndex, layer)
            }

            3 -> verticalGrid3Layers(layerIndex) {
                getLayerComponent(layerIndex, layer)
            }
        }
    }
}
