package com.mochyy.mochymusic.ui.component

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.ui.theme.InterFontFamily

private val WallpaperColors = listOf(
    "#000000", "#202124", "#412A2A", "#193326", "#1C2B42", "#40321D",
)

@Composable
fun BackgroundPickerSection(
    title: String,
    selection: String,
    onSelectionChange: (String) -> Unit,
) {
    val context = LocalContext.current
    fun updateSelection(next: String) {
        if (selection.startsWith("image:") && selection != next) {
            runCatching {
                context.contentResolver.releasePersistableUriPermission(
                    android.net.Uri.parse(selection.removePrefix("image:")),
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
        }
        onSelectionChange(next)
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            updateSelection("image:$uri")
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, color = Color.White, fontFamily = InterFontFamily, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WallpaperColors.forEach { hex ->
                val color = Color(android.graphics.Color.parseColor(hex))
                Box(
                    Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(color)
                        .semantics { contentDescription = hex; role = Role.Button }
                        .clickable { updateSelection("color:$hex") },
                ) {
                    if (selection == "color:$hex") {
                        Icon(painterResource(R.drawable.check), contentDescription = null, tint = Color.White, modifier = Modifier.align(Alignment.Center).size(18.dp))
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1D1D1F))
                .clickable { picker.launch(arrayOf("image/*")) }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(R.drawable.image), contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.wallpaper_choose_image), color = Color.White, fontFamily = InterFontFamily, fontSize = 14.sp)
        }
        if (selection.isNotBlank()) {
            Text(
                text = stringResource(R.string.wallpaper_reset_background),
                color = Color.White.copy(alpha = 0.68f),
                fontFamily = InterFontFamily,
                fontSize = 13.sp,
                modifier = Modifier.clickable { updateSelection("") }.padding(vertical = 4.dp),
            )
        }
    }
}

@Composable
fun SelectedWallpaperImage(selection: String, modifier: Modifier = Modifier) {
    if (selection.startsWith("image:")) {
        AsyncImage(
            model = selection.removePrefix("image:"),
            contentDescription = null,
            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
            modifier = modifier.fillMaxSize(),
        )
    }
}

fun wallpaperColor(selection: String): Color? {
    if (!selection.startsWith("color:")) return null
    return runCatching { Color(android.graphics.Color.parseColor(selection.removePrefix("color:"))) }.getOrNull()
}
