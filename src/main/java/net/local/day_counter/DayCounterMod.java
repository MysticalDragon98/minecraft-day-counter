package net.local.day_counter;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DayCounterMod implements ClientModInitializer {
    public static final String MOD_ID = "day-counter";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final long TICKS_PER_DAY = 24000L;
    private static final int TITLE_FADE_IN_TICKS = 10;
    private static final int TITLE_STAY_TICKS = 70;
    private static final int TITLE_FADE_OUT_TICKS = 20;

    private static final int DAYS_PER_MONTH = 28;
    private static final int MONTHS_PER_YEAR = 12;
    private static final int CALENDAR_SIZE = 116;
    private static final int CALENDAR_MARGIN = 8;
    private static final int CALENDAR_RADIUS = 8;
    private static final int CALENDAR_PADDING = 8;
    private static final int DAY_CELL_SIZE = 14;
    private static final int DAY_CELL_STRIDE = 16;
    private static final int BACKGROUND_COLOR = 0xD81F2430;
    private static final int BORDER_COLOR = 0xE6D7E2F0;
    private static final int HEADER_COLOR = 0xFFFFFFFF;
    private static final int DAY_COLOR = 0xFFEAF2FF;
    private static final int PAST_DAY_COLOR = 0xB3EAF2FF;
    private static final int CURRENT_DAY_FILL_COLOR = 0xFFFFD166;
    private static final int CURRENT_DAY_TEXT_COLOR = 0xFF17202A;
    private static final String[] MONTH_NAMES = {
            "January",
            "February",
            "March",
            "April",
            "May",
            "June",
            "July",
            "August",
            "September",
            "October",
            "November",
            "December"
    };

    private static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(id("controls"));

    private KeyMapping toggleCalendarKey;
    private long lastAnnouncedDay = Long.MIN_VALUE;
    private boolean wasInGame;
    private boolean calendarVisible;

    @Override
    public void onInitializeClient() {
        toggleCalendarKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.day-counter.toggle_calendar",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_C,
                KEY_CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::announceDayWhenNeeded);
        HudElementRegistry.attachElementAfter(VanillaHudElements.TITLE_AND_SUBTITLE, id("calendar"), this::renderCalendar);
        LOGGER.info("{} loaded", MOD_ID);
    }

    private void announceDayWhenNeeded(Minecraft client) {
        ClientLevel level = client.level;
        if (level == null || client.player == null) {
            wasInGame = false;
            lastAnnouncedDay = Long.MIN_VALUE;
            return;
        }

        handleCalendarToggle(client);

        long currentDay = getCurrentDay(level.getOverworldClockTime());
        if (!wasInGame || currentDay != lastAnnouncedDay) {
            showDayTitle(client, currentDay);
            wasInGame = true;
            lastAnnouncedDay = currentDay;
        }
    }

    private void handleCalendarToggle(Minecraft client) {
        if (client.screen != null) {
            return;
        }

        while (toggleCalendarKey.consumeClick()) {
            calendarVisible = !calendarVisible;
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

    private void renderCalendar(GuiGraphicsExtractor graphics, DeltaTracker ignoredTickCounter) {
        Minecraft client = Minecraft.getInstance();
        ClientLevel level = client.level;
        if (!calendarVisible || level == null || client.player == null) {
            return;
        }

        long currentDay = getCurrentDay(level.getOverworldClockTime());
        int dayOfMonth = (int) ((currentDay - 1L) % DAYS_PER_MONTH) + 1;
        int monthIndex = (int) (((currentDay - 1L) / DAYS_PER_MONTH) % MONTHS_PER_YEAR);

        renderCalendarBackground(graphics);
        renderCalendarHeader(graphics, client.font, MONTH_NAMES[monthIndex]);
        renderCalendarDays(graphics, client.font, dayOfMonth);
    }

    private static void renderCalendarBackground(GuiGraphicsExtractor graphics) {
        int x = CALENDAR_MARGIN;
        int y = CALENDAR_MARGIN;
        fillRoundedRect(graphics, x, y, CALENDAR_SIZE, CALENDAR_SIZE, CALENDAR_RADIUS, BORDER_COLOR);
        fillRoundedRect(graphics, x + 1, y + 1, CALENDAR_SIZE - 2, CALENDAR_SIZE - 2, CALENDAR_RADIUS - 1, BACKGROUND_COLOR);
    }

    private static void renderCalendarHeader(GuiGraphicsExtractor graphics, Font font, String monthName) {
        int centerX = CALENDAR_MARGIN + CALENDAR_SIZE / 2;
        int y = CALENDAR_MARGIN + CALENDAR_PADDING + 2;
        graphics.centeredText(font, monthName, centerX, y, HEADER_COLOR);
    }

    private static void renderCalendarDays(GuiGraphicsExtractor graphics, Font font, int currentDayOfMonth) {
        int gridWidth = DAY_CELL_SIZE * 7;
        int gridX = CALENDAR_MARGIN + (CALENDAR_SIZE - gridWidth) / 2;
        int gridY = CALENDAR_MARGIN + 38;

        for (int day = 1; day <= DAYS_PER_MONTH; day++) {
            int column = (day - 1) % 7;
            int row = (day - 1) / 7;
            int cellX = gridX + column * DAY_CELL_SIZE;
            int cellY = gridY + row * DAY_CELL_STRIDE;
            int centerX = cellX + DAY_CELL_SIZE / 2;

            if (day == currentDayOfMonth) {
                fillRoundedRect(graphics, cellX + 1, cellY, DAY_CELL_SIZE - 2, DAY_CELL_SIZE, 4, CURRENT_DAY_FILL_COLOR);
                drawCenteredNumber(graphics, font, day, centerX, cellY + 3, CURRENT_DAY_TEXT_COLOR);
                continue;
            }

            int color = day < currentDayOfMonth ? PAST_DAY_COLOR : DAY_COLOR;
            drawCenteredNumber(graphics, font, day, centerX, cellY + 3, color);
        }
    }

    private static void drawCenteredNumber(GuiGraphicsExtractor graphics, Font font, int value, int centerX, int y, int color) {
        String text = Integer.toString(value);
        graphics.text(font, text, centerX - font.width(text) / 2, y, color);
    }

    private static void fillRoundedRect(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int radius, int color) {
        int clampedRadius = Math.max(0, Math.min(radius, Math.min(width, height) / 2));
        if (clampedRadius == 0) {
            graphics.fill(x, y, x + width, y + height, color);
            return;
        }

        for (int row = 0; row < height; row++) {
            int inset = roundedRectInset(row, height, clampedRadius);
            graphics.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
        }
    }

    private static int roundedRectInset(int row, int height, int radius) {
        if (row >= radius && row < height - radius) {
            return 0;
        }

        int nearestEdge = row < radius ? row : height - row - 1;
        double distanceFromCenter = radius - nearestEdge - 0.5D;
        double horizontal = Math.sqrt(Math.max(0.0D, radius * radius - distanceFromCenter * distanceFromCenter));
        return Math.max(0, (int) Math.ceil(radius - horizontal));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
