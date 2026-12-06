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
public val trading_icon: ImageVector
  get() {
    if (_trading_icon != null) {
      return _trading_icon!!
    }
    _trading_icon =
      ImageVector.Builder(
          name = "trading_icon",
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
            moveTo(8f, 20f)
            lineTo(6.6f, 18.58f)
            lineTo(9.18f, 16f)
            horizontalLineTo(2f)
            verticalLineTo(14f)
            horizontalLineTo(9.18f)
            lineTo(6.6f, 11.43f)
            lineTo(8f, 10f)
            lineToRelative(5f, 5f)
            lineTo(8f, 20f)
            close()
            moveToRelative(8f, -6f)
            lineTo(11f, 9f)
            lineTo(16f, 4f)
            lineToRelative(1.4f, 1.43f)
            lineTo(14.83f, 8f)
            horizontalLineTo(22f)
            verticalLineToRelative(2f)
            horizontalLineTo(14.83f)
            lineToRelative(2.58f, 2.57f)
            lineTo(16f, 14f)
            close()
          }
        }
        .build()
    return _trading_icon!!
  }

private var _trading_icon: ImageVector? = null
