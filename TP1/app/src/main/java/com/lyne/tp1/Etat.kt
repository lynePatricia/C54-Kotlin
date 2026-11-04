package com.lyne.tp1

import java.io.Serializable

class Etat(
    val indexChanson: Int,
    val positionMilliseconde: Long?,
    val listeChansons: ArrayList<HashMap<String, Any>>?
) : Serializable{
}