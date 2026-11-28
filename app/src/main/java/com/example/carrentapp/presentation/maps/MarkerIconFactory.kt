package com.example.carrentapp.presentation.maps

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.appcompat.content.res.AppCompatResources
import com.example.carrentapp.R
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.material.color.MaterialColors

class MarkerIconFactory(private val context: Context) {

    private val density = context.resources.displayMetrics.density

    private val sizePx = (56 * density).toInt()
    private val borderPx = (3 * density).toInt()

    // Размер, в который Glide должен уменьшить фото
    val photoSizePx = sizePx - 2 * borderPx

    private val whitePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }

    // BitmapDescriptorFactory можно использовать только после инициализации карты,
    // поэтому создаём лениво, уже внутри onMapReady-колбэка
    val placeholder: BitmapDescriptor by lazy { createPlaceholder() }

    fun fromPhoto(photo: Bitmap): BitmapDescriptor {
        val output = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        canvas.drawCircle(sizePx / 2f, sizePx / 2f, sizePx / 2f, whitePaint)

        val scaled = Bitmap.createScaledBitmap(photo, photoSizePx, photoSizePx, true)
        canvas.drawBitmap(scaled, borderPx.toFloat(), borderPx.toFloat(), null)

        return BitmapDescriptorFactory.fromBitmap(output)
    }

    private fun createPlaceholder(): BitmapDescriptor {
        val output = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val center = sizePx / 2f

        canvas.drawCircle(center, center, center, whitePaint)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = MaterialColors.getColor(context, androidx.appcompat.R.attr.colorPrimary, Color.DKGRAY)
        }
        canvas.drawCircle(center, center, center - borderPx, fillPaint)

        val icon = AppCompatResources.getDrawable(context, R.drawable.ic_car)!!.mutate()
        icon.setTint(Color.WHITE)
        val pad = (14 * density).toInt()
        icon.setBounds(pad, pad, sizePx - pad, sizePx - pad)
        icon.draw(canvas)

        return BitmapDescriptorFactory.fromBitmap(output)
    }
}
