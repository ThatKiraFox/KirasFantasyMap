package net.kira.fantasymap.model.society

class Group(val raceId: Int, val cultureId: Int, val religionId: Int, var population: Int)

class GroupShare(val raceId: Int, val cultureId: Int, val religionId: Int, var share: Float)