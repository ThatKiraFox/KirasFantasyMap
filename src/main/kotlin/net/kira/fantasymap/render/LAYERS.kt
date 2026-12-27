package net.kira.fantasymap.render

//enum class слоев карты. Чем раньше декларирован слой - тем ниже он в приоритете (АКА. другие рисуются поверх него)
const val MAX_FILL_LAYERS = 3
enum class LAYERS_TYPE {
    FILL,
    OVERLAY
}
enum class LAYERS(val type: LAYERS_TYPE) {
    HEIGHT(LAYERS_TYPE.FILL), //Карта высот
    MOISTURE(LAYERS_TYPE.FILL), //Карта влажности. Покрывает всю карту и перекрывает тем самым все, что раньше
    BIOMES(LAYERS_TYPE.FILL), //Карта биомов. Покрывает всю карту и перекрывает тем самым все, что раньше
    POPULATION(LAYERS_TYPE.FILL),
    RACES(LAYERS_TYPE.FILL),        //Карта рас: цвет доминирующей расы клетки
    CULTURES(LAYERS_TYPE.FILL),     //Карта культур
    RELIGIONS(LAYERS_TYPE.FILL),    //Карта религий
    RESOURCES(LAYERS_TYPE.FILL),        //Заливка по самому обильному ресурсу клетки
    TECH_ERA(LAYERS_TYPE.FILL),
    MAGIC_ERA(LAYERS_TYPE.FILL),
    RESOURCE_ICONS(LAYERS_TYPE.OVERLAY),   //Иконки ресурсов (WIP, пока иконок нет, ничего не рисует)
    LAKES(LAYERS_TYPE.OVERLAY), //Озера. Рисуются поверх
    RIVERS(LAYERS_TYPE.OVERLAY), //Реки. Рисуются поверх
    CELLS(LAYERS_TYPE.OVERLAY), //Границы ячеек. Outline ячеек становится черным, чтобы можно было легко их увидеть
    CONTEXT_HINT(LAYERS_TYPE.OVERLAY), //Подсказка значения клетки при наведении на нее. Контекст подсказки: выбранный слой.
}