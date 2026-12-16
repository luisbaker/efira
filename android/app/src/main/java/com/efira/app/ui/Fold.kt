package com.efira.app.ui

import android.app.Activity
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * A foldable's fold in the window (Jetpack WindowManager), in window px: the Compose root's coordinates, since the app
 * draws edge to edge. Null on a phone that doesn't fold, and on a foldable's cover screen.
 */
@Immutable
data class Fold(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
    /** The fold runs top to bottom: an unfolded Fold upright. */
    val vertical: Boolean,
    /** Folded part way (Samsung's Flex mode). */
    val halfOpened: Boolean,
    /** The fold splits the window into two areas (half opened, or a hinge with a gap). */
    val separating: Boolean,
) {
    /** Book posture: a fold top to bottom, part way. Columns stand either side of it. */
    val book get() = vertical && separating

    /** Tabletop posture: a fold across the window, part way (a Flip standing on a table). Content stays above it. */
    val tabletop get() = !vertical && halfOpened
}

/** The window's fold, if any; provided by MainActivity. */
val LocalFold = compositionLocalOf<Fold?> { null }

/** The activity window's fold as it changes. */
fun Activity.folds(): Flow<Fold?> = WindowInfoTracker.getOrCreate(this).windowLayoutInfo(this).map { info ->
    info.displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull()?.let {
        Fold(
            it.bounds.left, it.bounds.top, it.bounds.right, it.bounds.bottom,
            vertical = it.orientation == FoldingFeature.Orientation.VERTICAL,
            halfOpened = it.state == FoldingFeature.State.HALF_OPENED,
            separating = it.isSeparating,
        )
    }
}.distinctUntilChanged()
