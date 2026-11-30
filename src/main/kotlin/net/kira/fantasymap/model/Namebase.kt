package net.kira.fantasymap.model

class NameBase(
    val id: Int,
    val name: String,
    val examples: List<String>,
    val minLength: Int = 3,
    val maxLength: Int = 12
)