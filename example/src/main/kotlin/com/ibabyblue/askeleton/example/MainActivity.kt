package com.ibabyblue.askeleton.example

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.createBitmap
import com.ibabyblue.askeleton.ShimmerDirection
import com.ibabyblue.askeleton.SkeletonColor
import com.ibabyblue.askeleton.SkeletonConfiguration
import com.ibabyblue.askeleton.SkeletonShape
import com.ibabyblue.askeleton.compose.SkeletonAppearance
import com.ibabyblue.askeleton.compose.skeleton
import com.ibabyblue.askeleton.compose.skeletonText

/** Shows the Compose skeleton catalog. */
public class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme { Surface(modifier = Modifier.fillMaxSize()) { SkeletonCatalog() } }
        }
    }
}

@Composable
private fun SkeletonCatalog() {
    var loading by remember { mutableStateOf(true) }
    var directionIndex by remember { mutableIntStateOf(0) }
    val direction = ShimmerDirection.entries[directionIndex]
    val appearance =
        remember(direction) { SkeletonConfiguration.Default.copy(direction = direction) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("ASkeleton", style = MaterialTheme.typography.headlineMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { loading = !loading }) {
                Text(if (loading) "Show content" else "Show skeleton")
            }
        }
        Button(
            onClick = { directionIndex = (directionIndex + 1) % ShimmerDirection.entries.size }
        ) {
            Text("Direction: ${direction.name}")
        }

        ImageStylesDemo(loading = loading, direction = direction)

        SkeletonAppearance(appearance) { ComposeLab(loading) }
    }
}

@Composable
private fun ComposeLab(loading: Boolean) {
    val mask = remember { createLogoBitmap(160).asImageBitmap() }
    LabCard(title = "Jetpack Compose") {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                modifier =
                    Modifier.size(56.dp)
                        .background(
                            androidx.compose.ui.graphics.Color(0xFFE5E5E5),
                            RoundedCornerShape(28.dp),
                        )
                        .skeleton(loading, shape = SkeletonShape.Circle)
            )
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Mira Cat",
                    modifier = Modifier.width(160.dp).skeleton(loading),
                    fontSize = 18.sp,
                )
                Text(
                    text =
                        "A representative multiline biography keeps the loaded footprint stable.",
                    modifier =
                        Modifier.fillMaxWidth()
                            .height(60.dp)
                            .skeletonText(loading, lineHeight = 20.dp),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )
            }
        }
        Box(modifier = Modifier.size(80.dp).skeleton(active = loading, mask = mask))
        Text(
            text = "Local warm appearance",
            modifier =
                Modifier.fillMaxWidth()
                    .skeleton(
                        active = loading,
                        appearance =
                            SkeletonConfiguration(
                                baseColor = SkeletonColor(0.96f, 0.86f, 0.86f, 0.9f),
                                highlightColor = SkeletonColor(1f, 0.95f, 0.95f, 0.95f),
                                durationMillis = 1_000L,
                                bandWidth = 0.5f,
                                direction = ShimmerDirection.TopLeftToBottomRight,
                            ),
                    ),
        )
    }
}

@Composable
internal fun LabCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier =
            Modifier.fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        content()
    }
}

private fun createLogoBitmap(size: Int): Bitmap {
    val bitmap = createBitmap(size, size)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.BLACK }
    val path = Path()
    val center = size / 2f
    val outer = size * 0.46f
    val inner = size * 0.2f
    repeat(10) { index ->
        val angle = -Math.PI / 2 + index * Math.PI / 5
        val radius = if (index % 2 == 0) outer else inner
        val x = center + kotlin.math.cos(angle).toFloat() * radius
        val y = center + kotlin.math.sin(angle).toFloat() * radius
        if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    canvas.drawPath(path, paint)
    return bitmap
}
