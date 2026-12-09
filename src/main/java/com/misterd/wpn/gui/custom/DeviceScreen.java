package com.misterd.wpn.gui.custom;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.blockentity.custom.BatteryBlockEntity;
import com.misterd.wpn.blockentity.custom.CoreBlockEntity;
import com.misterd.wpn.blockentity.custom.DeviceBlockEntity;
import com.misterd.wpn.network.NetworkData;
import com.misterd.wpn.network.NetworkEntry;
import com.misterd.wpn.network.NetworkStats;
import com.misterd.wpn.packet.CreateNetworkPayload;
import com.misterd.wpn.packet.UpdateNetworkPayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class DeviceScreen extends AbstractContainerScreen<DeviceMenu> {
    private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "textures/gui/device_gui.png");
    private static final Identifier WIDGETS = Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "textures/gui/widgets.png");
    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 120;
    private static final int TITLE_BAR_WIDTH = 145;
    private static final int TITLE_BAR_HEIGHT = 17;
    private static final int TITLE_TEXT_Y = 5;
    private static final int HEADER_Y = 7;
    private static final int PANEL_X = -27;
    private static final int PANEL_Y = 4;
    private static final int PANEL_U = 0;
    private static final int PANEL_V = 101;
    private static final int PANEL_WIDTH = 29;
    private static final int PANEL_EDGE = 2;
    private static final int PANEL_MIDDLE = 108;
    private static final int TAB_NETWORK = 0;
    private static final int TAB_SETTINGS = 1;
    private static final int TAB_OVERVIEW = 2;
    private static final int[] TAB_ICON_U = {20, 0, 40};
    private static final String[] TAB_KEYS = {"gui.wpn.tab.network", "gui.wpn.tab.settings", "gui.wpn.tab.overview"};
    private static final int TAB_INSET = 4;
    private static final int TAB_SIZE = 20;
    private static final int TAB_STEP = 22;
    private static final int TAB_V = 57;
    private static final int WELL_X = 7;
    private static final int WELL_Y = 18;
    private static final int WELL_WIDTH = 162;
    private static final int WELL_HEIGHT = 77;
    private static final int WELL_U = 29;
    private static final int WELL_V = 179;
    private static final int ROW_HEIGHT = 15;
    private static final int VISIBLE_ROWS = 5;
    private static final int GRAPH_LEFT = WELL_X + 1;
    private static final int GRAPH_WIDTH = 160;
    private static final int GRAPH_TOP = WELL_Y + 15;
    private static final int GRAPH_BOTTOM = WELL_Y + WELL_HEIGHT - 4;
    private static final int SAMPLE_WIDTH = GRAPH_WIDTH / NetworkStats.HISTORY;
    private static final int BUTTON_WIDTH = 64;
    private static final int BUTTON_HEIGHT = 14;
    private static final int BUTTON_V = 17;
    private static final int BUTTON_HOVER_V = 31;
    private static final int BUTTON_Y = 100;
    private static final int BUTTON_CENTER_X = 56;
    private static final int BUTTON_LEFT_X = 20;
    private static final int BUTTON_RIGHT_X = 92;
    private static final int SMALL_SIZE = 12;
    private static final int PLUS_U = 0;
    private static final int MINUS_U = 12;
    private static final int SMALL_V = 45;
    private static final int STEPPER_LEFT = 8;
    private static final int STEPPER_RIGHT = 156;
    private static final int STEPPER_FIELD_X = STEPPER_LEFT + SMALL_SIZE + 2;
    private static final int STEPPER_FIELD_WIDTH = 132;
    private static final int STEPPER_FIELD_U = 29;
    private static final int STEPPER_FIELD_V = 153;
    private static final int CONTENT_RIGHT = STEPPER_RIGHT + SMALL_SIZE;
    private static final int PRIORITY_Y = 19;
    private static final int LIMIT_Y = 49;
    private static final int STORED_LABEL_Y = 38;
    private static final int BAR_X = STEPPER_LEFT;
    private static final int BAR_Y = 50;
    private static final int OVERVIEW_BAR_Y = 101;
    private static final int BAR_WIDTH = 160;
    private static final int BAR_HEIGHT = 8;
    private static final int BAR_V = 77;
    private static final int BAR_FILL_V = 85;
    private static final int STORED_AMOUNT_Y = 61;
    private static final int INFO_Y = 80;
    private static final int LABEL_OFFSET = 11;
    private static final int NAME_X = 8;
    private static final int NAME_Y = 19;
    private static final int NAME_WIDTH = 160;
    private static final int NAME_HEIGHT = 14;
    private static final int NAME_U = 29;
    private static final int NAME_V = 165;
    private static final int SWATCH_X = 11;
    private static final int SWATCH_Y = 52;
    private static final int SWATCH_SIZE = 14;
    private static final int SWATCH_STEP = 20;
    private static final int SWATCH_COLUMNS = 8;
    private static final int[] PRESETS = {
            0xE53935, 0xFB8C00, 0xFDD835, 0x7CB342, 0x43A047, 0x26A69A, 0x00ACC1, 0x1E88E5,
            0x3949AB, 0x8E24AA, 0xAB47BC, 0xD81B60, 0xFF7043, 0x6D4C41, 0x90A4AE, 0xF5F5F5};
    private static final long[] SCALE_STEPS = {1, 2, 5, 10};
    private static final String[] UNITS = {"k", "M", "G", "T", "P"};
    private static final int TEXT = 0xFFECE2CE;
    private static final int DIM = 0xFF968C7D;
    private static final int DANGER = 0xFFE0605A;
    private static final int SWATCH_GAP = 0xFF1E1C1B;
    private static final int ROW_SELECTED = 0xFF463E37;
    private static final int ROW_HOVER = 0xFF2E2A28;
    private static final int ONLINE = 0xFF6EDC6E;
    private static final int OFFLINE = 0xFFC8463C;
    private static final int GRAPH_IN = 0xFF6EDC6E;
    private static final int GRAPH_OUT = 0xFFE0794F;
    private static final int GRAPH_GRID = 0x18FFFFFF;
    private static final int GRAPH_BASE = 0x30FFFFFF;
    private static final int GRAPH_CURSOR = 0x28FFFFFF;
    private static final int TAB_DIM = 0x90000000;
    private static final int TAB_HOVER = 0x20FFFFFF;

    private @Nullable EditBox nameBox;
    private int tab = TAB_NETWORK;
    private int scroll;
    private boolean creating;
    private boolean deleteArmed;
    private String name = "";
    private int colorIndex;
    private int customColor;

    public DeviceScreen(DeviceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, GUI_WIDTH, GUI_HEIGHT);
    }

    @Override
    protected void init() {
        super.init();
        this.topPos = Math.max(TITLE_BAR_HEIGHT, (this.height - this.imageHeight + TITLE_BAR_HEIGHT) / 2);
        nameBox = new EditBox(font, leftPos + NAME_X + 4, topPos + NAME_Y + 3, NAME_WIDTH - 8, 10, Component.translatable("gui.wpn.core.name"));
        nameBox.setBordered(false);
        nameBox.setTextShadow(false);
        nameBox.setMaxLength(NetworkData.MAX_NAME_LENGTH);
        nameBox.setTextColor(TEXT);
        nameBox.setValue(name);
        nameBox.setResponder(text -> name = text);
        addRenderableWidget(nameBox);
        updateNameBox();
    }

    private boolean editingName() {
        return creating || (tab == TAB_SETTINGS && isCore() && linkedId() != -1);
    }

    private void updateNameBox() {
        if (nameBox != null) {
            boolean show = editingName();
            nameBox.visible = show;
            nameBox.setFocused(show);
        }
    }

    private boolean isCore() {
        return menu.device() instanceof CoreBlockEntity;
    }

    private boolean isBattery() {
        return menu.device() instanceof BatteryBlockEntity;
    }

    private int[] tabs() {
        return isCore() ? new int[]{TAB_NETWORK, TAB_OVERVIEW, TAB_SETTINGS} : new int[]{TAB_NETWORK, TAB_SETTINGS};
    }

    private void selectTab(int selected) {
        tab = selected;
        creating = false;
        deleteArmed = false;
        if (selected == TAB_SETTINGS && isCore()) {
            loadNetworkFields();
        }
        updateNameBox();
    }

    private void loadNetworkFields() {
        NetworkEntry entry = linkedEntry();
        if (entry == null) {
            return;
        }
        name = entry.name();
        customColor = entry.color();
        colorIndex = -1;
        for (int i = 0; i < PRESETS.length; i++) {
            if (PRESETS[i] == entry.color()) {
                colorIndex = i;
            }
        }
        if (nameBox != null) {
            nameBox.setValue(name);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        drawPanel(graphics, mouseX, mouseY);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + (imageWidth - TITLE_BAR_WIDTH) / 2, topPos - TITLE_BAR_HEIGHT, 0, 0, TITLE_BAR_WIDTH, TITLE_BAR_HEIGHT, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
        if (tab == TAB_SETTINGS) {
            if (isCore()) {
                drawCoreSettings(graphics, mouseX, mouseY);
            } else {
                drawSettings(graphics);
            }
        } else if (tab == TAB_OVERVIEW) {
            drawOverview(graphics, mouseX, mouseY);
        } else if (creating) {
            drawCreate(graphics, mouseX, mouseY);
        } else {
            drawNetworks(graphics, mouseX, mouseY);
        }
    }

    private void drawPanel(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int[] tabs = tabs();
        int x = leftPos + PANEL_X;
        int y = topPos + PANEL_Y;
        int height = TAB_INSET * 2 + tabs.length * TAB_STEP - (TAB_STEP - TAB_SIZE);
        int middle = height - PANEL_EDGE * 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, x, y, PANEL_U, PANEL_V, PANEL_WIDTH, PANEL_EDGE, 256, 256);
        for (int drawn = 0; drawn < middle; drawn += PANEL_MIDDLE) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, x, y + PANEL_EDGE + drawn, PANEL_U, PANEL_V + PANEL_EDGE, PANEL_WIDTH, Math.min(PANEL_MIDDLE, middle - drawn), 256, 256);
        }
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, x, y + PANEL_EDGE + middle, PANEL_U, PANEL_V + PANEL_EDGE + PANEL_MIDDLE, PANEL_WIDTH, PANEL_EDGE, 256, 256);
        int hovered = tabAt(mouseX, mouseY);
        for (int i = 0; i < tabs.length; i++) {
            int bx = x + TAB_INSET;
            int by = y + TAB_INSET + i * TAB_STEP;
            graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, bx, by, TAB_ICON_U[tabs[i]], TAB_V, TAB_SIZE, TAB_SIZE, 256, 256);
            if (tabs[i] != tab) {
                graphics.fill(bx, by, bx + TAB_SIZE, by + TAB_SIZE, TAB_DIM);
            }
            if (i == hovered) {
                graphics.fill(bx, by, bx + TAB_SIZE, by + TAB_SIZE, TAB_HOVER);
            }
        }
    }

    private void drawNetworks(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        boolean core = isCore();
        graphics.text(font, Component.translatable("gui.wpn.network.title"), leftPos + WELL_X + 1, topPos + HEADER_Y, DIM, false);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + WELL_X, topPos + WELL_Y, WELL_U, WELL_V, WELL_WIDTH, WELL_HEIGHT, 256, 256);
        List<NetworkEntry> networks = menu.networks();
        int linked = linkedId();
        if (networks.isEmpty()) {
            Component text = Component.translatable(core ? "gui.wpn.network.empty_core" : "gui.wpn.network.empty");
            graphics.text(font, text, leftPos + (imageWidth - font.width(text)) / 2, topPos + WELL_Y + WELL_HEIGHT / 2 - 4, DIM, false);
        }
        int hovered = rowAt(mouseX, mouseY);
        int left = leftPos + WELL_X + 1;
        int right = leftPos + WELL_X + WELL_WIDTH - 1;
        for (int i = 0; i < VISIBLE_ROWS && scroll + i < networks.size(); i++) {
            NetworkEntry entry = networks.get(scroll + i);
            int y = topPos + WELL_Y + 1 + i * ROW_HEIGHT;
            if (entry.id() == linked) {
                graphics.fill(left, y, right, y + ROW_HEIGHT, ROW_SELECTED);
            } else if (scroll + i == hovered) {
                graphics.fill(left, y, right, y + ROW_HEIGHT, ROW_HOVER);
            }
            graphics.fill(left, y, left + 3, y + ROW_HEIGHT, ARGB.opaque(entry.color()));
            String count = String.valueOf(entry.devices());
            int countX = right - 12 - font.width(count);
            String shown = font.plainSubstrByWidth(entry.name(), countX - left - 12);
            graphics.text(font, Component.literal(shown), left + 7, y + 4, TEXT, false);
            graphics.text(font, Component.literal(count), countX, y + 4, DIM, false);
            graphics.fill(right - 8, y + 5, right - 4, y + 9, entry.online() ? ONLINE : OFFLINE);
        }
        if (core) {
            drawButton(graphics, BUTTON_LEFT_X, Component.translatable("gui.wpn.core.new"), TEXT, mouseX, mouseY);
            if (linked != -1) {
                drawButton(graphics, BUTTON_RIGHT_X, Component.translatable("gui.wpn.network.unlink"), TEXT, mouseX, mouseY);
            }
        } else if (linked != -1) {
            drawButton(graphics, BUTTON_CENTER_X, Component.translatable("gui.wpn.network.unlink"), TEXT, mouseX, mouseY);
        }
    }

    private void drawCreate(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        drawNameAndColor(graphics);
        drawButton(graphics, BUTTON_LEFT_X, Component.translatable("gui.wpn.core.create"), TEXT, mouseX, mouseY);
        drawButton(graphics, BUTTON_RIGHT_X, Component.translatable("gui.wpn.core.cancel"), TEXT, mouseX, mouseY);
    }

    private void drawCoreSettings(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (linkedId() == -1) {
            drawNotice(graphics);
            return;
        }
        drawNameAndColor(graphics);
        drawButton(graphics, BUTTON_LEFT_X, Component.translatable("gui.wpn.core.save"), TEXT, mouseX, mouseY);
        Component delete = Component.translatable(deleteArmed ? "gui.wpn.core.confirm_delete" : "gui.wpn.core.delete");
        drawButton(graphics, BUTTON_RIGHT_X, delete, DANGER, mouseX, mouseY);
    }

    private void drawNameAndColor(GuiGraphicsExtractor graphics) {
        graphics.text(font, Component.translatable("gui.wpn.core.name"), leftPos + NAME_X, topPos + NAME_Y - LABEL_OFFSET, DIM, false);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + NAME_X, topPos + NAME_Y, NAME_U, NAME_V, NAME_WIDTH, NAME_HEIGHT, 256, 256);
        graphics.text(font, Component.translatable("gui.wpn.core.color"), leftPos + NAME_X, topPos + SWATCH_Y - LABEL_OFFSET - 2, DIM, false);
        for (int i = 0; i < PRESETS.length; i++) {
            int x = leftPos + SWATCH_X + (i % SWATCH_COLUMNS) * SWATCH_STEP;
            int y = topPos + SWATCH_Y + (i / SWATCH_COLUMNS) * SWATCH_STEP;
            if (i == colorIndex) {
                graphics.fill(x - 2, y - 2, x + SWATCH_SIZE + 2, y + SWATCH_SIZE + 2, TEXT);
                graphics.fill(x - 1, y - 1, x + SWATCH_SIZE + 1, y + SWATCH_SIZE + 1, SWATCH_GAP);
            }
            graphics.fill(x, y, x + SWATCH_SIZE, y + SWATCH_SIZE, ARGB.opaque(PRESETS[i]));
        }
    }

    private void drawOverview(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (linkedId() == -1) {
            drawNotice(graphics);
            return;
        }
        graphics.text(font, Component.translatable("gui.wpn.device.stored"), leftPos + WELL_X + 1, topPos + HEADER_Y, DIM, false);
        Component stored = Component.translatable("gui.wpn.energy.amount", compact(menu.energy()), compact(menu.capacity()));
        graphics.text(font, stored, leftPos + CONTENT_RIGHT - font.width(stored), topPos + HEADER_Y, TEXT, false);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + WELL_X, topPos + WELL_Y, WELL_U, WELL_V, WELL_WIDTH, WELL_HEIGHT, 256, 256);
        int left = leftPos + GRAPH_LEFT;
        int right = left + GRAPH_WIDTH;
        int top = topPos + GRAPH_TOP;
        int bottom = topPos + GRAPH_BOTTOM;
        graphics.fill(left, top, right, top + 1, GRAPH_GRID);
        graphics.fill(left, (top + bottom) / 2, right, (top + bottom) / 2 + 1, GRAPH_GRID);
        graphics.fill(left, bottom, right, bottom + 1, GRAPH_BASE);
        List<Long> input = menu.inputHistory();
        List<Long> output = menu.outputHistory();
        long scale = scale(input, output);
        int hovered = sampleAt(mouseX, mouseY);
        if (hovered >= 0) {
            int x = left + hovered * SAMPLE_WIDTH;
            graphics.fill(x, topPos + WELL_Y + 1, x + SAMPLE_WIDTH, topPos + WELL_Y + WELL_HEIGHT - 1, GRAPH_CURSOR);
        }
        plot(graphics, output, scale, GRAPH_OUT);
        plot(graphics, input, scale, GRAPH_IN);
        Component in = Component.translatable("gui.wpn.overview.in", compact(input.isEmpty() ? 0 : input.getLast()));
        Component out = Component.translatable("gui.wpn.overview.out", compact(output.isEmpty() ? 0 : output.getLast()));
        graphics.text(font, in, left + 3, topPos + WELL_Y + 4, GRAPH_IN, false);
        graphics.text(font, out, left + 3 + font.width(in) + 8, topPos + WELL_Y + 4, GRAPH_OUT, false);
        Component max = Component.translatable("gui.wpn.energy.rate", compact(scale));
        graphics.text(font, max, right - 3 - font.width(max), topPos + WELL_Y + 4, DIM, false);
        DeviceBlockEntity device = menu.device();
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + BAR_X, topPos + OVERVIEW_BAR_Y, 0, BAR_V, BAR_WIDTH, BAR_HEIGHT, 256, 256);
        int filled = menu.capacity() <= 0 ? 0 : (int) (BAR_WIDTH * menu.energy() / menu.capacity());
        if (filled > 0 && device != null) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + BAR_X, topPos + OVERVIEW_BAR_Y, 0, BAR_FILL_V, filled, BAR_HEIGHT, 256, 256, ARGB.opaque(device.getTintColor()));
        }
    }

    private void plot(GuiGraphicsExtractor graphics, List<Long> values, long scale, int color) {
        int height = GRAPH_BOTTOM - GRAPH_TOP;
        int previous = -1;
        for (int i = 0; i < values.size(); i++) {
            int x = leftPos + GRAPH_LEFT + i * SAMPLE_WIDTH;
            int y = topPos + GRAPH_BOTTOM - (int) (Math.min(values.get(i), scale) * height / scale);
            graphics.fill(x, y, x + SAMPLE_WIDTH, y + 1, color);
            if (previous != -1 && previous != y) {
                graphics.fill(x, Math.min(previous, y), x + 1, Math.max(previous, y) + 1, color);
            }
            previous = y;
        }
    }

    private void drawNotice(GuiGraphicsExtractor graphics) {
        Component text = Component.translatable("gui.wpn.core.no_network");
        graphics.text(font, text, leftPos + (imageWidth - font.width(text)) / 2, topPos + imageHeight / 2 - 4, DIM, false);
    }

    private void drawSettings(GuiGraphicsExtractor graphics) {
        DeviceBlockEntity device = menu.device();
        if (device == null) {
            return;
        }
        drawStepper(graphics, Component.translatable("gui.wpn.device.priority"), PRIORITY_Y, Component.literal(String.valueOf(device.getPriority())));
        if (device.maxLimit() > 0) {
            drawStepper(graphics, Component.translatable("gui.wpn.device.limit"), LIMIT_Y, Component.translatable("gui.wpn.energy.rate", format(device.getLimit())));
        } else if (device instanceof BatteryBlockEntity) {
            graphics.text(font, Component.translatable("gui.wpn.device.stored"), leftPos + STEPPER_LEFT, topPos + STORED_LABEL_Y, DIM, false);
            graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + BAR_X, topPos + BAR_Y, 0, BAR_V, BAR_WIDTH, BAR_HEIGHT, 256, 256);
            int filled = menu.capacity() <= 0 ? 0 : (int) (BAR_WIDTH * menu.energy() / menu.capacity());
            if (filled > 0) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + BAR_X, topPos + BAR_Y, 0, BAR_FILL_V, filled, BAR_HEIGHT, 256, 256, ARGB.opaque(device.getTintColor()));
            }
            Component stored = Component.translatable("gui.wpn.energy.amount", compact(menu.energy()), compact(menu.capacity()));
            graphics.text(font, stored, leftPos + (imageWidth - font.width(stored)) / 2, topPos + STORED_AMOUNT_Y, TEXT, false);
        }
        graphics.text(font, Component.translatable("gui.wpn.device.throughput"), leftPos + STEPPER_LEFT, topPos + INFO_Y, DIM, false);
        Component rate = Component.translatable("gui.wpn.energy.rate", format(menu.transfer()));
        graphics.text(font, rate, leftPos + CONTENT_RIGHT - font.width(rate), topPos + INFO_Y, TEXT, false);
    }

    private void drawStepper(GuiGraphicsExtractor graphics, Component label, int y, Component value) {
        graphics.text(font, label, leftPos + STEPPER_LEFT, topPos + y - LABEL_OFFSET, DIM, false);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + STEPPER_LEFT, topPos + y, MINUS_U, SMALL_V, SMALL_SIZE, SMALL_SIZE, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + STEPPER_RIGHT, topPos + y, PLUS_U, SMALL_V, SMALL_SIZE, SMALL_SIZE, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + STEPPER_FIELD_X, topPos + y, STEPPER_FIELD_U, STEPPER_FIELD_V, STEPPER_FIELD_WIDTH, SMALL_SIZE, 256, 256);
        graphics.text(font, value, leftPos + STEPPER_FIELD_X + (STEPPER_FIELD_WIDTH - font.width(value)) / 2, topPos + y + 2, TEXT, false);
    }

    private void drawButton(GuiGraphicsExtractor graphics, int x, Component label, int color, int mouseX, int mouseY) {
        boolean over = isOver(mouseX - leftPos, mouseY - topPos, x, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + x, topPos + BUTTON_Y, 0, over ? BUTTON_HOVER_V : BUTTON_V, BUTTON_WIDTH, BUTTON_HEIGHT, 256, 256);
        graphics.text(font, label, leftPos + x + (BUTTON_WIDTH - font.width(label)) / 2, topPos + BUTTON_Y + 3, color, false);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title, (imageWidth - font.width(title)) / 2, TITLE_TEXT_Y - TITLE_BAR_HEIGHT, TEXT, false);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int hovered = tabAt(mouseX, mouseY);
        if (hovered >= 0) {
            graphics.setComponentTooltipForNextFrame(font, List.of(Component.translatable(TAB_KEYS[tabs()[hovered]])), mouseX, mouseY);
            return;
        }
        double x = mouseX - leftPos;
        double y = mouseY - topPos;
        Component exact = Component.translatable("gui.wpn.energy.amount", format(menu.energy()), format(menu.capacity()));
        if (tab == TAB_SETTINGS && isBattery() && isOver(x, y, BAR_X, BAR_Y, BAR_WIDTH, BAR_HEIGHT)) {
            graphics.setComponentTooltipForNextFrame(font, List.of(exact), mouseX, mouseY);
            return;
        }
        if (tab != TAB_OVERVIEW || linkedId() == -1) {
            return;
        }
        if (isOver(x, y, BAR_X, OVERVIEW_BAR_Y, BAR_WIDTH, BAR_HEIGHT)) {
            graphics.setComponentTooltipForNextFrame(font, List.of(exact), mouseX, mouseY);
            return;
        }
        int sample = sampleAt(mouseX, mouseY);
        if (sample >= 0) {
            List<Long> input = menu.inputHistory();
            List<Long> output = menu.outputHistory();
            double seconds = (input.size() - 1 - sample) * NetworkStats.SAMPLE_TICKS / 20.0;
            graphics.setComponentTooltipForNextFrame(font, List.of(
                    Component.translatable("gui.wpn.overview.in_rate", format(input.get(sample))).withColor(GRAPH_IN),
                    Component.translatable("gui.wpn.overview.out_rate", format(output.get(sample))).withColor(GRAPH_OUT),
                    Component.translatable("gui.wpn.overview.ago", String.format("%.1f", seconds)).withColor(DIM)), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        boolean armed = deleteArmed;
        deleteArmed = false;
        if (event.button() == 0) {
            int clickedTab = tabAt(event.x(), event.y());
            if (clickedTab >= 0) {
                selectTab(tabs()[clickedTab]);
                playClick();
                return true;
            }
            double x = event.x() - leftPos;
            double y = event.y() - topPos;
            if (tab == TAB_SETTINGS) {
                if (isCore() ? clickCoreSettings(x, y, armed) : clickSettings(x, y)) {
                    return true;
                }
            } else if (tab == TAB_NETWORK) {
                if (creating ? clickCreate(x, y) : clickNetworks(event.x(), event.y(), x, y)) {
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private boolean clickNetworks(double mouseX, double mouseY, double x, double y) {
        int row = rowAt(mouseX, mouseY);
        if (row >= 0) {
            press(DeviceMenu.BUTTON_LINK + menu.networks().get(row).id());
            return true;
        }
        boolean linked = linkedId() != -1;
        if (isCore()) {
            if (isOver(x, y, BUTTON_LEFT_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
                creating = true;
                name = "";
                colorIndex = 0;
                if (nameBox != null) {
                    nameBox.setValue("");
                }
                updateNameBox();
                playClick();
                return true;
            }
            if (linked && isOver(x, y, BUTTON_RIGHT_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
                press(DeviceMenu.BUTTON_UNLINK);
                return true;
            }
        } else if (linked && isOver(x, y, BUTTON_CENTER_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
            press(DeviceMenu.BUTTON_UNLINK);
            return true;
        }
        return false;
    }

    private boolean clickCreate(double x, double y) {
        if (clickSwatch(x, y)) {
            return true;
        }
        if (isOver(x, y, BUTTON_LEFT_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
            submit();
            return true;
        }
        if (isOver(x, y, BUTTON_RIGHT_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
            creating = false;
            updateNameBox();
            playClick();
            return true;
        }
        return false;
    }

    private boolean clickCoreSettings(double x, double y, boolean armed) {
        if (linkedId() == -1) {
            return false;
        }
        if (clickSwatch(x, y)) {
            return true;
        }
        if (isOver(x, y, BUTTON_LEFT_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
            save();
            return true;
        }
        if (isOver(x, y, BUTTON_RIGHT_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
            if (armed) {
                press(DeviceMenu.BUTTON_DELETE);
                selectTab(TAB_NETWORK);
            } else {
                deleteArmed = true;
                playClick();
            }
            return true;
        }
        return false;
    }

    private boolean clickSwatch(double x, double y) {
        for (int i = 0; i < PRESETS.length; i++) {
            int sx = SWATCH_X + (i % SWATCH_COLUMNS) * SWATCH_STEP;
            int sy = SWATCH_Y + (i / SWATCH_COLUMNS) * SWATCH_STEP;
            if (isOver(x, y, sx, sy, SWATCH_SIZE, SWATCH_SIZE)) {
                colorIndex = i;
                playClick();
                return true;
            }
        }
        return false;
    }

    private boolean clickSettings(double x, double y) {
        boolean shift = minecraft != null && minecraft.hasShiftDown();
        boolean control = minecraft != null && minecraft.hasControlDown();
        if (isOver(x, y, STEPPER_LEFT, PRIORITY_Y, SMALL_SIZE, SMALL_SIZE)) {
            press(shift ? DeviceMenu.BUTTON_PRIORITY_DOWN_TEN : DeviceMenu.BUTTON_PRIORITY_DOWN);
            return true;
        }
        if (isOver(x, y, STEPPER_RIGHT, PRIORITY_Y, SMALL_SIZE, SMALL_SIZE)) {
            press(shift ? DeviceMenu.BUTTON_PRIORITY_UP_TEN : DeviceMenu.BUTTON_PRIORITY_UP);
            return true;
        }
        DeviceBlockEntity device = menu.device();
        if (device == null || device.maxLimit() <= 0) {
            return false;
        }
        int step = control ? 2 : shift ? 1 : 0;
        if (isOver(x, y, STEPPER_LEFT, LIMIT_Y, SMALL_SIZE, SMALL_SIZE)) {
            press(DeviceMenu.BUTTON_LIMIT_DOWN + step * 2);
            return true;
        }
        if (isOver(x, y, STEPPER_RIGHT, LIMIT_Y, SMALL_SIZE, SMALL_SIZE)) {
            press(DeviceMenu.BUTTON_LIMIT_UP + step * 2);
            return true;
        }
        return false;
    }

    private int selectedColor() {
        return colorIndex >= 0 ? PRESETS[colorIndex] : customColor;
    }

    private void submit() {
        ClientPacketDistributor.sendToServer(new CreateNetworkPayload(menu.containerId, name, selectedColor()));
        creating = false;
        updateNameBox();
        playClick();
    }

    private void save() {
        ClientPacketDistributor.sendToServer(new UpdateNetworkPayload(menu.containerId, name, selectedColor()));
        playClick();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (nameBox != null && nameBox.visible && nameBox.isFocused() && event.key() != GLFW.GLFW_KEY_ESCAPE) {
            if (event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_KP_ENTER) {
                if (creating) {
                    submit();
                } else {
                    save();
                }
                return true;
            }
            nameBox.keyPressed(event);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (tab == TAB_NETWORK && !creating) {
            int max = Math.max(0, menu.networks().size() - VISIBLE_ROWS);
            scroll = Mth.clamp(scroll - (int) Math.signum(scrollY), 0, max);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop) {
        int height = TAB_INSET * 2 + tabs().length * TAB_STEP;
        boolean inPanel = isOver(mouseX, mouseY, leftPos + PANEL_X, topPos + PANEL_Y, PANEL_WIDTH, height);
        return !inPanel && super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop);
    }

    private int linkedId() {
        DeviceBlockEntity device = menu.device();
        return device == null ? -1 : device.getNetworkId();
    }

    private @Nullable NetworkEntry linkedEntry() {
        int linked = linkedId();
        for (NetworkEntry entry : menu.networks()) {
            if (entry.id() == linked) {
                return entry;
            }
        }
        return null;
    }

    private int tabAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos - PANEL_X - TAB_INSET;
        double y = mouseY - topPos - PANEL_Y - TAB_INSET;
        if (x < 0 || x >= TAB_SIZE || y < 0) {
            return -1;
        }
        int index = (int) (y / TAB_STEP);
        return index < tabs().length && y - index * TAB_STEP < TAB_SIZE ? index : -1;
    }

    private int rowAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos - WELL_X - 1;
        double y = mouseY - topPos - WELL_Y - 1;
        if (x < 0 || x >= WELL_WIDTH - 2 || y < 0) {
            return -1;
        }
        int row = (int) (y / ROW_HEIGHT);
        int index = scroll + row;
        return row < VISIBLE_ROWS && index < menu.networks().size() ? index : -1;
    }

    private int sampleAt(double mouseX, double mouseY) {
        if (tab != TAB_OVERVIEW || linkedId() == -1) {
            return -1;
        }
        double x = mouseX - leftPos - GRAPH_LEFT;
        double y = mouseY - topPos;
        int size = menu.inputHistory().size();
        if (x < 0 || x >= GRAPH_WIDTH || y < WELL_Y + 1 || y >= WELL_Y + WELL_HEIGHT - 1 || size == 0) {
            return -1;
        }
        int sample = (int) (x / SAMPLE_WIDTH);
        return sample < size && sample < menu.outputHistory().size() ? sample : -1;
    }

    private static long scale(List<Long> input, List<Long> output) {
        long peak = 10;
        for (long value : input) {
            peak = Math.max(peak, value);
        }
        for (long value : output) {
            peak = Math.max(peak, value);
        }
        long magnitude = 1;
        while (magnitude * 10 <= peak) {
            magnitude *= 10;
        }
        for (long step : SCALE_STEPS) {
            if (step * magnitude >= peak) {
                return step * magnitude;
            }
        }
        return magnitude * 10;
    }

    private void press(int buttonId) {
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, buttonId);
        }
        playClick();
    }

    private void playClick() {
        if (minecraft != null) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }
    }

    private static String format(long value) {
        return String.format("%,d", value);
    }

    private static String compact(long value) {
        if (value < 10_000) {
            return format(value);
        }
        double scaled = value;
        int unit = -1;
        while (scaled >= 1000 && unit < UNITS.length - 1) {
            scaled /= 1000;
            unit++;
        }
        return String.format(scaled < 100 ? "%.1f%s" : "%.0f%s", scaled, UNITS[unit]);
    }

    private static boolean isOver(double x, double y, int left, int top, int width, int height) {
        return x >= left && x < left + width && y >= top && y < top + height;
    }
}