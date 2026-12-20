package com.dentomas.deathgoddess;

import net.minecraftforge.common.ForgeConfigSpec;

/** Common config ({@code config/deathgoddess-common.toml}); every comment is given in English and Russian. */
public final class GoddessConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.DoubleValue MAX_HEALTH;
    public static final ForgeConfigSpec.DoubleValue ARMOR;
    public static final ForgeConfigSpec.DoubleValue ARMOR_TOUGHNESS;
    public static final ForgeConfigSpec.DoubleValue DAMAGE_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue DAMAGE_CAP;
    public static final ForgeConfigSpec.DoubleValue FINAL_ACT_RESISTANCE;
    public static final ForgeConfigSpec.DoubleValue PHASE_4_RESISTANCE;
    public static final ForgeConfigSpec.DoubleValue PHASE_5_RESISTANCE;
    public static final ForgeConfigSpec.DoubleValue PHASE_4_HEALTH;
    public static final ForgeConfigSpec.DoubleValue PHASE_4_RESTORE;
    public static final ForgeConfigSpec.DoubleValue PHASE_5_HEALTH;
    public static final ForgeConfigSpec.DoubleValue SUNDERED_HEALTH;
    public static final ForgeConfigSpec.DoubleValue SUNDERED_RESISTANCE;
    public static final ForgeConfigSpec.DoubleValue SUNDERED_HEART_LOSS;
    public static final ForgeConfigSpec.BooleanValue SUNDERED_BURNS_TOTEMS;

    public static final ForgeConfigSpec.BooleanValue WATCH_ENABLED;
    public static final ForgeConfigSpec.IntValue LORDS_REQUIRED;
    public static final ForgeConfigSpec.IntValue WATCH_MIN_MINUTES;
    public static final ForgeConfigSpec.IntValue WATCH_MAX_MINUTES;
    public static final ForgeConfigSpec.IntValue CALM_SECONDS;

    public static final ForgeConfigSpec.DoubleValue TOME_CHANCE;
    public static final ForgeConfigSpec.DoubleValue RELIC_CHANCE;

    public static final ForgeConfigSpec.BooleanValue STAGE_ONLY;
    public static final ForgeConfigSpec.BooleanValue DOOR_NEEDS_DRAGON;
    public static final ForgeConfigSpec.IntValue LORDS_FOR_THE_END;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment("The Goddess of Death. For reference, the vanilla Ender Dragon has 200 health and no armour.",
                "Богиня Смерти. Для сравнения: у обычного Дракона Края 200 единиц здоровья и нет брони.")
                .push("goddess");
        MAX_HEALTH = builder.comment("Maximum health.", "Максимальное здоровье.")
                .defineInRange("maxHealth", 900.0D, 1.0D, 1024.0D);
        ARMOR = builder.comment("Armour points.", "Очки брони.")
                .defineInRange("armor", 12.0D, 0.0D, 30.0D);
        ARMOR_TOUGHNESS = builder.comment("Armour toughness.", "Твёрдость брони.")
                .defineInRange("armorToughness", 6.0D, 0.0D, 20.0D);
        DAMAGE_MULTIPLIER = builder.comment("Multiplies the damage of every one of her attacks.",
                "Множитель урона всех её атак.")
                .defineInRange("damageMultiplier", 1.5D, 0.1D, 20.0D);
        DAMAGE_CAP = builder.comment(
                "The most damage a single hit can do to her, however strong the weapon. 0 disables the cap.",
                "Наибольший урон, который она получает от одного удара, каким бы сильным ни было оружие.",
                "0 отключает ограничение.")
                .defineInRange("damageCap", 22.0D, 0.0D, 10000.0D);
        FINAL_ACT_RESISTANCE = builder.comment(
                "In her third phase, the share of every hit that she shrugs off, after the cap. 0.3 is 30%.",
                "В третьей фазе: доля каждого удара, которую она игнорирует (после ограничения). 0.3 означает 30%.")
                .defineInRange("finalActResistance", 0.3D, 0.0D, 0.95D);
                PHASE_4_RESISTANCE = builder.comment(
                "In her fourth phase (unveiled), the share of every hit that she shrugs off. 0.35 is 35%.",
                "В четвёртой фазе (без вуали): доля каждого удара, которую она игнорирует. 0.35 означает 35%.")
                .defineInRange("phase4Resistance", 0.35D, 0.0D, 0.95D);
        PHASE_5_RESISTANCE = builder.comment(
                "In her last phase (the sixth; the key keeps the name it had when it was the fifth), the share of every",
                "hit that she shrugs off. 0.5 is 50%.",
                "В последней фазе (шестой; ключ сохранил прежнее имя): доля каждого удара, которую она игнорирует.",
                "0.5 означает 50%.")
                .defineInRange("phase5Resistance", 0.5D, 0.0D, 0.95D);
        PHASE_4_HEALTH = builder.comment(
                "The share of her health at which she tears off her veil and the fourth phase begins. 0.1 is 10%.",
                "Доля здоровья, при которой она срывает вуаль и начинается четвёртая фаза. 0.1 означает 10%.")
                .defineInRange("phase4Health", 0.1D, 0.01D, 0.24D);
        PHASE_4_RESTORE = builder.comment(
                "The share of her health she is back at once the veil is off: death does not run out.",
                "Anything at or below phase4Health leaves her health as it was.",
                "Доля здоровья, до которой она восстанавливается, сорвав вуаль: смерть не иссякает.",
                "Значение не выше phase4Health оставляет здоровье как есть.")
                .defineInRange("phase4Restore", 0.4D, 0.0D, 1.0D);
        PHASE_5_HEALTH = builder.comment(
                "The share of her health at which the last phase begins (the sixth; the key keeps its old name).",
                "0.15 is 15%.",
                "Доля здоровья, при которой начинается последняя фаза (шестая; ключ сохранил прежнее имя).",
                "0.15 означает 15%.")
                .defineInRange("phase5Health", 0.15D, 0.01D, 0.9D);
        SUNDERED_HEALTH = builder.comment(
                "The share of her health at which she tears the sky open and the fifth phase, the one before the last,",
                "begins. It should lie between phase5Health and phase4Restore. 0.27 is 27%.",
                "Доля здоровья, при которой она разрывает небо и начинается пятая, предпоследняя фаза.",
                "Должна лежать между phase5Health и phase4Restore. 0.27 означает 27%.")
                .defineInRange("sunderedHealth", 0.27D, 0.01D, 0.95D);
        SUNDERED_RESISTANCE = builder.comment(
                "In that fifth phase, under the eye beyond the sky, the share of every hit of every kind that she",
                "shrugs off: the most of any of her phases. 0.65 is 65%.",
                "В пятой фазе, под взглядом ока за небом: доля каждого удара любого вида, которую она игнорирует, -",
                "наибольшая из всех фаз. 0.65 означает 65%.")
                .defineInRange("sunderedResistance", 0.65D, 0.0D, 0.95D);
        SUNDERED_HEART_LOSS = builder.comment(
                "The share of every player's hearts that she burns to stone with a snap of her fingers when the fifth",
                "phase begins. They come back when she dies, or when the player leaves her. 0 leaves hearts alone.",
                "Доля сердец каждого игрока, которую она обращает в камень щелчком пальцев в начале пятой фазы.",
                "Сердца возвращаются с её смертью или когда игрок покидает её. 0 - сердца не трогаются.")
                .defineInRange("sunderedHeartLoss", 0.5D, 0.0D, 0.9D);
        SUNDERED_BURNS_TOTEMS = builder.comment(
                "Whether every Totem of Undying carried by any player burns away when the fifth phase begins.",
                "Сгорают ли все тотемы бессмертия у всех игроков в начале пятой фазы.")
                .define("sunderedBurnsTotems", true);
