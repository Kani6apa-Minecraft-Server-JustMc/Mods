package dev.conductivity;

import java.util.HashMap;
import java.util.Map;

public final class Descriptions {
    private static final Map<String, String> VALUES = new HashMap<>();

    static {
        VALUES.put("minecraft:stone", "Прочный каменный блок, основа большинства построек.");
        VALUES.put("minecraft:dirt", "Мягкая земля, на которой растут растения.");
        VALUES.put("minecraft:oak_log", "Дубовое бревно — универсальный строительный материал.");
        VALUES.put("minecraft:crafting_table", "Верстак для крафтов, которые не помещаются в инвентарь.");
        VALUES.put("minecraft:furnace", "Печь для плавки руды и готовки еды.");
        VALUES.put("minecraft:chest", "Контейнер для хранения предметов.");
        VALUES.put("minecraft:redstone_wire", "Классическая редстоун-пыль проводит сигнал по блокам.");
        VALUES.put("minecraft:dispenser", "Раздатчик выбрасывает или использует предметы по направлению.");
        VALUES.put("minecraft:note_block", "Нотный блок меняет высоту в зависимости от блока под ним.");
        VALUES.put("minecraft:bell", "Колокол издаёт звук и может оповещать жителей.");
        VALUES.put("minecraft:honey_block", "Блок мёда замедляет движение и делает прыжки липкими.");
        VALUES.put("minecraft:slime_block", "Слизь отталкивает сущности и смягчает падения.");
        VALUES.put("minecraft:water", "Вода переносит сущности и поддерживает водные растения.");
        VALUES.put("minecraft:lava", "Лава обжигает всё, что с ней соприкасается.");
        VALUES.put("minecraft:glass", "Стекло пропускает свет, но не защищает от падения.");
        VALUES.put("minecraft:iron_block", "Железный блок используют для построек и редстоун-схем.");
        VALUES.put("minecraft:obsidian", "Обсидиан устойчив к взрывам и нужен для порталов.");
        VALUES.put("minecraft:nether_portal", "Портал в Нижний мир.");
        VALUES.put("minecraft:end_portal", "Портал в Край.");
        VALUES.put("minecraft:zombie", "Зомби — нежить, которая атакует игроков и жителей деревень.");
        VALUES.put("minecraft:skeleton", "Скелет стреляет из лука на расстоянии.");
        VALUES.put("minecraft:creeper", "Крипер взрывается рядом с целью.");
        VALUES.put("minecraft:spider", "Паук умеет подниматься по стенам.");
        VALUES.put("minecraft:villager", "Житель деревни торгует предметами и работает по профессии.");
        VALUES.put("minecraft:cow", "Корова даёт кожу и говядину.");
        VALUES.put("minecraft:pig", "Свинья даёт свинину и может перевозить седока.");
        VALUES.put("minecraft:chicken", "Курица несёт яйца.");
        VALUES.put("minecraft:wolf", "Волк становится другом, если его угостить костью.");
        VALUES.put("minecraft:cat", "Кот отпугивает криперов.");
        VALUES.put("minecraft:enderman", "Эндермен телепортируется и не любит смотреть в глаза.");
        VALUES.put("minecraft:blaze", "Блэйз летает и стреляет огненными шарами.");
        VALUES.put("minecraft:ghast", "Гаст стреляёт огненными шарами над пропастью.");
        VALUES.put("minecraft:player", "Игрок — участник мира со своими предметами и состоянием.");
        VALUES.put("minecraft:redstone_block", "Редстоун-блок постоянно отдаёт сигнал силы 15.");
        VALUES.put("minecraft:redstone_torch", "Редстоун-факел инвертирует сигнал и зажигается без питания.");
        VALUES.put("minecraft:repeater", "Повторитель усиливает сигнал и задаёт задержку.");
        VALUES.put("minecraft:comparator", "Компаратор сравнивает сигналы и содержимое контейнеров.");
        VALUES.put("minecraft:observer", "Наблюдатель реагирует на изменение блока перед ним.");
        VALUES.put("minecraft:piston", "Поршень превращает редстоун-сигнал в движение.");
        VALUES.put("minecraft:sticky_piston", "Липкий поршень может тянуть блоки обратно.");
        VALUES.put("minecraft:dropper", "Раздатчик похож на диспенсер, но не ставит блоки.");
        VALUES.put("minecraft:hopper", "Воронка перемещает предметы между контейнерами.");
        VALUES.put("minecraft:tnt", "TNT взрывается от огня или редстоун-сигнала.");
        VALUES.put("minecraft:bookshelf", "Книжная полка усиливает действие стола зачарования.");
        VALUES.put("minecraft:ender_chest", "Эндерсундук имеет общее содержимое для всех эндерсундуков.");
        VALUES.put("minecraft:anvil", "Наковальня ремонтирует и переименовывает предметы.");
        VALUES.put("minecraft:beacon", "Маяк даёт эффекты игрокам поблизости.");
        VALUES.put("minecraft:netherrack", "Незерак — пористый камень Нижнего мира.");
        VALUES.put("minecraft:end_stone", "Камень Края образует платформы Края.");
        VALUES.put("minecraft:sand", "Песок падает, если под ним нет опоры.");
        VALUES.put("minecraft:gravel", "Гравий можно разобрать лопатой и иногда найти кремень.");
        VALUES.put("minecraft:diamond_block", "Алмазный блок используют для построек и хранения алмазов.");
        VALUES.put("minecraft:iron_golem", "Железный голем защищает жителей деревни.");
        VALUES.put("minecraft:witch", "Ведьма кидает зелья и может телепортироваться.");
        VALUES.put("minecraft:pillager", "Пиллагер атакует из лука и участвует в рейдах.");
        VALUES.put("minecraft:ender_dragon", "Эндер-дракон — босс Края.");
        VALUES.put("minecraft:wither", "Уизер — босс с тремя головами и сильными атаками.");
        VALUES.put("minecraft:slime", "Слизень делится на меньшие слизии при смерти.");
        VALUES.put("minecraft:rabbit", "Кролик прыгает и иногда оставляет кроличью лапку.");
        VALUES.put("conductivity:actformator", "Актформатор работает как раздатчик, а модули меняют его поведение.");
        VALUES.put("conductivity:glue_patch", "Клей позволяет проводить редстоун по стенам и потолку.");
        VALUES.put("conductivity:function_cell", "Ячейка функции — базовый материал для модулей.");
        VALUES.put("conductivity:glue_clot", "Сгусток клея наносит клей или превращается в эффект «Клейкий».");
        VALUES.put("conductivity:particle_analyzer", "Анализатор частиц показывает сведения о блоках и существах.");
        VALUES.put("conductivity:sound_effect_module", "Модуль заставляет Актформатор проигрывать звук предмета.");
        VALUES.put("conductivity:resistor", "Резистор поглощает сигнал соседнего редстоун-блока; два блока рядом могут вызвать перегрев и взрыв.");
        VALUES.put("conductivity:absorbed_redstone_block", "Поглощённый резистором редстоун-блок потемнел и не передаёт сигнал.");
        VALUES.put("conductivity:laboratory_spawner", "Старый спавнер бризов из заброшенной лаборатории.");
        VALUES.put("conductivity:laboratory_breeze", "Лабораторный бриз не оставляет предметов и опыта после гибели.");
        VALUES.put("conductivity:pulse_armor_trim_smithing_template", "Шаблон отделки брони «Импульс» с молниеподобным узором.");
        VALUES.put("conductivity:mechanical_sword", "Механический меч с слотом модуля; редстоун рядом ослабляет удары.");
        VALUES.put("conductivity:sword_module", "Модуль меча «Сносный» ускоряет атаки и накладывает эффект «Комбо».");
        VALUES.put("conductivity:breaker_module", "Модуль «Разрушитель легенд» заставляет актформатор ломать блок инструментом.");
        VALUES.put("conductivity:recipe_template", "Шаблон открывает рецепт нового предмета после натягивания.");
        VALUES.put("minecraft:barrel", "Бочка хранит предметы и иногда содержит находки заброшенной лаборатории.");
        VALUES.put("minecraft:calcite", "Кальцит образует ровный пол старых лабораторных комнат.");
        VALUES.put("minecraft:polished_diorite", "Полированный диорит используется в нижнем слое лабораторных стен.");
        VALUES.put("minecraft:stone_bricks", "Каменные кирпичи образуют стены заброшенной лаборатории.");
        VALUES.put("minecraft:cracked_stone_bricks", "Потрескавшиеся кирпичи придают лаборатории заброшенный вид.");
        VALUES.put("minecraft:cobweb", "Паутина напоминает о том, что лаборатория давно не использовалась.");
        VALUES.put("minecraft:vine", "Лианы постепенно зарастают заброшенные постройки.");
        VALUES.put("minecraft:brewing_stand", "Станок для варки зелий можно найти среди лабораторного декора.");
        VALUES.put("minecraft:cauldron", "Котёл используется для варки зелий и хранения жидкостей.");
        VALUES.put("minecraft:lectern", "Кафедра служит подставкой для книги.");
        VALUES.put("minecraft:chiseled_bookshelf", "Резная книжная полка хранит книги и декор.");
        VALUES.put("minecraft:quartz_block", "Кварцевый блок используется в мебели лаборатории.");
        VALUES.put("minecraft:quartz_stairs", "Кварцевая ступенька может образовывать необычную лабораторную мебель.");
        VALUES.put("minecraft:cobblestone_stairs", "Булыжная ступенька используется как простой стул в лаборатории.");
    }

    private Descriptions() {
    }

    public static String get(String id) {
        return VALUES.get(id);
    }
}
