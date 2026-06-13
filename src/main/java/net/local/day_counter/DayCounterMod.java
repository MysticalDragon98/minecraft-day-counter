package net.local.day_counter;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DayCounterMod implements ClientModInitializer {
    public static final String MOD_ID = "day-counter";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final long TICKS_PER_DAY = 24000L;
    private static final int TITLE_FADE_IN_TICKS = 10;
    private static final int TITLE_STAY_TICKS = 70;
    private static final int TITLE_FADE_OUT_TICKS = 20;

    private long lastAnnouncedDay = Long.MIN_VALUE;
    private boolean wasInGame;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::announceDayWhenNeeded);
        LOGGER.info("{} loaded", MOD_ID);
    }

    private void announceDayWhenNeeded(Minecraft client) {
        ClientLevel level = client.level;
        if (level == null || client.player == null) {
            wasInGame = false;
            lastAnnouncedDay = Long.MIN_VALUE;
            return;
        }

        long currentDay = getCurrentDay(level.getOverworldClockTime());
        if (!wasInGame || currentDay != lastAnnouncedDay) {
            showDayTitle(client, currentDay);
            wasInGame = true;
            lastAnnouncedDay = currentDay;
        }
    }

    private static long getCurrentDay(long dayTime) {
        return Math.max(1L, Math.floorDiv(dayTime, TICKS_PER_DAY) + 1L);
    }

    private static void showDayTitle(Minecraft client, long day) {
        client.gui.setTimes(TITLE_FADE_IN_TICKS, TITLE_STAY_TICKS, TITLE_FADE_OUT_TICKS);
        client.gui.setSubtitle(Component.empty());
        client.gui.setTitle(Component.literal("Day " + day));
    }
}
