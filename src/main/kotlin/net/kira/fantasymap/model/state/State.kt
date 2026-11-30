package net.kira.fantasymap.model.state

import net.kira.fantasymap.model.society.City
import net.kira.fantasymap.model.society.Religion

class State(
    id: Int,
    name: String,
    area: Int,
    population: Int,
    capital: City,
    stateReligions: List<Religion>,

    ) {

}