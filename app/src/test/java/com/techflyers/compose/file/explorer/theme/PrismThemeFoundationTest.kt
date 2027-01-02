package com.techflyers.compose.file.explorer.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MotionScheme
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
class PrismThemeFoundationTest {

    @Test
    fun disableSpringEffectEnabledUsesStandardMotion() {
        assertEquals(MotionScheme.standard(), prismMotionScheme(disableSpringEffect = true))
    }

    @Test
    fun disableSpringEffectDisabledUsesExpressiveMotion() {
        assertEquals(MotionScheme.expressive(), prismMotionScheme(disableSpringEffect = false))
        assertNotEquals(
            prismMotionScheme(disableSpringEffect = true),
            prismMotionScheme(disableSpringEffect = false),
        )
    }

    @Test
    fun prismShapesUseExpressiveRoundedCornerScale() {
        val density = Density(1f)
        val size = Size(200f, 200f)

        val expected = listOf(
            PrismShapes.extraSmall to 4.dp,
            PrismShapes.small to 8.dp,
            PrismShapes.medium to 16.dp,
            PrismShapes.large to 24.dp,
            PrismShapes.largeIncreased to 28.dp,
            PrismShapes.extraLarge to 32.dp,
        )

        expected.forEach { (shape, radius) ->
            val expectedPx = with(density) { radius.toPx() }
            assertEquals(expectedPx, shape.topStart.toPx(size, density), 0.01f)
            assertEquals(expectedPx, shape.topEnd.toPx(size, density), 0.01f)
            assertEquals(expectedPx, shape.bottomEnd.toPx(size, density), 0.01f)
            assertEquals(expectedPx, shape.bottomStart.toPx(size, density), 0.01f)
        }

        val radii = expected.map { (shape, _) -> shape.topStart.toPx(size, density) }
        radii.zipWithNext().forEach { (prev, next) ->
            assertTrue("Expected strictly monotonic shape scale: $prev < $next", prev < next)
        }
    }

    @Test
    fun prismTypographyUsesSystemDefaultFontAndHeavierEmphasizedWeights() {
        val pairs = listOf(
            PrismTypography.displayLarge to PrismTypography.displayLargeEmphasized,
            PrismTypography.displayMedium to PrismTypography.displayMediumEmphasized,
            PrismTypography.displaySmall to PrismTypography.displaySmallEmphasized,
            PrismTypography.headlineLarge to PrismTypography.headlineLargeEmphasized,
            PrismTypography.headlineMedium to PrismTypography.headlineMediumEmphasized,
            PrismTypography.headlineSmall to PrismTypography.headlineSmallEmphasized,
            PrismTypography.titleLarge to PrismTypography.titleLargeEmphasized,
            PrismTypography.titleMedium to PrismTypography.titleMediumEmphasized,
            PrismTypography.titleSmall to PrismTypography.titleSmallEmphasized,
            PrismTypography.bodyLarge to PrismTypography.bodyLargeEmphasized,
            PrismTypography.bodyMedium to PrismTypography.bodyMediumEmphasized,
            PrismTypography.bodySmall to PrismTypography.bodySmallEmphasized,
            PrismTypography.labelLarge to PrismTypography.labelLargeEmphasized,
            PrismTypography.labelMedium to PrismTypography.labelMediumEmphasized,
            PrismTypography.labelSmall to PrismTypography.labelSmallEmphasized,
        )

        pairs.forEach { (baseline, emphasized) ->
            assertEquals(FontFamily.Default, baseline.fontFamily)
            assertEquals(FontFamily.Default, emphasized.fontFamily)

            val baseWeight = baseline.fontWeight ?: FontWeight.Normal
            val emphasizedWeight = emphasized.fontWeight ?: FontWeight.Normal
            assertTrue(
                "Expected emphasized weight ($emphasizedWeight) > baseline weight ($baseWeight)",
                emphasizedWeight.weight > baseWeight.weight,
            )
        }
    }
}
