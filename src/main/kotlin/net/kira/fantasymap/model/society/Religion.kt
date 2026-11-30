package net.kira.fantasymap.model.society

enum class ReligionForm(val expansionModificator: Float) {
    ORGANIZED(1.5f),
    CULT(0.5f),
    LOCAL(1.25f),
    HERESY(0.75f)
}

enum class ReligionType { //упрощение для "разновидности" религий: Тип не влияет на расширение
    MONOTHEISM,
    POLYTHEISM,
    ANIMISM,
    DUALISM,
    PANTHEISM,
    SHAMANISM,
    ANCESTOR_WORSHIP,
    TOTEMISM,
    ATHEISM,
    SPIRITUALISM
}

class Religion(
    val id: Int,
    val name: String,
    val type: ReligionType,
    val form: ReligionForm,
    val god: String, //главное божество. В случае пантеонов - "царь богов", Или основное божество, которое люди считают "добрым".
    val area: Int,
    val population: Int,
) {

}