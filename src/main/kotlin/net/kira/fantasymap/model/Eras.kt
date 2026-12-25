package net.kira.fantasymap.model

enum class TechEra(val agrarianProductivityModifier: Float) {
    STONE_AGE(5f),
    BRONZE_AGE(20f),
    IRON_AGE(40f),
    MEDIEVAL(80f),
    INDUSTRIAL(150f),
    ELECTRIC(300f),
    MODERN(500f),
    CYBER(700f)
}

enum class MagicEra() {
    NONE, // нет магии в мире
    WILD, // Магия дикая, проявляется явлениями и аномалиями
    UNCONTROLLABLE, // Разумные существа еще не понимаю как управлять магией, но понимают некоторые ее принципы
    RESTRICTED, // Магией научились управлять, но это считается табу, карается
    ELEMENTAL, // Магия становится особым навыком. Каждый маг изучает магию сам
    INSTITUTIONAL, // Магия становится институтом: школы, университеты, коллегии магов
    ARCANE_PEAK, // Магия становится нормой в быту и почти основой цивилизации
    GOD_MAGES // Маги подобны богам
}