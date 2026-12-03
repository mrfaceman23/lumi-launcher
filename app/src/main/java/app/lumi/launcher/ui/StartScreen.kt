package app.lumi.launcher.ui

import android.content.Intent
import android.provider.AlarmClock
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceIn
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.lumi.launcher.Catalog
import app.lumi.launcher.LauncherViewModel
import app.lumi.launcher.TileDef
import app.lumi.launcher.TileKind
import app.lumi.launcher.TileSize
import app.lumi.launcher.packRows

private val Gap = 8.dp

/**
 * The start screen: one long run of tiles. Landscape slides sideways (3 rows tall);
 * portrait scrolls down (3 tiles across). Same tiles in the same order either way.
 */
@Composable
fun StartScreen(
    vm: LauncherViewModel,
    isDefaultHome: Boolean,
    onMakeDefault: () -> Unit,
    onAskPhotos: () -> Unit,
) {
    val pal = LocalPalette.current
    val tiles = vm.tiles
    // Every tile gets a running number, so the entrance swings across the screen in order.
    val order = remember(tiles) { tiles.withIndex().associate { (i, t) -> t.id to i } }
    val sizes = remember(tiles) { tiles.map { it.size.units } }
    BoxWithConstraints(
        Modifier.fillMaxSize().background(pal.background).windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val landscape = maxWidth > maxHeight
        val bannerH = if (isDefaultHome && !vm.arranging) 0.dp else 64.dp
        val banner: @Composable (Modifier) -> Unit = { mod ->
            when {
                vm.arranging -> ArrangeBanner(vm, mod)
                !isDefaultHome -> DefaultBanner(onMakeDefault, mod)
            }
        }
        if (landscape) {
            val avail = maxHeight - 24.dp - 20.dp - bannerH
            val m = ((avail - Gap * 2) / 3).coerceIn(110.dp, 250.dp)
            CompositionLocalProvider(LocalTile provides m) {
                Column(Modifier.fillMaxSize().padding(top = 24.dp, bottom = 20.dp)) {
                    banner(Modifier.padding(horizontal = 28.dp))
                    Row(
                        Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 28.dp),
                        horizontalArrangement = Arrangement.spacedBy(Gap),
                    ) {
                        for (col in packRows(sizes, 4).chunked(3)) {
                            Column(verticalArrangement = Arrangement.spacedBy(Gap)) {
                                for (row in col) TileRow(tiles, row, m, vm, order, onAskPhotos)
                            }
                        }
                        Spacer(Modifier.width(20.dp))
                    }
                }
            }
        } else {
            val side = 22.dp
            val m = ((maxWidth - side * 2 - Gap * 2) / 3).coerceIn(110.dp, 280.dp)
            CompositionLocalProvider(LocalTile provides m) {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = side, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(Gap),
                ) {
                    banner(Modifier)
                    for (row in packRows(sizes, 6)) TileRow(tiles, row, m, vm, order, onAskPhotos)
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun DefaultBanner(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        Row(
            Modifier.fillMaxWidth().height(52.dp).pressable(onClick).background(Color(0xFF0A5BB5)).padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text("Make Lumi the home screen", color = Color.White, fontFamily = Atkinson, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text("Set up", color = Color.White, fontFamily = Atkinson, fontSize = 17.sp)
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun ArrangeBanner(vm: LauncherViewModel, modifier: Modifier = Modifier) {
    Column(modifier) {
        Row(
            Modifier.fillMaxWidth().height(52.dp).background(Color(0xFF217A3A)).padding(start = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                if (vm.picked == null) "Tap the tile you want to move" else "Now tap where it should go",
                color = Color.White, fontFamily = Atkinson, fontWeight = FontWeight.Bold, fontSize = 19.sp,
            )
            Text(
                "Done", color = Color.White, fontFamily = Atkinson, fontWeight = FontWeight.Bold, fontSize = 19.sp,
                modifier = Modifier.fillMaxHeight().pressable({ vm.doneArranging() }).background(Color(0xFF175A2A))
                    .padding(horizontal = 26.dp).wrapContentHeight(),
            )
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun TileRow(
    tiles: List<TileDef>,
    indexes: List<Int>,
    m: Dp,
    vm: LauncherViewModel,
    order: Map<String, Int>,
    onAskPhotos: () -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(Gap)) {
        for (i in indexes) {
            val tile = tiles[i]
            val w = if (tile.size == TileSize.WIDE) m * 2 + Gap else m
            Box(Modifier.size(w, m).turnstile(order[tile.id] ?: 0)) {
                // Press and hold any tile (that has no hold action of its own) to arrange tiles.
                CompositionLocalProvider(LocalTileLongPress provides { vm.startArranging() }) {
                    Tile(tile, vm, onAskPhotos, Modifier.fillMaxSize())
                }
                if (vm.arranging) ArrangeCover(tile, vm)
            }
        }
    }
}

/** Sits on top of each tile in arrange mode: catches taps, marks the picked tile, dims ones it can't swap with. */
@Composable
private fun ArrangeCover(tile: TileDef, vm: LauncherViewModel) {
    val pickedTile = vm.tiles.firstOrNull { it.id == vm.picked }
    val isPicked = pickedTile?.id == tile.id
    val canGoHere = pickedTile == null || pickedTile.size == tile.size
    val pal = LocalPalette.current
    Box(
        Modifier.fillMaxSize()
            .then(if (isPicked) Modifier.border(6.dp, Color.White) else Modifier)
            .background(if (canGoHere) Color.Transparent else pal.background.copy(alpha = 0.65f))
            .clickable(remember { MutableInteractionSource() }, indication = null) {
                if (canGoHere) vm.arrangeTap(tile.id) else vm.toast("Big tiles only swap with big tiles")
            }
    )
}

@Composable
private fun Tile(tile: TileDef, vm: LauncherViewModel, onAskPhotos: () -> Unit, modifier: Modifier) {
    val color = Color(tile.color)
    when (tile.kind) {
        TileKind.CLOCK -> ClockTile(
            color, vm.weather, modifier,
            onClick = { vm.startIntent(Intent(AlarmClock.ACTION_SHOW_ALARMS), "Couldn't open the clock") },
            // Hidden door to settings, for Jordan.
            onLongClick = { vm.settingsOpen = true },
        )
        TileKind.LISTEN -> ListenTile(color, vm.listening, vm.listenSource.isSetUp, modifier) {
            vm.resolve(tile)?.let(vm::launch) ?: vm.openStore(Catalog.AUDIOBOOKSHELF)
        }
        TileKind.PHOTOS -> PhotosTile(color, vm.photos, vm.photoSource.hasPermission(), modifier) {
            when {
                !vm.photoSource.hasPermission() -> onAskPhotos()
                else -> vm.resolve(tile)?.let(vm::launch) ?: vm.toast("No photo app found")
            }
        }
        TileKind.STORAGE -> StorageTile(color, vm.spaces, modifier) {
            vm.startIntent(Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS), "Couldn't open storage settings")
        }
        TileKind.HELP -> {
            val number = vm.prefs.helpNumber
            HelpTile(
                color, vm.prefs.helpName, number.isNotBlank(), modifier,
                onTap = { vm.toast(if (number.isBlank()) "Help isn't set up yet" else "Press and hold to call for help") },
                onHold = {
                    if (number.isBlank()) vm.toast("Help isn't set up yet")
                    else vm.openUrl("https://wa.me/$number")
                },
            )
        }
        TileKind.FOLDER -> FolderTile(
            seed = tile.id.hashCode(), color = color, label = tile.label, glyph = tile.glyph!!,
            apps = vm.folderApps(tile), modifier = modifier,
        ) { vm.openFolder = tile.id }
        TileKind.MY_APPS -> FolderTile(
            seed = tile.id.hashCode(), color = color, label = tile.label, glyph = tile.glyph!!,
            apps = vm.myApps(), modifier = modifier,
        ) { vm.openFolder = tile.id }
        TileKind.REQUEST -> PlainTile(color, tile.label, "or a show", tile.glyph!!, modifier) {
            val url = vm.prefs.requestUrl
            if (url.isBlank()) vm.toast("Requests aren't set up yet") else vm.openUrl(url)
        }
        TileKind.ALL_APPS -> PlainTile(color, tile.label, "A to Z", tile.glyph!!, modifier) { vm.allAppsOpen = true }
        TileKind.APP -> {
            val app = vm.resolve(tile)
            AppTile(
                tile.label, app, modifier,
                onClick = {
                    when {
                        app != null -> vm.launch(app)
                        tile.packages.isNotEmpty() -> vm.openStore(tile.packages.first())
                        else -> vm.toast("${tile.label} isn't installed")
                    }
                },
            )
        }
    }
}
