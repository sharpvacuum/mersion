package com.dentomas.deathgoddess.client;

import net.minecraftforge.common.ForgeConfigSpec;

/** Client config ({@code config/deathgoddess-client.toml}); every comment is given in English and Russian. */
public final class ClientConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue MUSIC;
    public static final ForgeConfigSpec.DoubleValue MUSIC_VOLUME;
    public static final ForgeConfigSpec.BooleanValue SILENCE_OTHER_MUSIC;
    public static final ForgeConfigSpec.BooleanValue WARNINGS;
    public static final ForgeConfigSpec.BooleanValue SCARLET;
    public static final ForgeConfigSpec.DoubleValue SCARLET_STRENGTH;
    public static final ForgeConfigSpec.BooleanValue HEARTBEAT;
    public static final ForgeConfigSpec.DoubleValue HEARTBEAT_VOLUME;
    public static final ForgeConfigSpec.BooleanValue SCREEN_SHAKE;
    public static final ForgeConfigSpec.BooleanValue EPILOGUE;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment("Her themes. They are part of the fight, not of the game's background music: they play",
                "whatever the Music slider is set to, and only the Master volume and the setting below turn them down.",
                "Её темы. Они часть боя, а не фоновой музыки игры: они звучат при любом положении ползунка",
                "«Музыка», и убавить их можно только общей громкостью и настройкой ниже.")
                .push("music");
        MUSIC = builder.comment("Set to false to fight her in silence.", "Значение false отключает её музыку.")
                .define("enabled", true);
        MUSIC_VOLUME = builder.comment("Volume of her themes, 0 to 1.", "Громкость её тем, от 0 до 1.")
                .defineInRange("volume", 1.0D, 0.0D, 1.0D);
        SILENCE_OTHER_MUSIC = builder.comment(
                "While a theme plays, stop the game's music, music discs and other mods' music and ambient tracks.",
                "Пока звучит тема, останавливать музыку игры, пластинки, а также музыку и фоновые треки других модов.")
                .define("silenceOtherMusic", true);
        builder.pop();

        builder.comment("The warnings that fill the screen when one of her great attacks begins.",
                "Предупреждения во весь экран в начале её великих атак.")
                .push("warnings");
        WARNINGS = builder.comment("Set to false to hide them.", "Значение false скрывает их.")
                .define("enabled", true);
        builder.pop();

        builder.comment("While she is near, the whole world is painted a little scarlet and dimmed, so that nothing",
                "around her is brighter than she is.",
                "Пока она рядом, весь мир слегка окрашивается в алый и тускнеет, чтобы ничто вокруг не было ярче неё.")
                .push("scarlet");
        SCARLET = builder.comment("Set to false to fight her in the world's own colours.",
                "Значение false оставляет миру его собственные цвета.")
                .define("enabled", true);
        SCARLET_STRENGTH = builder.comment("How strong the tint is, 0 to 1.", "Сила окраски, от 0 до 1.")
                .defineInRange("strength", 0.6D, 0.0D, 1.0D);
        builder.pop();

        builder.comment("Her Stage has no sky, only one colour behind everything, and it beats red and black like a heart.",
                "У её Сцены нет неба, только один цвет позади всего, и он бьётся красным и чёрным, как сердце.")
                .push("heartbeat");
        HEARTBEAT = builder.comment("Set to false to leave the Stage its steady colour (also for photosensitive players).",
                "Значение false оставляет Сцене ровный цвет (в том числе для светочувствительных игроков).")
                .define("enabled", true);
        HEARTBEAT_VOLUME = builder.comment("Volume of the heartbeat heard on the Stage, 0 to 1; 0 is silent.",
                "Громкость сердцебиения на Сцене, от 0 до 1; 0 отключает звук.")
                .defineInRange("volume", 0.6D, 0.0D, 1.0D);
        builder.pop();

        builder.comment("The torn sky of her fifth phase, and what follows her death.",
                "Разорванное небо её пятой фазы и то, что следует за её смертью.")
                .push("beyond");
        SCREEN_SHAKE = builder.comment(
                "Shake the screen when the hands from the sky or the piece of sky she drops land near you.",
                "Set to false to keep the picture still (also for players prone to motion sickness).",
                "Трясти экран, когда рядом падают руки с неба или сорванный ею кусок неба.",
                "Значение false оставляет картинку неподвижной (в том числе для тех, кого укачивает).")
                .define("screenShake", true);
        EPILOGUE = builder.comment(
                "Show the closing words and credits after she dies in her last phase. They can always be skipped with Esc.",
                "Показывать заключительные слова и титры после её смерти в последней фазе. Их всегда можно пропустить (Esc).")
                .define("epilogue", true);
        builder.pop();

        SPEC = builder.build();
    }

    private ClientConfig() {
    }
}
