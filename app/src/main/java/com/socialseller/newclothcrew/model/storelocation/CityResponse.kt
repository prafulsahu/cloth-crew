package com.socialseller.newclothcrew.model.storelocation

data class CityResponse(
    val cityList: List<CityList>,
    val message: String,
    val popularCities: List<PopularCity>
)

data class PopularCity(
    val cityName: String,
    val storeCount: String,
    val url : String

)

data class CityList(
    val cityName : String,
    val url: String
)

