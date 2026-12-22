package com.dailyplazaa.pos.core.designsystem.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Crisp WhatsApp-style speech bubble with phone handset vector icon.
 */
val WhatsAppVectorIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "WhatsApp",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = SolidColor(Color.White),
            pathFillType = PathFillType.EvenOdd,
        ) {
            // Outer WhatsApp speech bubble circle with bottom-left tail
            moveTo(12.04f, 2.0f)
            curveTo(6.55f, 2.0f, 2.08f, 6.46f, 2.08f, 11.95f)
            curveTo(2.08f, 13.71f, 2.54f, 15.42f, 3.41f, 16.93f)
            lineTo(2.0f, 22.0f)
            lineTo(7.21f, 20.63f)
            curveTo(8.67f, 21.43f, 10.33f, 21.85f, 12.03f, 21.85f)
            horizontalLineTo(12.04f)
            curveTo(17.53f, 21.85f, 22.0f, 17.39f, 22.0f, 11.9f)
            curveTo(22.0f, 9.25f, 20.97f, 6.76f, 19.09f, 4.88f)
            curveTo(17.21f, 3.01f, 14.71f, 2.0f, 12.04f, 2.0f)
            close()
            // Inner cutout
            moveTo(12.04f, 20.17f)
            horizontalLineTo(12.03f)
            curveTo(10.54f, 20.17f, 9.08f, 19.77f, 7.81f, 19.02f)
            lineTo(7.51f, 18.84f)
            lineTo(4.42f, 19.65f)
            lineTo(5.24f, 16.64f)
            lineTo(5.05f, 16.33f)
            curveTo(4.22f, 15.01f, 3.78f, 13.5f, 3.78f, 11.95f)
            curveTo(3.78f, 7.4f, 7.49f, 3.69f, 12.05f, 3.69f)
            curveTo(14.26f, 3.69f, 16.34f, 4.55f, 17.9f, 6.11f)
            curveTo(19.46f, 7.68f, 20.32f, 9.75f, 20.32f, 11.96f)
            curveTo(20.31f, 16.51f, 16.6f, 20.17f, 12.04f, 20.17f)
            close()
        }
        path(fill = SolidColor(Color.White)) {
            // Classic phone handset inside bubble
            moveTo(16.57f, 13.99f)
            curveTo(16.32f, 13.86f, 15.11f, 13.27f, 14.88f, 13.19f)
            curveTo(14.66f, 13.1f, 14.49f, 13.06f, 14.33f, 13.31f)
            curveTo(14.16f, 13.56f, 13.69f, 14.12f, 13.54f, 14.28f)
            curveTo(13.4f, 14.45f, 13.25f, 14.47f, 13.0f, 14.34f)
            curveTo(12.75f, 14.22f, 11.95f, 13.95f, 11.01f, 13.11f)
            curveTo(10.27f, 12.45f, 9.78f, 11.64f, 9.63f, 11.39f)
            curveTo(9.49f, 11.14f, 9.62f, 11.01f, 9.74f, 10.89f)
            curveTo(9.85f, 10.78f, 9.99f, 10.6f, 10.11f, 10.45f)
            curveTo(10.24f, 10.31f, 10.28f, 10.2f, 10.36f, 10.04f)
            curveTo(10.44f, 9.87f, 10.4f, 9.73f, 10.34f, 9.6f)
            curveTo(10.28f, 9.48f, 9.78f, 8.26f, 9.58f, 7.77f)
            curveTo(9.38f, 7.29f, 9.17f, 7.36f, 9.02f, 7.35f)
            horizontalLineTo(8.54f)
            curveTo(8.38f, 7.35f, 8.11f, 7.41f, 7.88f, 7.66f)
            curveTo(7.65f, 7.91f, 7.01f, 8.51f, 7.01f, 9.73f)
            curveTo(7.01f, 10.95f, 7.9f, 12.13f, 8.03f, 12.29f)
            curveTo(8.15f, 12.46f, 9.78f, 14.96f, 12.27f, 16.03f)
            curveTo(12.86f, 16.29f, 13.32f, 16.44f, 13.68f, 16.56f)
            curveTo(14.28f, 16.75f, 14.82f, 16.72f, 15.25f, 16.66f)
            curveTo(15.73f, 16.59f, 16.72f, 16.06f, 16.93f, 15.48f)
            curveTo(17.13f, 14.9f, 17.13f, 14.4f, 17.07f, 14.3f)
            curveTo(17.01f, 14.19f, 16.82f, 14.11f, 16.57f, 13.99f)
            close()
        }
    }.build()
}
