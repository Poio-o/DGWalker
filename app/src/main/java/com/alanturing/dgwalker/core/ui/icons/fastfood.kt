package com.alanturing.dgwalker.core.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
public val fastfood: ImageVector
  get() {
    if (_fastfood != null) {
      return _fastfood!!
    }
    _fastfood =
      ImageVector.Builder(
          name = "fastfood",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.Companion.NonZero,
          ) {
            moveTo(13.33f, 13f)
            quadToRelative(-0.8f, -1.13f, -2.11f, -1.56f)
            reflectiveQuadTo(8.5f, 11f)
            reflectiveQuadTo(5.79f, 11.44f)
            reflectiveQuadTo(3.68f, 13f)
            horizontalLineToRelative(9.65f)
            close()
            moveTo(1f, 15f)
            quadTo(1f, 12.27f, 3.28f, 10.64f)
            reflectiveQuadTo(8.5f, 9f)
            reflectiveQuadToRelative(5.23f, 1.64f)
            reflectiveQuadTo(16f, 15f)
            horizontalLineTo(1f)
            close()
            moveToRelative(0f, 4f)
            verticalLineTo(17f)
            horizontalLineTo(16f)
            verticalLineToRelative(2f)
            horizontalLineTo(1f)
            close()
            moveToRelative(17f, 4f)
            verticalLineTo(21f)
            horizontalLineToRelative(1.4f)
            lineTo(20.8f, 7f)
            horizontalLineTo(11.25f)
            lineTo(11f, 5f)
            horizontalLineToRelative(5f)
            verticalLineTo(1f)
            horizontalLineToRelative(2f)
            verticalLineTo(5f)
            horizontalLineToRelative(5f)
            lineTo(21.35f, 21.55f)
            quadToRelative(-0.07f, 0.63f, -0.55f, 1.04f)
            reflectiveQuadTo(19.7f, 23f)
            horizontalLineTo(18f)
            close()
            moveToRelative(0f, -2f)
            horizontalLineToRelative(1.4f)
            horizontalLineTo(18f)
            close()
            moveTo(2f, 23f)
            quadTo(1.58f, 23f, 1.29f, 22.71f)
            quadTo(1f, 22.43f, 1f, 22f)
            verticalLineTo(21f)
            horizontalLineTo(16f)
            verticalLineToRelative(1f)
            quadToRelative(0f, 0.43f, -0.29f, 0.71f)
            reflectiveQuadTo(15f, 23f)
            horizontalLineTo(2f)
            close()
            moveTo(8.5f, 13f)
            close()
          }
        }
        .build()
    return _fastfood!!
  }

private var _fastfood: ImageVector? = null
