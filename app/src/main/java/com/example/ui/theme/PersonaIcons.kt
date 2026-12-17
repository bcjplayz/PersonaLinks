package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object PersonaIcons {
  val OpenInNew: ImageVector by lazy {
    ImageVector.Builder(
      name = "OpenInNew",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = true
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(19.0f, 19.0f)
        horizontalLineTo(5.0f)
        verticalLineTo(5.0f)
        horizontalLineToRelative(7.0f)
        verticalLineTo(3.0f)
        horizontalLineTo(5.0f)
        curveToRelative(-1.11f, 0f, -2.0f, 0.9f, -2.0f, 2f)
        verticalLineToRelative(14.0f)
        curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
        horizontalLineToRelative(14.0f)
        curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
        verticalLineToRelative(-7.0f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(7.0f)
        close()
        moveTo(14.0f, 3.0f)
        verticalLineToRelative(2f)
        horizontalLineToRelative(3.59f)
        lineToRelative(-9.83f, 9.83f)
        lineToRelative(1.41f, 1.41f)
        lineTo(19.0f, 6.41f)
        verticalLineTo(10.0f)
        horizontalLineToRelative(2f)
        verticalLineTo(3.0f)
        horizontalLineToRelative(-7.0f)
        close()
      }
    }.build()
  }

  val VolumeUp: ImageVector by lazy {
    ImageVector.Builder(
      name = "VolumeUp",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = true
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(3.0f, 9.0f)
        verticalLineToRelative(6.0f)
        horizontalLineToRelative(4.0f)
        lineToRelative(5.0f, 5.0f)
        lineTo(12.0f, 4.0f)
        lineTo(7.0f, 9.0f)
        lineTo(3.0f, 9.0f)
        close()
        moveTo(16.5f, 12.0f)
        curveToRelative(0f, -1.77f, -1.02f, -3.29f, -2.5f, -4.03f)
        verticalLineToRelative(8.05f)
        curveToRelative(1.48f, -0.73f, 2.5f, -2.25f, 2.5f, -4.02f)
        close()
        moveTo(14.0f, 3.23f)
        verticalLineToRelative(2.06f)
        curveToRelative(2.89f, 0.86f, 5.0f, 3.54f, 5.0f, 6.71f)
        reflectiveCurveToRelative(-2.11f, 5.85f, -5.0f, 6.71f)
        verticalLineToRelative(2.06f)
        curveToRelative(4.01f, -0.91f, 7.0f, -4.49f, 7.0f, -8.77f)
        reflectiveCurveToRelative(-2.99f, -7.86f, -7.0f, -8.77f)
        close()
      }
    }.build()
  }

  val AudioFile: ImageVector by lazy {
    ImageVector.Builder(
      name = "AudioFile",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(14.0f, 2f)
        horizontalLineTo(6.0f)
        curveTo(4.9f, 2f, 4.01f, 2.9f, 4.01f, 4.0f)
        lineTo(4.0f, 20.0f)
        curveToRelative(0f, 1.1f, 0.89f, 2f, 1.99f, 2f)
        horizontalLineTo(18.0f)
        curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
        verticalLineTo(8.0f)
        lineTo(14.0f, 2f)
        close()
        moveTo(16.0f, 13.0f)
        horizontalLineToRelative(-3.0f)
        verticalLineToRelative(3.75f)
        curveToRelative(0f, 1.24f, -1.01f, 2.25f, -2.25f, 2.25f)
        reflectiveCurveTo(8.5f, 17.99f, 8.5f, 16.75f)
        curveToRelative(0f, -1.24f, 1.01f, -2.25f, 2.25f, -2.25f)
        curveToRelative(0.46f, 0f, 0.89f, 0.14f, 1.25f, 0.38f)
        verticalLineTo(11.0f)
        horizontalLineToRelative(4.0f)
        verticalLineTo(13.0f)
        close()
        moveTo(13.0f, 9.0f)
        verticalLineTo(3.5f)
        lineTo(18.5f, 9.0f)
        horizontalLineTo(13.0f)
        close()
      }
    }.build()
  }

  val AutoAwesome: ImageVector by lazy {
    ImageVector.Builder(
      name = "AutoAwesome",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(19.0f, 9.0f)
        lineToRelative(1.25f, -2.75f)
        lineTo(23.0f, 5.0f)
        lineToRelative(-2.75f, -1.25f)
        lineTo(19.0f, 1f)
        lineToRelative(-1.25f, 2.75f)
        lineTo(15.0f, 5.0f)
        lineToRelative(2.75f, 1.25f)
        lineTo(19.0f, 9.0f)
        close()
        moveTo(11.5f, 9.5f)
        lineTo(9.0f, 4.0f)
        lineTo(6.5f, 9.5f)
        lineTo(1f, 12.0f)
        lineToRelative(5.5f, 2.5f)
        lineTo(9.0f, 20.0f)
        lineToRelative(2.5f, -5.5f)
        lineTo(17.0f, 12.0f)
        lineToRelative(-5.5f, -2.5f)
        close()
        moveTo(19.0f, 15.0f)
        lineToRelative(-1.25f, 2.75f)
        lineTo(15.0f, 19.0f)
        lineToRelative(2.75f, 1.25f)
        lineTo(19.0f, 23.0f)
        lineToRelative(1.25f, -2.75f)
        lineTo(23.0f, 19.0f)
        lineToRelative(-2.75f, -1.25f)
        lineTo(19.0f, 15.0f)
        close()
      }
    }.build()
  }

  val AutoStories: ImageVector by lazy {
    ImageVector.Builder(
      name = "AutoStories",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(19.0f, 1f)
        lineToRelative(-5.0f, 5.0f)
        verticalLineToRelative(11.0f)
        lineToRelative(5.0f, -4.5f)
        lineTo(19.0f, 1f)
        close()
        moveTo(1f, 6.0f)
        verticalLineToRelative(14.65f)
        curveToRelative(0f, 0.25f, 0.25f, 0.5f, 0.5f, 0.5f)
        curveToRelative(0.1f, 0f, 0.15f, -0.05f, 0.25f, -0.05f)
        curveTo(3.1f, 20.45f, 5.05f, 20.0f, 6.5f, 20.0f)
        curveToRelative(1.95f, 0f, 4.05f, 0.4f, 5.5f, 1.5f)
        lineTo(12.0f, 6.0f)
        curveToRelative(-1.45f, -1.1f, -3.55f, -1.5f, -5.5f, -1.5f)
        reflectiveCurveTo(2.45f, 4.9f, 1f, 6.0f)
        close()
        moveTo(23.0f, 19.5f)
        lineTo(23.0f, 6.0f)
        curveToRelative(-0.6f, -0.45f, -1.25f, -0.75f, -2.0f, -1.0f)
        verticalLineToRelative(13.5f)
        curveToRelative(-1.1f, -0.35f, -2.3f, -0.5f, -3.5f, -0.5f)
        curveToRelative(-1.7f, 0f, -4.15f, 0.65f, -5.5f, 1.5f)
        verticalLineToRelative(2f)
        curveToRelative(1.35f, -0.85f, 3.8f, -1.5f, 5.5f, -1.5f)
        curveToRelative(1.65f, 0f, 3.35f, 0.3f, 4.75f, 1.05f)
        curveToRelative(0.1f, 0.05f, 0.15f, 0.05f, 0.25f, 0.05f)
        curveToRelative(0.25f, 0f, 0.5f, -0.25f, 0.5f, -0.5f)
        verticalLineToRelative(-1.1f)
        close()
      }
    }.build()
  }

  val CalendarMonth: ImageVector by lazy {
    ImageVector.Builder(
      name = "CalendarMonth",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(19.0f, 4.0f)
        horizontalLineToRelative(-1.0f)
        verticalLineTo(2f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(2f)
        horizontalLineTo(8.0f)
        verticalLineTo(2f)
        horizontalLineTo(6.0f)
        verticalLineToRelative(2f)
        horizontalLineTo(5.0f)
        curveTo(3.89f, 4.0f, 3.01f, 4.9f, 3.01f, 6.0f)
        lineTo(3.0f, 20.0f)
        curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
        horizontalLineToRelative(14.0f)
        curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
        verticalLineTo(6.0f)
        curveTo(21.0f, 4.9f, 20.1f, 4.0f, 19.0f, 4.0f)
        close()
        moveTo(19.0f, 20.0f)
        horizontalLineTo(5.0f)
        verticalLineTo(10.0f)
        horizontalLineToRelative(14.0f)
        verticalLineTo(20.0f)
        close()
        moveTo(9.0f, 14.0f)
        horizontalLineTo(7.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineToRelative(2f)
        verticalLineTo(14.0f)
        close()
        moveTo(13.0f, 14.0f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineToRelative(2f)
        verticalLineTo(14.0f)
        close()
        moveTo(17.0f, 14.0f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineToRelative(2f)
        verticalLineTo(14.0f)
        close()
        moveTo(9.0f, 18.0f)
        horizontalLineTo(7.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineToRelative(2f)
        verticalLineTo(18.0f)
        close()
        moveTo(13.0f, 18.0f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineToRelative(2f)
        verticalLineTo(18.0f)
        close()
        moveTo(17.0f, 18.0f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineToRelative(2f)
        verticalLineTo(18.0f)
        close()
      }
    }.build()
  }

  val DeleteOutline: ImageVector by lazy {
    ImageVector.Builder(
      name = "DeleteOutline",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(6.0f, 19.0f)
        curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
        horizontalLineToRelative(8.0f)
        curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
        lineTo(18.0f, 7.0f)
        lineTo(6.0f, 7.0f)
        verticalLineToRelative(12.0f)
        close()
        moveTo(8.0f, 9.0f)
        horizontalLineToRelative(8.0f)
        verticalLineToRelative(10.0f)
        lineTo(8.0f, 19.0f)
        lineTo(8.0f, 9.0f)
        close()
        moveTo(15.5f, 4.0f)
        lineToRelative(-1.0f, -1.0f)
        horizontalLineToRelative(-5.0f)
        lineToRelative(-1.0f, 1f)
        lineTo(5.0f, 4.0f)
        verticalLineToRelative(2f)
        horizontalLineToRelative(14.0f)
        lineTo(19.0f, 4.0f)
        close()
      }
    }.build()
  }

  val Event: ImageVector by lazy {
    ImageVector.Builder(
      name = "Event",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(17.0f, 12.0f)
        horizontalLineToRelative(-5.0f)
        verticalLineToRelative(5.0f)
        horizontalLineToRelative(5.0f)
        verticalLineToRelative(-5.0f)
        close()
        moveTo(16.0f, 1f)
        verticalLineToRelative(2f)
        lineTo(8.0f, 3.0f)
        lineTo(8.0f, 1f)
        lineTo(6.0f, 1f)
        verticalLineToRelative(2f)
        lineTo(5.0f, 3.0f)
        curveToRelative(-1.11f, 0f, -1.99f, 0.9f, -1.99f, 2f)
        lineTo(3.0f, 19.0f)
        curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
        horizontalLineToRelative(14.0f)
        curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
        lineTo(21.0f, 5.0f)
        curveToRelative(0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
        horizontalLineToRelative(-1.0f)
        lineTo(18.0f, 1f)
        horizontalLineToRelative(-2.0f)
        close()
        moveTo(19.0f, 19.0f)
        lineTo(5.0f, 19.0f)
        lineTo(5.0f, 8.0f)
        horizontalLineToRelative(14.0f)
        verticalLineToRelative(11.0f)
        close()
      }
    }.build()
  }

  val GraphicEq: ImageVector by lazy {
    ImageVector.Builder(
      name = "GraphicEq",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(7.0f, 18.0f)
        horizontalLineToRelative(2f)
        lineTo(9.0f, 6.0f)
        lineTo(7.0f, 6.0f)
        verticalLineToRelative(12.0f)
        close()
        moveTo(11.0f, 22.0f)
        horizontalLineToRelative(2f)
        lineTo(13.0f, 2f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(20.0f)
        close()
        moveTo(3.0f, 14.0f)
        horizontalLineToRelative(2f)
        verticalLineToRelative(-4.0f)
        lineTo(3.0f, 10.0f)
        verticalLineToRelative(4.0f)
        close()
        moveTo(15.0f, 18.0f)
        horizontalLineToRelative(2f)
        lineTo(17.0f, 6.0f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(12.0f)
        close()
        moveTo(19.0f, 10.0f)
        verticalLineToRelative(4.0f)
        horizontalLineToRelative(2f)
        verticalLineToRelative(-4.0f)
        horizontalLineToRelative(-2.0f)
        close()
      }
    }.build()
  }

  val Group: ImageVector by lazy {
    ImageVector.Builder(
      name = "Group",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(16.0f, 11.0f)
        curveToRelative(1.66f, 0f, 2.99f, -1.34f, 2.99f, -3.0f)
        reflectiveCurveTo(17.66f, 5.0f, 16.0f, 5.0f)
        curveToRelative(-1.66f, 0f, -3.0f, 1.34f, -3.0f, 3.0f)
        reflectiveCurveToRelative(1.34f, 3.0f, 3.0f, 3.0f)
        close()
        moveTo(8.0f, 11.0f)
        curveToRelative(1.66f, 0f, 2.99f, -1.34f, 2.99f, -3.0f)
        reflectiveCurveTo(9.66f, 5.0f, 8.0f, 5.0f)
        curveTo(6.34f, 5.0f, 5.0f, 6.34f, 5.0f, 8.0f)
        reflectiveCurveToRelative(1.34f, 3.0f, 3.0f, 3.0f)
        close()
        moveTo(8.0f, 13.0f)
        curveToRelative(-2.33f, 0f, -7.0f, 1.17f, -7.0f, 3.5f)
        lineTo(1f, 19.0f)
        horizontalLineToRelative(14.0f)
        verticalLineToRelative(-2.5f)
        curveToRelative(0f, -2.33f, -4.67f, -3.5f, -7.0f, -3.5f)
        close()
        moveTo(16.0f, 13.0f)
        curveToRelative(-0.29f, 0f, -0.62f, 0.02f, -0.97f, 0.05f)
        curveToRelative(1.16f, 0.84f, 1.97f, 1.97f, 1.97f, 3.45f)
        lineTo(17.0f, 19.0f)
        horizontalLineToRelative(6.0f)
        verticalLineToRelative(-2.5f)
        curveToRelative(0f, -2.33f, -4.67f, -3.5f, -7.0f, -3.5f)
        close()
      }
    }.build()
  }

  val LibraryMusic: ImageVector by lazy {
    ImageVector.Builder(
      name = "LibraryMusic",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(20.0f, 2f)
        lineTo(8.0f, 2f)
        curveToRelative(-1.1f, 0f, -2.0f, 0.9f, -2.0f, 2f)
        verticalLineToRelative(12.0f)
        curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
        horizontalLineToRelative(12.0f)
        curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
        lineTo(22.0f, 4.0f)
        curveToRelative(0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
        close()
        moveTo(18.0f, 7.0f)
        horizontalLineToRelative(-3.0f)
        verticalLineToRelative(5.5f)
        curveToRelative(0f, 1.38f, -1.12f, 2.5f, -2.5f, 2.5f)
        reflectiveCurveTo(10.0f, 13.88f, 10.0f, 12.5f)
        reflectiveCurveToRelative(1.12f, -2.5f, 2.5f, -2.5f)
        curveToRelative(0.57f, 0f, 1.08f, 0.19f, 1.5f, 0.51f)
        lineTo(14.0f, 5.0f)
        horizontalLineToRelative(4.0f)
        verticalLineToRelative(2f)
        close()
        moveTo(4.0f, 6.0f)
        lineTo(2f, 6.0f)
        verticalLineToRelative(14.0f)
        curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
        horizontalLineToRelative(14.0f)
        verticalLineToRelative(-2.0f)
        lineTo(4.0f, 20.0f)
        lineTo(4.0f, 6.0f)
        close()
      }
    }.build()
  }

  val MusicNote: ImageVector by lazy {
    ImageVector.Builder(
      name = "MusicNote",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(12.0f, 3.0f)
        verticalLineToRelative(10.55f)
        curveToRelative(-0.59f, -0.34f, -1.27f, -0.55f, -2.0f, -0.55f)
        curveToRelative(-2.21f, 0f, -4.0f, 1.79f, -4.0f, 4.0f)
        reflectiveCurveToRelative(1.79f, 4.0f, 4.0f, 4.0f)
        reflectiveCurveToRelative(4.0f, -1.79f, 4.0f, -4.0f)
        verticalLineTo(7.0f)
        horizontalLineToRelative(4.0f)
        verticalLineTo(3.0f)
        horizontalLineToRelative(-6.0f)
        close()
      }
    }.build()
  }

  val NightsStay: ImageVector by lazy {
    ImageVector.Builder(
      name = "NightsStay",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(11.1f, 12.08f)
        curveTo(8.77f, 7.57f, 10.6f, 3.6f, 11.63f, 2.01f)
        curveTo(6.27f, 2.2f, 1.98f, 6.59f, 1.98f, 12.0f)
        curveToRelative(0f, 0.14f, 0.02f, 0.28f, 0.02f, 0.42f)
        curveTo(2.62f, 12.15f, 3.29f, 12.0f, 4.0f, 12.0f)
        curveToRelative(1.66f, 0f, 3.18f, 0.83f, 4.1f, 2.15f)
        curveTo(9.77f, 14.63f, 11.0f, 16.17f, 11.0f, 18.0f)
        curveToRelative(0f, 1.52f, -0.87f, 2.83f, -2.12f, 3.51f)
        curveToRelative(0.98f, 0.32f, 2.03f, 0.5f, 3.11f, 0.5f)
        curveToRelative(3.5f, 0f, 6.58f, -1.8f, 8.37f, -4.52f)
        curveTo(18.0f, 17.72f, 13.38f, 16.52f, 11.1f, 12.08f)
        close()
      }
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(7.0f, 16.0f)
        lineToRelative(-0.18f, 0f)
        curveTo(6.4f, 14.84f, 5.3f, 14.0f, 4.0f, 14.0f)
        curveToRelative(-1.66f, 0f, -3.0f, 1.34f, -3.0f, 3.0f)
        reflectiveCurveToRelative(1.34f, 3.0f, 3.0f, 3.0f)
        curveToRelative(0.62f, 0f, 2.49f, 0f, 3.0f, 0f)
        curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
        curveTo(9.0f, 16.9f, 8.1f, 16.0f, 7.0f, 16.0f)
        close()
      }
    }.build()
  }

  val Pause: ImageVector by lazy {
    ImageVector.Builder(
      name = "Pause",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(6.0f, 19.0f)
        horizontalLineToRelative(4.0f)
        lineTo(10.0f, 5.0f)
        lineTo(6.0f, 5.0f)
        verticalLineToRelative(14.0f)
        close()
        moveTo(14.0f, 5.0f)
        verticalLineToRelative(14.0f)
        horizontalLineToRelative(4.0f)
        lineTo(18.0f, 5.0f)
        horizontalLineToRelative(-4.0f)
        close()
      }
    }.build()
  }

  val Repeat: ImageVector by lazy {
    ImageVector.Builder(
      name = "Repeat",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(7.0f, 7.0f)
        horizontalLineToRelative(10.0f)
        verticalLineToRelative(3.0f)
        lineToRelative(4.0f, -4.0f)
        lineToRelative(-4.0f, -4.0f)
        verticalLineToRelative(3.0f)
        lineTo(5.0f, 5.0f)
        verticalLineToRelative(6.0f)
        horizontalLineToRelative(2f)
        lineTo(7.0f, 7.0f)
        close()
        moveTo(17.0f, 17.0f)
        lineTo(7.0f, 17.0f)
        verticalLineToRelative(-3.0f)
        lineToRelative(-4.0f, 4.0f)
        lineToRelative(4.0f, 4.0f)
        verticalLineToRelative(-3.0f)
        horizontalLineToRelative(12.0f)
        verticalLineToRelative(-6.0f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(4.0f)
        close()
      }
    }.build()
  }

  val RepeatOne: ImageVector by lazy {
    ImageVector.Builder(
      name = "RepeatOne",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(7.0f, 7.0f)
        horizontalLineToRelative(10.0f)
        verticalLineToRelative(3.0f)
        lineToRelative(4.0f, -4.0f)
        lineToRelative(-4.0f, -4.0f)
        verticalLineToRelative(3.0f)
        lineTo(5.0f, 5.0f)
        verticalLineToRelative(6.0f)
        horizontalLineToRelative(2f)
        lineTo(7.0f, 7.0f)
        close()
        moveTo(17.0f, 17.0f)
        lineTo(7.0f, 17.0f)
        verticalLineToRelative(-3.0f)
        lineToRelative(-4.0f, 4.0f)
        lineToRelative(4.0f, 4.0f)
        verticalLineToRelative(-3.0f)
        horizontalLineToRelative(12.0f)
        verticalLineToRelative(-6.0f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(4.0f)
        close()
        moveTo(13.0f, 15.0f)
        lineTo(13.0f, 9.0f)
        horizontalLineToRelative(-1.0f)
        lineToRelative(-2.0f, 1f)
        verticalLineToRelative(1f)
        horizontalLineToRelative(1.5f)
        verticalLineToRelative(4.0f)
        lineTo(13.0f, 15.0f)
        close()
      }
    }.build()
  }

  val Shuffle: ImageVector by lazy {
    ImageVector.Builder(
      name = "Shuffle",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(10.59f, 9.17f)
        lineTo(5.41f, 4.0f)
        lineTo(4.0f, 5.41f)
        lineToRelative(5.17f, 5.17f)
        lineToRelative(1.42f, -1.41f)
        close()
        moveTo(14.5f, 4.0f)
        lineToRelative(2.04f, 2.04f)
        lineTo(4.0f, 18.59f)
        lineTo(5.41f, 20.0f)
        lineTo(17.96f, 7.46f)
        lineTo(20.0f, 9.5f)
        lineTo(20.0f, 4.0f)
        horizontalLineToRelative(-5.5f)
        close()
        moveTo(14.83f, 13.41f)
        lineToRelative(-1.41f, 1.41f)
        lineToRelative(3.13f, 3.13f)
        lineTo(14.5f, 20.0f)
        lineTo(20.0f, 20.0f)
        verticalLineToRelative(-5.5f)
        lineToRelative(-2.04f, 2.04f)
        lineToRelative(-3.13f, -3.13f)
        close()
      }
    }.build()
  }

  val SkipNext: ImageVector by lazy {
    ImageVector.Builder(
      name = "SkipNext",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(6.0f, 18.0f)
        lineToRelative(8.5f, -6.0f)
        lineTo(6.0f, 6.0f)
        verticalLineToRelative(12.0f)
        close()
        moveTo(16.0f, 6.0f)
        verticalLineToRelative(12.0f)
        horizontalLineToRelative(2f)
        verticalLineTo(6.0f)
        horizontalLineToRelative(-2.0f)
        close()
      }
    }.build()
  }

  val SkipPrevious: ImageVector by lazy {
    ImageVector.Builder(
      name = "SkipPrevious",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(6.0f, 6.0f)
        horizontalLineToRelative(2f)
        verticalLineToRelative(12.0f)
        lineTo(6.0f, 18.0f)
        close()
        moveTo(9.5f, 12.0f)
        lineToRelative(8.5f, 6.0f)
        lineTo(18.0f, 6.0f)
        close()
      }
    }.build()
  }

  val Sync: ImageVector by lazy {
    ImageVector.Builder(
      name = "Sync",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(12.0f, 4.0f)
        lineTo(12.0f, 1f)
        lineTo(8.0f, 5.0f)
        lineToRelative(4.0f, 4.0f)
        lineTo(12.0f, 6.0f)
        curveToRelative(3.31f, 0f, 6.0f, 2.69f, 6.0f, 6.0f)
        curveToRelative(0f, 1.01f, -0.25f, 1.97f, -0.7f, 2.8f)
        lineToRelative(1.46f, 1.46f)
        curveTo(19.54f, 15.03f, 20.0f, 13.57f, 20.0f, 12.0f)
        curveToRelative(0f, -4.42f, -3.58f, -8.0f, -8.0f, -8.0f)
        close()
        moveTo(12.0f, 18.0f)
        curveToRelative(-3.31f, 0f, -6.0f, -2.69f, -6.0f, -6.0f)
        curveToRelative(0f, -1.01f, 0.25f, -1.97f, 0.7f, -2.8f)
        lineTo(5.24f, 7.74f)
        curveTo(4.46f, 8.97f, 4.0f, 10.43f, 4.0f, 12.0f)
        curveToRelative(0f, 4.42f, 3.58f, 8.0f, 8.0f, 8.0f)
        verticalLineToRelative(3.0f)
        lineToRelative(4.0f, -4.0f)
        lineToRelative(-4.0f, -4.0f)
        verticalLineToRelative(3.0f)
        close()
      }
    }.build()
  }

  val Today: ImageVector by lazy {
    ImageVector.Builder(
      name = "Today",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(19.0f, 3.0f)
        horizontalLineToRelative(-1.0f)
        lineTo(18.0f, 1f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(2f)
        lineTo(8.0f, 3.0f)
        lineTo(8.0f, 1f)
        lineTo(6.0f, 1f)
        verticalLineToRelative(2f)
        lineTo(5.0f, 3.0f)
        curveToRelative(-1.11f, 0f, -1.99f, 0.9f, -1.99f, 2f)
        lineTo(3.0f, 19.0f)
        curveToRelative(0f, 1.1f, 0.89f, 2f, 2f, 2f)
        horizontalLineToRelative(14.0f)
        curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2.0f)
        lineTo(21.0f, 5.0f)
        curveToRelative(0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
        close()
        moveTo(19.0f, 19.0f)
        lineTo(5.0f, 19.0f)
        lineTo(5.0f, 8.0f)
        horizontalLineToRelative(14.0f)
        verticalLineToRelative(11.0f)
        close()
        moveTo(7.0f, 10.0f)
        horizontalLineToRelative(5.0f)
        verticalLineToRelative(5.0f)
        lineTo(7.0f, 15.0f)
        close()
      }
    }.build()
  }

  val Tv: ImageVector by lazy {
    ImageVector.Builder(
      name = "Tv",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(21.0f, 3.0f)
        lineTo(3.0f, 3.0f)
        curveToRelative(-1.1f, 0f, -2.0f, 0.9f, -2.0f, 2f)
        verticalLineToRelative(12.0f)
        curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
        horizontalLineToRelative(5.0f)
        verticalLineToRelative(2f)
        horizontalLineToRelative(8.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineToRelative(5.0f)
        curveToRelative(1.1f, 0f, 1.99f, -0.9f, 1.99f, -2.0f)
        lineTo(23.0f, 5.0f)
        curveToRelative(0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
        close()
        moveTo(21.0f, 17.0f)
        lineTo(3.0f, 17.0f)
        lineTo(3.0f, 5.0f)
        horizontalLineToRelative(18.0f)
        verticalLineToRelative(12.0f)
        close()
      }
    }.build()
  }

  val Download: ImageVector by lazy {
    ImageVector.Builder(
      name = "Download",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(5.0f, 20.0f)
        horizontalLineToRelative(14.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineTo(5.0f)
        verticalLineToRelative(2.0f)
        close()
        moveTo(19.0f, 9.0f)
        horizontalLineToRelative(-4.0f)
        verticalLineTo(3.0f)
        horizontalLineTo(9.0f)
        verticalLineToRelative(6.0f)
        horizontalLineTo(5.0f)
        lineToRelative(7.0f, 7.0f)
        lineToRelative(7.0f, -7.0f)
        close()
      }
    }.build()
  }

  val DownloadDone: ImageVector by lazy {
    ImageVector.Builder(
      name = "DownloadDone",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(5.0f, 18.0f)
        horizontalLineToRelative(14.0f)
        verticalLineToRelative(2.0f)
        horizontalLineTo(5.0f)
        verticalLineToRelative(-2.0f)
        close()
        moveTo(9.6f, 15.3f)
        lineTo(5.0f, 10.7f)
        lineToRelative(2.0f, -1.9f)
        lineToRelative(2.6f, 2.6f)
        lineTo(17.0f, 4.0f)
        lineToRelative(2.0f, 2.0f)
        lineToRelative(-9.4f, 9.3f)
        close()
      }
    }.build()
  }

  val PlaylistAdd: ImageVector by lazy {
    ImageVector.Builder(
      name = "PlaylistAdd",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = true
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(14.0f, 10.0f)
        horizontalLineTo(3.0f)
        verticalLineToRelative(2.0f)
        horizontalLineToRelative(11.0f)
        verticalLineToRelative(-2.0f)
        close()
        moveTo(14.0f, 6.0f)
        horizontalLineTo(3.0f)
        verticalLineToRelative(2.0f)
        horizontalLineToRelative(11.0f)
        verticalLineTo(6.0f)
        close()
        moveTo(18.0f, 14.0f)
        verticalLineToRelative(-4.0f)
        horizontalLineToRelative(-2.0f)
        verticalLineToRelative(4.0f)
        horizontalLineToRelative(-4.0f)
        verticalLineToRelative(2.0f)
        horizontalLineToRelative(4.0f)
        verticalLineToRelative(4.0f)
        horizontalLineToRelative(2.0f)
        verticalLineToRelative(-4.0f)
        horizontalLineToRelative(4.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineToRelative(-4.0f)
        close()
        moveTo(3.0f, 16.0f)
        horizontalLineToRelative(7.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineTo(3.0f)
        verticalLineToRelative(2.0f)
        close()
      }
    }.build()
  }

  val QueueMusic: ImageVector by lazy {
    ImageVector.Builder(
      name = "QueueMusic",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = true
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(15.0f, 6.0f)
        horizontalLineTo(3.0f)
        verticalLineToRelative(2.0f)
        horizontalLineToRelative(12.0f)
        verticalLineTo(6.0f)
        close()
        moveTo(15.0f, 10.0f)
        horizontalLineTo(3.0f)
        verticalLineToRelative(2.0f)
        horizontalLineToRelative(12.0f)
        verticalLineTo(10.0f)
        close()
        moveTo(3.0f, 16.0f)
        horizontalLineToRelative(8.0f)
        verticalLineToRelative(-2.0f)
        horizontalLineTo(3.0f)
        verticalLineToRelative(2.0f)
        close()
        moveTo(17.0f, 6.0f)
        verticalLineToRelative(8.18f)
        curveToRelative(-0.31f, -0.11f, -0.65f, -0.18f, -1.0f, -0.18f)
        curveToRelative(-1.66f, 0f, -3.0f, 1.34f, -3.0f, 3.0f)
        reflectiveCurveToRelative(1.34f, 3.0f, 3.0f, 3.0f)
        reflectiveCurveToRelative(3.0f, -1.34f, 3.0f, -3.0f)
        verticalLineTo(8.0f)
        horizontalLineToRelative(3.0f)
        verticalLineTo(6.0f)
        horizontalLineToRelative(-5.0f)
        close()
      }
    }.build()
  }

  val Headphones: ImageVector by lazy {
    ImageVector.Builder(
      name = "Headphones",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(12.0f, 3.0f)
        curveToRelative(-4.97f, 0f, -9.0f, 4.03f, -9.0f, 9.0f)
        verticalLineToRelative(7.0f)
        curveToRelative(0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
        horizontalLineToRelative(4.0f)
        verticalLineToRelative(-8.0f)
        horizontalLineTo(5.0f)
        verticalLineToRelative(-1.0f)
        curveToRelative(0f, -3.87f, 3.13f, -7.0f, 7.0f, -7.0f)
        reflectiveCurveToRelative(7.0f, 3.13f, 7.0f, 7.0f)
        verticalLineToRelative(1.0f)
        horizontalLineToRelative(-4.0f)
        verticalLineToRelative(8.0f)
        horizontalLineToRelative(4.0f)
        curveToRelative(1.1f, 0f, 2.0f, -0.9f, 2.0f, -2.0f)
        verticalLineToRelative(-7.0f)
        curveToRelative(0f, -4.97f, -4.03f, -9.0f, -9.0f, -9.0f)
        close()
      }
    }.build()
  }

  val Edit: ImageVector by lazy {
    ImageVector.Builder(
      name = "Edit",
      defaultWidth = 24.dp,
      defaultHeight = 24.dp,
      viewportWidth = 24f,
      viewportHeight = 24f,
      autoMirror = false
    ).apply {
      path(
        fill = SolidColor(Color.Black),
        fillAlpha = 1f,
        stroke = null,
        strokeAlpha = 1f,
        strokeLineWidth = 1f,
        strokeLineCap = StrokeCap.Butt,
        strokeLineJoin = StrokeJoin.Bevel,
        strokeLineMiter = 1f,
        pathFillType = PathFillType.NonZero
      ) {
        moveTo(3.0f, 17.25f)
        verticalLineTo(21.0f)
        horizontalLineToRelative(3.75f)
        lineTo(17.81f, 9.94f)
        lineToRelative(-3.75f, -3.75f)
        lineTo(3.0f, 17.25f)
        close()
        moveTo(20.71f, 7.04f)
        curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0f, -1.41f)
        lineToRelative(-2.34f, -2.34f)
        curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0f)
        lineToRelative(-1.83f, 1.83f)
        lineToRelative(3.75f, 3.75f)
        lineToRelative(1.83f, -1.83f)
        close()
      }
    }.build()
  }

}