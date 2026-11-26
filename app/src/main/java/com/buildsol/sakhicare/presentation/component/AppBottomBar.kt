package com.buildsol.sakhicare.presentation.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.buildsol.sakhicare.presentation.theme.IconSize
import com.buildsol.sakhicare.presentation.theme.SakhiCareTheme
import kotlin.math.atan2
import kotlin.math.sqrt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.mutableStateOf
import kotlin.OptIn


class NotchedBarShape(
    private val cutoutRadius: Dp,
    private val cornerRadius: Dp = 24.dp,
    private val filletRadius: Dp = 12.dp   // rounding at the notch edges
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val r = with(density) { cutoutRadius.toPx() }
        val corner = with(density) { cornerRadius.toPx() }
        val f = with(density) { filletRadius.toPx() }
        val cx = size.width / 2f

        val d = sqrt(r * r + 2f * r * f)
        val theta = Math.toDegrees(atan2(f, d).toDouble()).toFloat()

        val path = Path().apply {
            moveTo(0f, corner)
            quadraticTo(0f, 0f, corner, 0f)
            lineTo(cx - d, 0f)

            arcTo(Rect(Offset(cx - d, f), f), -90f, 90f - theta, false)


            arcTo(Rect(Offset(cx, 0f), r), 180f - theta, -(180f - 2f * theta), false)

            // right fillet: from the tangent point clockwise up to its top point (270°)
            arcTo(Rect(Offset(cx + d, f), f), 180f + theta, 90f - theta, false)

            lineTo(size.width - corner, 0f)
            quadraticTo(size.width, 0f, size.width, corner)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        return Outline.Generic(path)
    }
}

data class NavItem(val label: String, val selectedIcon: ImageVector, val icon: ImageVector, val tooltip: String? = null)

// top level, avoids allocating a new caret on every recomposition
private val TabTooltipCaret = TooltipCaret(
    side = TooltipSide.Bottom,
    align = TooltipCaretAlign.Center,
)

@Composable
fun FabBottomBar(
    items: List<NavItem>,
    selectedIndex: Int,
    onItemClick: (Int) -> Unit,
    onFabClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fabSize = 64.dp
    val gap = 8.dp
    val active = MaterialTheme.colorScheme.primary
    val inactive = MaterialTheme.colorScheme.onSurface
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.9f else 1f,
        animationSpec = spring(),
        label = "toggle_press",
    )
    var tooltipIndex by remember { mutableStateOf<Int?>(null) }




    Box(modifier
        .fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Row(
            modifier = Modifier
                .padding(top = fabSize / 2)
                .fillMaxWidth()
                .height(65.dp)
                .background(
                    MaterialTheme.colorScheme.surface,
                    NotchedBarShape(fabSize / 2 + gap)
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            @Composable
            fun RowScope.Item(index: Int) {
                val item = items[index]
                val color by animateColorAsState(
                    targetValue = if (index == selectedIndex) active else inactive,
                    label = "color",
                    animationSpec = tween(easing = FastOutSlowInEasing)
                )

                TooltipAnchor(
                    modifier = Modifier.weight(1f),
                    tooltip = if (tooltipIndex == index) item.tooltip?.let { TooltipUi(message = it) } else null,
                    onDismiss = { tooltipIndex = null },
                    caret = if(tooltipIndex == 3) TabTooltipCaret.copy(side = TooltipSide.Bottom , align = TooltipCaretAlign.End) else TabTooltipCaret,
                    autoDismissMillis = 2000,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (item.tooltip != null) {
                                    tooltipIndex = index          // show tooltip, don't navigate
                                } else {
                                    tooltipIndex = null
                                    onItemClick(index)            // real destination
                                }
                            },
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(if(index == selectedIndex) item.selectedIcon else item.icon, contentDescription = item.label, tint = color)
                        Text(item.label, fontSize = 11.sp, color = color)
                    }
                }
            }
            Item(0); Item(1)
            Spacer(Modifier.weight(1f))
            Item(2); Item(3)
        }

        Box(
            modifier = Modifier
                .size(fabSize)

                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onFabClick
                )
                .graphicsLayer{
                    scaleX = scale
                    scaleY = scale
                }
                .background(active,CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Add, contentDescription = "Log", tint = MaterialTheme.colorScheme.onPrimary,modifier = Modifier.size(
                    IconSize.small))
                Text("Log", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

@Composable
@Preview
fun FabBottomBarPreview() {
  SakhiCareTheme {
        var selected by rememberSaveable { mutableIntStateOf(0) }

        Scaffold(
            modifier = Modifier.background(MaterialTheme.colorScheme.background),
            bottomBar = {

            },
            containerColor = Color.Transparent
        ) { pad ->
            val modifier = Modifier.padding(pad)/* content */

            Column(modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.secondary)) {
                Text("Hello")
                Text("World")
            }

            Box(modifier = Modifier.fillMaxSize(),contentAlignment = Alignment.BottomCenter){
                FabBottomBar(
                    items = bottomNavItems,
                    selectedIndex = selected,
                    onItemClick = { selected = it },
                    onFabClick = { /* open log screen */ }
                )
            }
        }
    }

}


@Composable
fun BottomBarWrapper(
    selectedTab : Int,
    modifier : Modifier,
    onTabSelected : (Int) -> Unit,
    onFabClick: () -> Unit,
    content : @Composable () -> Unit
){

    Surface(modifier = modifier
        .fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ){
        Column(modifier = Modifier.fillMaxSize()){
            content()
        }
        Box(modifier = Modifier.fillMaxSize(),contentAlignment = Alignment.BottomCenter){
            FabBottomBar(
                items = bottomNavItems,
                selectedIndex = selectedTab,
                onItemClick = onTabSelected,
                onFabClick = onFabClick
            )
        }
    }

}

private val bottomNavItems = listOf(
    NavItem("Home", Icons.Default.Home,Icons.Outlined.Home),
    NavItem("My cycle", Icons.Default.WaterDrop,Icons.Outlined.WaterDrop, "Coming soon"),
    NavItem("My patterns", Icons.Default.BarChart, Icons.Outlined.BarChart,"Coming soon"),
    NavItem("Get help", Icons.Filled.Favorite, Icons.Default.FavoriteBorder, "Coming soon"),
)

@Composable
fun BottomBarSpacer(modifier: Modifier = Modifier){
    Spacer(modifier.fillMaxWidth().height(60.dp))
}