builder.pop();

        builder.comment("The eye that opens above a player once enough Lords have been killed.",
                "Which mobs count as Lords is set by the entity type tag deathgoddess:lords.",
                "Око, которое открывается над игроком, когда убито достаточно Лордов.",
                "Какие мобы считаются Лордами, задаёт тег типов сущностей deathgoddess:lords.")
                .push("watchingEye");
        WATCH_ENABLED = builder.comment("Set to false to switch the eye off entirely.",
                "Значение false полностью отключает око.")
                .define("enabled", true);
        LORDS_REQUIRED = builder.comment(
                "How many different Lords must have been killed in this world before the eye appears.",
                "Сколько разных Лордов должно быть убито в этом мире, прежде чем появится око.")
                .defineInRange("lordsRequired", 3, 0, 100);
        WATCH_MIN_MINUTES = builder.comment("Shortest time between two appearances, in minutes.",
                "Наименьшее время между двумя появлениями, в минутах.")
                .defineInRange("minMinutes", 25, 1, 10000);
        WATCH_MAX_MINUTES = builder.comment("Longest time between two appearances, in minutes.",
                "Наибольшее время между двумя появлениями, в минутах.")
                .defineInRange("maxMinutes", 70, 1, 10000);
        CALM_SECONDS = builder.comment(
                "The eye only opens above a player who has neither dealt nor taken damage for this many seconds.",
                "Око открывается только над игроком, который столько секунд не наносил и не получал урона.")
                .defineInRange("calmSeconds", 45, 0, 3600);
        builder.pop();

        builder.comment("The tomes about her.", "Тома о ней.").push("tomes");
        TOME_CHANCE = builder.comment(
                "Chance for any generated loot chest in the world to also hold one of her tomes.",
                "Шанс того, что в любом сгенерированном сундуке с добычей окажется один из её томов.")
                .defineInRange("chanceInChests", 0.05D, 0.0D, 1.0D);
        RELIC_CHANCE = builder.comment(
                "Chance for any generated loot chest in the world to also hold one of her relics",
                "(severed thread, porcelain shard, silent bell, broken music box, glass eye, scrap of the veil).",
                "Шанс того, что в любом сгенерированном сундуке с добычей окажется одна из её реликвий",
                "(обрезанная нить, осколок фарфора, немой колокольчик, сломанная шкатулка, стеклянный глаз, лоскут вуали).")
                .defineInRange("relicChanceInChests", 0.04D, 0.0D, 1.0D);
        builder.pop();

        builder.comment("Her Stage, the dimension she is fought in, and the way there.",
                "A door is a frame of bone blocks (block tag deathgoddess:veil_frame), shaped like a Nether portal frame,",
                "opened by using an Eye of Ender (item tag deathgoddess:veil_kindling) on it.",
                "Её Сцена - измерение, в котором с ней сражаются, - и путь туда.",
                "Дверь - это рама из костных блоков (тег блоков deathgoddess:veil_frame) в форме рамы портала в Незер;",
                "её открывают, применив к ней Око Эндера (тег предметов deathgoddess:veil_kindling).")
                .push("stage");
        STAGE_ONLY = builder.comment(
                "If true, the Mourning Effigy calls her only on her Stage. The spawn egg and /summon work anywhere.",
                "Если true, Траурная кукла призывает её только на её Сцене. Яйцо призыва и /summon работают везде.")
                .define("effigyOnlyOnStage", true);
        DOOR_NEEDS_DRAGON = builder.comment(
                "If true, no door to the Stage can be opened in a world whose Ender Dragon has never been killed.",
                "Если true, дверь на Сцену нельзя открыть в мире, где ещё ни разу не был убит Дракон Края.")
                .define("doorNeedsDragonKilled", true);
        LORDS_FOR_THE_END = builder.comment(
                "How many Lords must have been killed in the world before anyone can travel to the End. Every death",
                "counts, the same Lord killed again included. 0 leaves the End open. Creative players pass regardless.",
                "Сколько Лордов должно быть убито в мире, прежде чем кто-либо сможет попасть в Край. Считается каждая",
                "смерть, включая повторное убийство того же Лорда. 0 оставляет Край открытым. Игроки в творческом",
                "режиме проходят в любом случае.")
                .defineInRange("lordsForTheEnd", 6, 0, 1000);
        builder.pop();

        SPEC = builder.build();
    }

    private GoddessConfig() {
    }
}
