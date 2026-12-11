package com.barpos

import androidx.compose.material.icons.Icons
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Anchor
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Liquor
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Paragliding
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBasket
import androidx.compose.material.icons.filled.SportsBar
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WineBar
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LocalBar
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.QrCode2
import org.junit.Test
import java.io.File

/**
 * Writes the app's own Material icons as SVG path data for the clickable web preview
 * (docs/prototype), so the preview uses exactly the same icons without downloading anything.
 */
class IconExportTest {
    @Test
    fun exportIcons() {
        val icons = listOf(
            "AutoMirrored.ArrowBack" to Icons.AutoMirrored.Filled.ArrowBack,
            "AutoMirrored.ArrowForward" to Icons.AutoMirrored.Filled.ArrowForward,
            "AutoMirrored.Backspace" to Icons.AutoMirrored.Filled.Backspace,
            "AutoMirrored.Undo" to Icons.AutoMirrored.Filled.Undo,
            "Filled.Add" to Icons.Filled.Add,
            "Filled.Apps" to Icons.Filled.Apps,
            "Filled.Check" to Icons.Filled.Check,
            "Filled.CheckCircle" to Icons.Filled.CheckCircle,
            "Filled.Close" to Icons.Filled.Close,
            "Filled.Delete" to Icons.Filled.Delete,
            "Filled.DeleteSweep" to Icons.Filled.DeleteSweep,
            "Filled.Edit" to Icons.Filled.Edit,
            "Filled.FileDownload" to Icons.Filled.FileDownload,
            "Filled.Groups" to Icons.Filled.Groups,
            "Filled.History" to Icons.Filled.History,
            "Filled.Insights" to Icons.Filled.Insights,
            "Filled.LocalBar" to Icons.Filled.LocalBar,
            "Filled.Lock" to Icons.Filled.Lock,
            "Filled.Person" to Icons.Filled.Person,
            "Filled.PersonAdd" to Icons.Filled.PersonAdd,
            "Filled.PersonSearch" to Icons.Filled.PersonSearch,
            "Filled.QrCode2" to Icons.Filled.QrCode2,
            "Filled.Remove" to Icons.Filled.Remove,
            "Filled.Search" to Icons.Filled.Search,
            "Filled.ShoppingBasket" to Icons.Filled.ShoppingBasket,
            "Filled.Tune" to Icons.Filled.Tune,
            "Filled.Anchor" to Icons.Filled.Anchor,
            "Filled.Bolt" to Icons.Filled.Bolt,
            "Filled.Celebration" to Icons.Filled.Celebration,
            "Filled.Cloud" to Icons.Filled.Cloud,
            "Filled.Cookie" to Icons.Filled.Cookie,
            "Filled.Diamond" to Icons.Filled.Diamond,
            "Filled.Flight" to Icons.Filled.Flight,
            "Filled.Icecream" to Icons.Filled.Icecream,
            "Filled.Landscape" to Icons.Filled.Landscape,
            "Filled.Liquor" to Icons.Filled.Liquor,
            "Filled.LocalCafe" to Icons.Filled.LocalCafe,
            "Filled.LocalDrink" to Icons.Filled.LocalDrink,
            "Filled.LocalFireDepartment" to Icons.Filled.LocalFireDepartment,
            "Filled.LunchDining" to Icons.Filled.LunchDining,
            "Filled.NightsStay" to Icons.Filled.NightsStay,
            "Filled.Paragliding" to Icons.Filled.Paragliding,
            "Filled.RocketLaunch" to Icons.Filled.RocketLaunch,
            "Filled.SportsBar" to Icons.Filled.SportsBar,
            "Filled.Star" to Icons.Filled.Star,
            "Filled.WaterDrop" to Icons.Filled.WaterDrop,
            "Filled.WineBar" to Icons.Filled.WineBar,
            "Outlined.AcUnit" to Icons.Outlined.AcUnit,
            "Outlined.AddPhotoAlternate" to Icons.Outlined.AddPhotoAlternate,
            "Outlined.Celebration" to Icons.Outlined.Celebration,
            "Outlined.FileUpload" to Icons.Outlined.FileUpload,
            "Outlined.LightMode" to Icons.Outlined.LightMode,
            "Outlined.LocalBar" to Icons.Outlined.LocalBar,
            "Outlined.Lock" to Icons.Outlined.Lock,
            "Outlined.Palette" to Icons.Outlined.Palette,
            "Outlined.QrCode2" to Icons.Outlined.QrCode2,
        )
        val out = StringBuilder("// Generated by IconExportTest from the app's Material icons (Apache 2.0).\nwindow.ICONS = {\n")
        icons.forEach { (key, icon) ->
            val paths = mutableListOf<String>()
            collect(icon.root, paths)
            out.append("  \"").append(key).append("\": [").append(paths.joinToString(",")).append("],\n")
        }
        out.append("};\n")
        val dir = File(System.getProperty("screenshotDir") ?: "build/screenshots").parentFile.resolve("prototype")
        dir.mkdirs()
        File(dir, "icons.js").writeText(out.toString())
    }

