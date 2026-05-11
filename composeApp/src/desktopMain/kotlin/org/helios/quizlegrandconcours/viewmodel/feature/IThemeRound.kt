package org.helios.quizlegrandconcours.viewmodel.feature

import org.helios.quizlegrandconcours.model.ITheme

interface IThemeRound {
    fun getThemes(): List<ITheme>
    fun selectTheme(id: Int)

    fun revealThemes()
    val areThemesRevealed: Boolean
}
