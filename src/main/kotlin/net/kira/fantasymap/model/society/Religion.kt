package net.kira.fantasymap.model.society

enum class ReligionForm(val expansionModificator: Float) {
    ORGANIZED(1.5f),
    CULT(0.5f),
    LOCAL(1.25f),
    HERESY(0.75f)
}

enum class ReligionType(val magicAffinity: Float) { //упрощение для "разновидности" религий: Тип не влияет на расширение
    MONOTHEISM(0.9f),
    POLYTHEISM(0.8f),
    ANIMISM(0.6f),
    DUALISM(0.4f),
    PANTHEISM(0.9f),
    SHAMANISM(0.5f),
    ANCESTOR_WORSHIP(0.3f),
    TOTEMISM(0.3f),
    ATHEISM(0.1f),
    SPIRITUALISM(0.7f)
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