    private fun collect(group: VectorGroup, into: MutableList<String>) {
        for (node in group) {
            when (node) {
                is VectorGroup -> collect(node, into)
                is VectorPath -> {
                    val rule = if (node.pathFillType == PathFillType.EvenOdd) "evenodd" else "nonzero"
                    into.add("{\"d\":\"" + svg(node.pathData) + "\",\"r\":\"" + rule + "\",\"a\":" + node.fillAlpha + "}")
                }
            }
        }
    }

    private fun f(v: Float): String {
        val s = "%.3f".format(java.util.Locale.ROOT, v).trimEnd('0').trimEnd('.')
        return if (s == "-0") "0" else s
    }

    private fun svg(nodes: List<PathNode>): String = nodes.joinToString(" ") { n ->
        when (n) {
            is PathNode.MoveTo -> "M${f(n.x)} ${f(n.y)}"
            is PathNode.RelativeMoveTo -> "m${f(n.dx)} ${f(n.dy)}"
            is PathNode.LineTo -> "L${f(n.x)} ${f(n.y)}"
            is PathNode.RelativeLineTo -> "l${f(n.dx)} ${f(n.dy)}"
            is PathNode.HorizontalTo -> "H${f(n.x)}"
            is PathNode.RelativeHorizontalTo -> "h${f(n.dx)}"
            is PathNode.VerticalTo -> "V${f(n.y)}"
            is PathNode.RelativeVerticalTo -> "v${f(n.dy)}"
            is PathNode.CurveTo -> "C${f(n.x1)} ${f(n.y1)} ${f(n.x2)} ${f(n.y2)} ${f(n.x3)} ${f(n.y3)}"
            is PathNode.RelativeCurveTo -> "c${f(n.dx1)} ${f(n.dy1)} ${f(n.dx2)} ${f(n.dy2)} ${f(n.dx3)} ${f(n.dy3)}"
            is PathNode.ReflectiveCurveTo -> "S${f(n.x1)} ${f(n.y1)} ${f(n.x2)} ${f(n.y2)}"
            is PathNode.RelativeReflectiveCurveTo -> "s${f(n.dx1)} ${f(n.dy1)} ${f(n.dx2)} ${f(n.dy2)}"
            is PathNode.QuadTo -> "Q${f(n.x1)} ${f(n.y1)} ${f(n.x2)} ${f(n.y2)}"
            is PathNode.RelativeQuadTo -> "q${f(n.dx1)} ${f(n.dy1)} ${f(n.dx2)} ${f(n.dy2)}"
            is PathNode.ReflectiveQuadTo -> "T${f(n.x)} ${f(n.y)}"
            is PathNode.RelativeReflectiveQuadTo -> "t${f(n.dx)} ${f(n.dy)}"
            is PathNode.ArcTo -> "A${f(n.horizontalEllipseRadius)} ${f(n.verticalEllipseRadius)} ${f(n.theta)} ${if (n.isMoreThanHalf) 1 else 0} ${if (n.isPositiveArc) 1 else 0} ${f(n.arcStartX)} ${f(n.arcStartY)}"
            is PathNode.RelativeArcTo -> "a${f(n.horizontalEllipseRadius)} ${f(n.verticalEllipseRadius)} ${f(n.theta)} ${if (n.isMoreThanHalf) 1 else 0} ${if (n.isPositiveArc) 1 else 0} ${f(n.arcStartDx)} ${f(n.arcStartDy)}"
            PathNode.Close -> "Z"
        }
    }
}
