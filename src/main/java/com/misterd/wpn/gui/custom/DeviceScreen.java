package com.misterd.wpn.gui.custom;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.blockentity.custom.BatteryBlockEntity;
import com.misterd.wpn.blockentity.custom.DeviceBlockEntity;
import com.misterd.wpn.network.NetworkEntry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public class DeviceScreen extends AbstractContainerScreen<DeviceMenu> {
    private static final Identifier BACKGROUND = Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "textures/gui/device_gui.png");
    private static final Identifier WIDGETS = Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "textures/gui/widgets.png");
    private static final int GUI_WIDTH = 176;
    private static final int GUI_HEIGHT = 120;
    private static final int TITLE_BAR_WIDTH = 145;
    private static final int TITLE_BAR_HEIGHT = 17;
    private static final int TITLE_TEXT_Y = 6;
    private static final int NETWORK_TAB = 0;
    private static final int[] TAB_ICON_U = {22, 2};
    private static final String[] TAB_KEYS = {"gui.wpn.tab.network", "gui.wpn.tab.settings"};
    private static final int TAB_X = -20;
    private static final int TAB_Y = 4;
    private static final int TAB_SIZE = 18;
    private static final int TAB_STEP = 20;
    private static final int ICON_SIZE = 16;
    private static final int ICON_V = 87;
    private static final int ROW_X = 13;
    private static final int ROW_Y = 8;
    private static final int ROW_WIDTH = 150;
    private static final int ROW_HEIGHT = 14;
    private static final int ROW_STEP = 15;
    private static final int ROW_V = 57;
    private static final int ROW_SELECTED_V = 71;
    private static final int VISIBLE_ROWS = 6;
    private static final int BUTTON_X = 56;
    private static final int BUTTON_Y = 101;
    private static final int BUTTON_WIDTH = 64;
    private static final int BUTTON_HEIGHT = 14;
    private static final int BUTTON_V = 17;
    private static final int BUTTON_HOVER_V = 31;
    private static final int SMALL_SIZE = 12;
    private static final int PLUS_U = 0;
    private static final int MINUS_U = 12;
    private static final int SMALL_V = 45;
    private static final int CONTROL_LEFT = 13;
    private static final int CONTROL_RIGHT = 151;
    private static final int PRIORITY_Y = 20;
    private static final int LIMIT_Y = 52;
    private static final int LABEL_OFFSET = 10;
    private static final int INFO_Y = 74;
    private static final int BAR_X = 38;
    private static final int BAR_Y = 100;
    private static final int BAR_WIDTH = 100;
    private static final int BAR_HEIGHT = 8;
    private static final int BAR_V = 105;
    private static final int BAR_FILL_V = 113;
    private static final int TEXT_COLOR = 0xFF404040;
    private static final int ROW_TEXT_COLOR = 0xFFE0E0E0;
    private static final int BUTTON_TEXT_COLOR = 0xFFFFFFFF;
    private static final int TAB_BORDER = 0xFF000000;
    private static final int TAB_SELECTED = 0xFF373737;
    private static final int TAB_IDLE = 0xFF8B8B8B;
    private static final int HOVER_COLOR = 0x30FFFFFF;

    private static int tab = NETWORK_TAB;
    private int scroll;

    public DeviceScreen(DeviceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, GUI_WIDTH, GUI_HEIGHT);
    }

    @Override
    protected void init() {
        super.init();
        this.topPos = Math.max(TITLE_BAR_HEIGHT, (this.height - this.imageHeight + TITLE_BAR_HEIGHT) / 2);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + (imageWidth - TITLE_BAR_WIDTH) / 2, topPos - TITLE_BAR_HEIGHT, 0, 0, TITLE_BAR_WIDTH, TITLE_BAR_HEIGHT, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
        for (int i = 0; i < TAB_ICON_U.length; i++) {
            drawTab(graphics, i);
        }
        if (tab == NETWORK_TAB) {
            drawNetworks(graphics, mouseX, mouseY);
        } else {
            drawSettings(graphics);
        }
    }

    private void drawTab(GuiGraphicsExtractor graphics, int index) {
        int x = leftPos + TAB_X;
        int y = topPos + TAB_Y + index * TAB_STEP;
        graphics.fill(x, y, x + TAB_SIZE, y + TAB_SIZE, TAB_BORDER);
        graphics.fill(x + 1, y + 1, x + TAB_SIZE - 1, y + TAB_SIZE - 1, index == tab ? TAB_SELECTED : TAB_IDLE);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, x + 1, y + 1, TAB_ICON_U[index], ICON_V, ICON_SIZE, ICON_SIZE, 256, 256);
    }

    private void drawNetworks(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        List<NetworkEntry> networks = menu.networks();
        int linked = linkedId();
        if (networks.isEmpty()) {
            Component text = Component.translatable("gui.wpn.device.no_networks");
            graphics.text(font, text, leftPos + (imageWidth - font.width(text)) / 2, topPos + 40, TEXT_COLOR, false);
        }
        int hovered = rowAt(mouseX, mouseY);
        for (int i = 0; i < VISIBLE_ROWS && scroll + i < networks.size(); i++) {
            NetworkEntry entry = networks.get(scroll + i);
            int x = leftPos + ROW_X;
            int y = topPos + ROW_Y + i * ROW_STEP;
            graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, x, y, 0, entry.id() == linked ? ROW_SELECTED_V : ROW_V, ROW_WIDTH, ROW_HEIGHT, 256, 256);
            graphics.fill(x + 4, y + 3, x + 12, y + 11, ARGB.opaque(entry.color()));
            graphics.text(font, Component.literal(entry.name()), x + 16, y + 3, ROW_TEXT_COLOR, false);
            if (scroll + i == hovered) {
                graphics.fill(x, y, x + ROW_WIDTH, y + ROW_HEIGHT, HOVER_COLOR);
            }
        }
        if (linked != -1) {
            boolean over = isOver(mouseX - leftPos, mouseY - topPos, BUTTON_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT);
            graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + BUTTON_X, topPos + BUTTON_Y, 0, over ? BUTTON_HOVER_V : BUTTON_V, BUTTON_WIDTH, BUTTON_HEIGHT, 256, 256);
            Component label = Component.translatable("gui.wpn.device.disconnect");
            graphics.text(font, label, leftPos + BUTTON_X + (BUTTON_WIDTH - font.width(label)) / 2, topPos + BUTTON_Y + 3, BUTTON_TEXT_COLOR, false);
        }
    }

    private void drawSettings(GuiGraphicsExtractor graphics) {
        DeviceBlockEntity device = menu.device();
        if (device == null) {
            return;
        }
        drawStepper(graphics, Component.translatable("gui.wpn.device.priority"), PRIORITY_Y, Component.literal(String.valueOf(device.getPriority())));
        if (device.maxLimit() > 0) {
            drawStepper(graphics, Component.translatable("gui.wpn.device.limit"), LIMIT_Y, Component.translatable("gui.wpn.energy.rate", format(device.getLimit())));
        }
        graphics.text(font, Component.translatable("gui.wpn.device.throughput", format(menu.transfer())), leftPos + CONTROL_LEFT, topPos + INFO_Y, TEXT_COLOR, false);
        if (device instanceof BatteryBlockEntity) {
            graphics.text(font, Component.translatable("gui.wpn.device.stored", format(menu.energy()), format(menu.capacity())), leftPos + CONTROL_LEFT, topPos + BAR_Y - LABEL_OFFSET - 2, TEXT_COLOR, false);
            graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + BAR_X, topPos + BAR_Y, 0, BAR_V, BAR_WIDTH, BAR_HEIGHT, 256, 256);
            int filled = menu.capacity() <= 0 ? 0 : (int) (BAR_WIDTH * menu.energy() / menu.capacity());
            if (filled > 0) {
                graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + BAR_X, topPos + BAR_Y, 0, BAR_FILL_V, filled, BAR_HEIGHT, 256, 256, device.getTintColor());
            }
        }
    }

    private void drawStepper(GuiGraphicsExtractor graphics, Component label, int y, Component value) {
        graphics.text(font, label, leftPos + CONTROL_LEFT, topPos + y - LABEL_OFFSET, TEXT_COLOR, false);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + CONTROL_LEFT, topPos + y, MINUS_U, SMALL_V, SMALL_SIZE, SMALL_SIZE, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + CONTROL_RIGHT, topPos + y, PLUS_U, SMALL_V, SMALL_SIZE, SMALL_SIZE, 256, 256);
        int center = (CONTROL_LEFT + SMALL_SIZE + CONTROL_RIGHT) / 2;
        graphics.text(font, value, leftPos + center - font.width(value) / 2, topPos + y + 2, TEXT_COLOR, false);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        graphics.text(font, title, (imageWidth - font.width(title)) / 2, TITLE_TEXT_Y - TITLE_BAR_HEIGHT, TEXT_COLOR, false);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int hoveredTab = tabAt(mouseX, mouseY);
        if (hoveredTab >= 0) {
            graphics.setComponentTooltipForNextFrame(font, List.of(Component.translatable(TAB_KEYS[hoveredTab])), mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            int clickedTab = tabAt(event.x(), event.y());
            if (clickedTab >= 0) {
                tab = clickedTab;
                playClick();
                return true;
            }
            double x = event.x() - leftPos;
            double y = event.y() - topPos;
            boolean shift = minecraft != null && minecraft.hasShiftDown();
            boolean control = minecraft != null && minecraft.hasControlDown();
            if (tab == NETWORK_TAB) {
                int row = rowAt(event.x(), event.y());
                if (row >= 0) {
                    press(DeviceMenu.BUTTON_LINK + row);
                    return true;
                }
                if (linkedId() != -1 && isOver(x, y, BUTTON_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
                    press(DeviceMenu.BUTTON_UNLINK);
                    return true;
                }
            } else {
                if (isOver(x, y, CONTROL_LEFT, PRIORITY_Y, SMALL_SIZE, SMALL_SIZE)) {
                    press(shift ? DeviceMenu.BUTTON_PRIORITY_DOWN_TEN : DeviceMenu.BUTTON_PRIORITY_DOWN);
                    return true;
                }
                if (isOver(x, y, CONTROL_RIGHT, PRIORITY_Y, SMALL_SIZE, SMALL_SIZE)) {
                    press(shift ? DeviceMenu.BUTTON_PRIORITY_UP_TEN : DeviceMenu.BUTTON_PRIORITY_UP);
                    return true;
                }
                DeviceBlockEntity device = menu.device();
                int step = control ? 2 : shift ? 1 : 0;
                if (device != null && device.maxLimit() > 0) {
                    if (isOver(x, y, CONTROL_LEFT, LIMIT_Y, SMALL_SIZE, SMALL_SIZE)) {
                        press(DeviceMenu.BUTTON_LIMIT_DOWN + step * 2);
                        return true;
                    }
                    if (isOver(x, y, CONTROL_RIGHT, LIMIT_Y, SMALL_SIZE, SMALL_SIZE)) {
                        press(DeviceMenu.BUTTON_LIMIT_UP + step * 2);
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (tab == NETWORK_TAB) {
            int max = Math.max(0, menu.networks().size() - VISIBLE_ROWS);
            scroll = Mth.clamp(scroll - (int) Math.signum(scrollY), 0, max);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop) {
        return tabAt(mouseX, mouseY) < 0 && super.hasClickedOutside(mouseX, mouseY, guiLeft, guiTop);
    }

    private int linkedId() {
        DeviceBlockEntity device = menu.device();
        return device == null ? -1 : device.getNetworkId();
    }

    private int tabAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos - TAB_X;
        double y = mouseY - topPos - TAB_Y;
        if (x < 0 || x >= TAB_SIZE || y < 0) {
            return -1;
        }
        int index = (int) (y / TAB_STEP);
        return index < TAB_ICON_U.length && y - index * TAB_STEP < TAB_SIZE ? index : -1;
    }

    private int rowAt(double mouseX, double mouseY) {
        double x = mouseX - leftPos - ROW_X;
        double y = mouseY - topPos - ROW_Y;
        if (x < 0 || x >= ROW_WIDTH || y < 0) {
            return -1;
        }
        int row = (int) (y / ROW_STEP);
        int index = scroll + row;
        return row < VISIBLE_ROWS && y - row * ROW_STEP < ROW_HEIGHT && index < menu.networks().size() ? index : -1;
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

    private static boolean isOver(double x, double y, int left, int top, int width, int height) {
        return x >= left && x < left + width && y >= top && y < top + height;
    }
}