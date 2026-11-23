package com.example.carrentapp.data.model

fun CarDto.toDomain() = Car(
    id = id,
    model = model,
    pricePerMinute = pricePerMinute,
    lat = lat,
    lng = lng,
    isElectric = isElectric,
    imageUrl = imageUrl
)