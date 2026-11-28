package com.example.carrentapp.data.model

import com.example.carrentapp.domain.model.Car

fun CarDto.toDomain(): Car = Car(
    id = id,
    model = model,
    pricePerMinute = pricePerMinute,
    lat = lat,
    lng = lng,
    isElectric = isElectric,
    imageUrl = imageUrl
)
