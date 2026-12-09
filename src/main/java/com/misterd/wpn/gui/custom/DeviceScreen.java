package com.misterd.wpn.gui.custom;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.block.WPNBlocks;
import com.misterd.wpn.blockentity.custom.BatteryBlockEntity;
import com.misterd.wpn.blockentity.custom.CoreBlockEntity;
import com.misterd.wpn.blockentity.custom.DeviceBlockEntity;
import com.misterd.wpn.blockentity.custom.MastBlockEntity;
import com.misterd.wpn.client.MastWireframeRenderer;
import com.misterd.wpn.config.WPNConfig;
import com.misterd.wpn.network.DeviceEntry;
import com.misterd.wpn.network.MemberEntry;
import com.misterd.wpn.network.NetworkData;
import com.misterd.wpn.network.NetworkEntry;
import com.misterd.wpn.network.NetworkStats;
import com.misterd.wpn.network.WPNNetwork;
import com.misterd.wpn.packet.AddMemberPayload;
import com.misterd.wpn.packet.CreateNetworkPayload;
import com.misterd.wpn.packet.DeviceActionPayload;
import com.misterd.wpn.packet.MemberActionPayload;
import com.misterd.wpn.packet.PasswordPayload;
import com.misterd.wpn.packet.UnlockPayload;
import com.misterd.wpn.packet.UpdateNetworkPayload;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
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
    private static final int TAB_DEVICES = 3;
    private static final int TAB_CHARGING = 4;
    private static final int TAB_MEMBERS = 5;
    private static final int TAB_AREA = 6;
    private static final int[] TAB_ICON_U = {20, 0, 40, 80, 120, 60, 100};
    private static final String[] TAB_KEYS = {"gui.wpn.tab.network", "gui.wpn.tab.settings", "gui.wpn.tab.overview", "gui.wpn.tab.devices", "gui.wpn.tab.charging", "gui.wpn.tab.members", "gui.wpn.tab.area"};
    private static final int[] AREA_X = {8, 92};
    private static final int[] AREA_Y = {19, 45, 71};
    private static final int AREA_WIDTH = 76;
    private static final int AREA_TOGGLE_Y = 88;
    private static final String[] AREA_KEYS = {"gui.wpn.area.down", "gui.wpn.area.up", "gui.wpn.area.north", "gui.wpn.area.south", "gui.wpn.area.west", "gui.wpn.area.east"};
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
    private static final int ROW_ICON_SIZE = 12;
    private static final int ROW_EDIT_OFFSET = 30;
    private static final int ROW_UNLINK_OFFSET = 15;
    private static final int EDIT_U = 140;
    private static final int UNLINK_U = 152;
    private static final int ROW_ICON_V = 57;
    private static final int GRAPH_LEFT = WELL_X + 1;
    private static final int GRAPH_WIDTH = 160;
    private static final int GRAPH_TOP = WELL_Y + 15;
    private static final int GRAPH_BOTTOM = WELL_Y + WELL_HEIGHT - 4;
    private static final int SAMPLE_WIDTH = GRAPH_WIDTH / NetworkStats.HISTORY;
    private static final int BUTTON_WIDTH = 64;
    private static final int BUTTON_HEIGHT = 14;
    private static final int BUTTON_V = 17;
    private static final int BUTTON_HOVER_V = 31;
    private static final int BUTTON_CAP = 2;
    private static final int BUTTON_Y = 100;
    private static final int BUTTON_CENTER_X = 56;
    private static final int BUTTON_LEFT_X = 20;
    private static final int BUTTON_RIGHT_X = 92;
    private static final int SLOT_BUTTON_WIDTH = 52;
    private static final int[] SLOT_X = {8, 62, 116};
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
    private static final int TOGGLE_U = 29;
    private static final int TOGGLE_OFF_V = 137;
    private static final int TOGGLE_ON_V = 145;
    private static final int TOGGLE_WIDTH = 14;
    private static final int TOGGLE_HEIGHT = 8;
    private static final int TOGGLE_X = CONTENT_RIGHT - TOGGLE_WIDTH;
    private static final int PRIORITY_Y = 19;
    private static final int LIMIT_Y = 49;
    private static final int BYPASS_Y = 67;
    private static final int CHUNK_Y = 79;
    private static final int CORE_CHUNK_Y = 89;
    private static final int STORED_LABEL_Y = 38;
    private static final int STORED_AMOUNT_Y = 61;
    private static final int INFO_Y = 100;
    private static final int SECURITY_Y = 19;
    private static final int PASSWORD_Y = 34;
    private static final int MEMBER_TOP = 34;
    private static final int MEMBER_TOP_ENCRYPTED = 50;
    private static final int MEMBER_BOTTOM = 97;
    private static final int ADD_Y = 100;
    private static final String[] SECURITY_KEYS = {"gui.wpn.security.public", "gui.wpn.security.private", "gui.wpn.security.encrypted"};
    private static final String[] ROLE_KEYS = {"gui.wpn.role.owner", "gui.wpn.role.admin", "gui.wpn.role.user", "gui.wpn.role.none"};
    private static final int CHARGE_ENABLED_Y = 8;
    private static final int[] CHARGE_SLOT_Y = {28, 42, 56, 70};
    private static final String[] CHARGE_SLOT_KEYS = {"gui.wpn.charging.hotbar", "gui.wpn.charging.inventory", "gui.wpn.charging.armor", "gui.wpn.charging.offhand"};
    private static final int BAR_X = STEPPER_LEFT;
    private static final int BAR_Y = 50;
    private static final int OVERVIEW_BAR_Y = 101;
    private static final int BAR_WIDTH = 160;
    private static final int BAR_HEIGHT = 8;
    private static final int BAR_V = 77;
    private static final int FILL_U = 1;
    private static final int FILL_V = 86;
    private static final int FILL_WIDTH = 158;
    private static final int FILL_HEIGHT = 6;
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
    private static final int UNLOCK_WAIT_TICKS = 20;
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
    private @Nullable EditBox passwordBox;
    private @Nullable EditBox addBox;
    private @Nullable DeviceEntry editing;
    private int tab = TAB_SETTINGS;
    private int scroll;
    private int deviceScroll;
    private int memberScroll;
    private boolean creating;
    private boolean browsing;
    private boolean deleteArmed;
    private String name = "";
    private int colorIndex;
    private int customColor;
    private int loadedId = -2;
    private int unlocking = -1;
    private int unlockWait;
    private boolean unlockFailed;

    public DeviceScreen(DeviceMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, GUI_WIDTH, GUI_HEIGHT);
    }

    @Override
    protected void init() {
        super.init();
        this.topPos = Math.max(TITLE_BAR_HEIGHT, (this.height - this.imageHeight + TITLE_BAR_HEIGHT) / 2);
        nameBox = createBox(NetworkData.MAX_NAME_LENGTH, Component.translatable("gui.wpn.core.name"));
        nameBox.setValue(name);
        nameBox.setResponder(text -> name = text);
        passwordBox = createBox(NetworkData.MAX_PASSWORD_LENGTH, Component.translatable("gui.wpn.members.password"));
        addBox = createBox(NetworkData.MAX_PLAYER_NAME_LENGTH, Component.translatable("gui.wpn.members.add"));
        updateBoxes();
    }

    private EditBox createBox(int maxLength, Component message) {
        EditBox box = new EditBox(font, leftPos + NAME_X + 4, topPos + NAME_Y + 3, NAME_WIDTH - 8, 10, message);
        box.setBordered(false);
        box.setTextShadow(false);
        box.setMaxLength(maxLength);
        box.setTextColor(TEXT);
        box.visible = false;
        addRenderableWidget(box);
        return box;
    }

    private void updateBoxes() {
        syncLinked();
        boolean unlockView = unlockView();
        place(nameBox, nameVisible(), NAME_X, NAME_Y, true);
        place(passwordBox, unlockView || passwordVisible(), NAME_X, unlockView ? NAME_Y : PASSWORD_Y, unlockView);
        place(addBox, membersManaged(), NAME_X, ADD_Y, false);
    }

    private void place(@Nullable EditBox box, boolean visible, int x, int y, boolean focus) {
        if (box == null) {
            return;
        }
        box.setX(leftPos + x + 4);
        box.setY(topPos + y + 3);
        if (box.visible == visible) {
            return;
        }
        box.visible = visible;
        if (visible && focus) {
            setFocused(box);
        } else if (!visible && getFocused() == box) {
            setFocused(null);
        }
    }

    private void syncLinked() {
        int linked = linkedId();
        if (unlocking != -1 && linked == unlocking) {
            unlocking = -1;
            unlockWait = 0;
        }
        if (!isCore() || linked == loadedId) {
            return;
        }
        if (linked == -1) {
            loadedId = -1;
            browsing = false;
        } else if (linkedEntry() != null) {
            loadedId = linked;
            creating = false;
            browsing = false;
            loadNetworkFields();
        }
    }

    private boolean nameVisible() {
        if (tab != TAB_SETTINGS || !isCore() || unlocking != -1) {
            return false;
        }
        return linkedId() == -1 || browsing ? creating : canManage();
    }

    private boolean networkListView() {
        if (tab == TAB_NETWORK) {
            return !isCore();
        }
        return tab == TAB_SETTINGS && isCore() && (linkedId() == -1 || browsing) && !creating;
    }

    private boolean unlockView() {
        return unlocking != -1 && networkListView();
    }

    private boolean passwordVisible() {
        NetworkEntry entry = linkedEntry();
        return membersManaged() && entry != null && entry.security() == WPNNetwork.SECURITY_ENCRYPTED;
    }

    private boolean membersManaged() {
        return tab == TAB_MEMBERS && canManage();
    }

    private boolean isCore() {
        return menu.device() instanceof CoreBlockEntity;
    }

    private boolean isBattery() {
        return menu.device() instanceof BatteryBlockEntity;
    }

    private boolean canManage() {
        NetworkEntry entry = linkedEntry();
        return entry != null && entry.canManage();
    }

    private boolean canUse() {
        if (linkedId() == -1) {
            return true;
        }
        NetworkEntry entry = linkedEntry();
        return entry != null && entry.canAccess();
    }

    private int[] tabs() {
        if (isCore()) {
            return new int[]{TAB_SETTINGS, TAB_OVERVIEW, TAB_DEVICES, TAB_MEMBERS, TAB_CHARGING};
        }
        return menu.device() instanceof MastBlockEntity ? new int[]{TAB_SETTINGS, TAB_NETWORK, TAB_AREA} : new int[]{TAB_SETTINGS, TAB_NETWORK};
    }

    private void selectTab(int selected) {
        tab = selected;
        creating = false;
        browsing = false;
        deleteArmed = false;
        editing = null;
        unlocking = -1;
        if (selected == TAB_SETTINGS && isCore()) {
            loadNetworkFields();
        }
        updateBoxes();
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
    protected void containerTick() {
        super.containerTick();
        if (unlockWait > 0 && --unlockWait == 0 && unlocking != -1) {
            unlockFailed = true;
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        updateBoxes();
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        drawPanel(graphics, mouseX, mouseY);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + (imageWidth - TITLE_BAR_WIDTH) / 2, topPos - TITLE_BAR_HEIGHT, 0, 0, TITLE_BAR_WIDTH, TITLE_BAR_HEIGHT, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
        switch (tab) {
            case TAB_SETTINGS -> {
                if (isCore()) {
                    drawCoreSettings(graphics, mouseX, mouseY);
                } else {
                    drawSettings(graphics);
                }
            }
            case TAB_NETWORK -> drawNetworkView(graphics, mouseX, mouseY);
            case TAB_OVERVIEW -> drawOverview(graphics, mouseX, mouseY);
            case TAB_DEVICES -> {
                if (!gate(graphics)) {
                    return;
                }
                if (editingEntry() != null) {
                    drawEditor(graphics, mouseX, mouseY);
                } else {
                    drawDevices(graphics, mouseX, mouseY);
                }
            }
            case TAB_MEMBERS -> drawMembers(graphics, mouseX, mouseY);
            case TAB_AREA -> drawArea(graphics);
            case TAB_CHARGING -> {
                if (gate(graphics)) {
                    drawCharging(graphics);
                }
            }
            default -> {
            }
        }
    }

    private boolean gate(GuiGraphicsExtractor graphics) {
        if (linkedId() == -1) {
            drawNotice(graphics, "gui.wpn.core.no_network");
            return false;
        }
        if (linkedEntry() == null) {
            drawNotice(graphics, "gui.wpn.core.no_access");
            return false;
        }
        if (!canManage()) {
            drawNotice(graphics, "gui.wpn.core.no_permission");
            return false;
        }
        return true;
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

    private void drawWell(GuiGraphicsExtractor graphics, int top, int height) {
        int x = leftPos + WELL_X;
        int y = topPos + top;
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, x, y, WELL_U, WELL_V, WELL_WIDTH, height - 1, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, x, y + height - 1, WELL_U, WELL_V + WELL_HEIGHT - 1, WELL_WIDTH, 1, 256, 256);
    }

    private void drawField(GuiGraphicsExtractor graphics, int y, @Nullable EditBox box, Component hint) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + NAME_X, topPos + y, NAME_U, NAME_V, NAME_WIDTH, NAME_HEIGHT, 256, 256);
        if (box != null && box.getValue().isEmpty()) {
            graphics.text(font, hint, leftPos + NAME_X + 4, topPos + y + 3, DIM, false);
        }
    }

    private void drawNetworkView(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (unlockView()) {
            drawUnlock(graphics, mouseX, mouseY);
        } else if (creating) {
            drawCreate(graphics, mouseX, mouseY);
        } else {
            drawNetworks(graphics, mouseX, mouseY);
        }
    }

    private List<NetworkEntry> visibleNetworks() {
        if (!isCore()) {
            return menu.networks();
        }
        return menu.networks().stream().filter(NetworkEntry::canManage).toList();
    }

    private void drawNetworks(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        boolean core = isCore();
        graphics.text(font, Component.translatable("gui.wpn.network.title"), leftPos + WELL_X + 1, topPos + HEADER_Y, DIM, false);
        drawWell(graphics, WELL_Y, WELL_HEIGHT);
        List<NetworkEntry> networks = visibleNetworks();
        int linked = linkedId();
        if (networks.isEmpty()) {
            Component text = Component.translatable(core ? "gui.wpn.network.empty_core" : "gui.wpn.network.empty");
            graphics.text(font, text, leftPos + (imageWidth - font.width(text)) / 2, topPos + WELL_Y + WELL_HEIGHT / 2 - 4, DIM, false);
        }
        int hovered = rowAt(mouseX, mouseY, WELL_Y, VISIBLE_ROWS, scroll, networks.size());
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
            int nameRight = countX;
            if (entry.security() == WPNNetwork.SECURITY_ENCRYPTED) {
                nameRight = countX - 10;
                drawLock(graphics, nameRight + 1, y + 3, entry.locked() ? TEXT : DIM);
            }
            String shown = font.plainSubstrByWidth(entry.name(), nameRight - left - 10);
            graphics.text(font, Component.literal(shown), left + 7, y + 4, entry.locked() ? DIM : TEXT, false);
            graphics.text(font, Component.literal(count), countX, y + 4, DIM, false);
            graphics.fill(right - 8, y + 5, right - 4, y + 9, entry.online() ? ONLINE : OFFLINE);
        }
        if (!core) {
            if (linked != -1 && canUse()) {
                drawButton(graphics, BUTTON_CENTER_X, BUTTON_WIDTH, Component.translatable("gui.wpn.network.unlink"), TEXT, true, mouseX, mouseY);
            }
        } else if (linked == -1) {
            drawButton(graphics, BUTTON_CENTER_X, BUTTON_WIDTH, Component.translatable("gui.wpn.core.new"), TEXT, true, mouseX, mouseY);
        } else {
            drawButton(graphics, SLOT_X[0], SLOT_BUTTON_WIDTH, Component.translatable("gui.wpn.core.new"), TEXT, true, mouseX, mouseY);
            drawButton(graphics, SLOT_X[1], SLOT_BUTTON_WIDTH, Component.translatable("gui.wpn.network.unlink"), TEXT, true, mouseX, mouseY);
            drawButton(graphics, SLOT_X[2], SLOT_BUTTON_WIDTH, Component.translatable("gui.wpn.core.back"), TEXT, true, mouseX, mouseY);
        }
    }

    private void drawLock(GuiGraphicsExtractor graphics, int x, int y, int color) {
        graphics.fill(x + 2, y, x + 5, y + 1, color);
        graphics.fill(x + 1, y + 1, x + 2, y + 4, color);
        graphics.fill(x + 5, y + 1, x + 6, y + 4, color);
        graphics.fill(x, y + 4, x + 7, y + 9, color);
        graphics.fill(x + 3, y + 5, x + 4, y + 8, SWATCH_GAP);
    }

    private void drawUnlock(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        NetworkEntry target = entryById(unlocking);
        Component header = Component.translatable("gui.wpn.network.unlock", target == null ? "" : target.name());
        graphics.text(font, header, leftPos + NAME_X, topPos + NAME_Y - LABEL_OFFSET, DIM, false);
        drawField(graphics, NAME_Y, passwordBox, Component.translatable("gui.wpn.members.password"));
        if (unlockFailed) {
            Component wrong = Component.translatable("gui.wpn.network.wrong_password");
            graphics.text(font, wrong, leftPos + (imageWidth - font.width(wrong)) / 2, topPos + NAME_Y + NAME_HEIGHT + 8, DANGER, false);
        }
        drawButton(graphics, BUTTON_LEFT_X, BUTTON_WIDTH, Component.translatable("gui.wpn.network.join"), TEXT, true, mouseX, mouseY);
        drawButton(graphics, BUTTON_RIGHT_X, BUTTON_WIDTH, Component.translatable("gui.wpn.core.cancel"), TEXT, true, mouseX, mouseY);
    }

    private void drawCreate(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        drawNameAndColor(graphics);
        drawButton(graphics, BUTTON_LEFT_X, BUTTON_WIDTH, Component.translatable("gui.wpn.core.create"), TEXT, true, mouseX, mouseY);
        drawButton(graphics, BUTTON_RIGHT_X, BUTTON_WIDTH, Component.translatable("gui.wpn.core.cancel"), TEXT, true, mouseX, mouseY);
    }

    private void drawCoreSettings(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (linkedId() == -1 || browsing) {
            drawNetworkView(graphics, mouseX, mouseY);
            return;
        }
        if (linkedEntry() == null) {
            drawNotice(graphics, "gui.wpn.core.no_access");
            return;
        }
        if (!canManage()) {
            drawNotice(graphics, "gui.wpn.core.no_permission");
            return;
        }
        drawNameAndColor(graphics);
        DeviceBlockEntity device = menu.device();
        if (device != null) {
            drawToggle(graphics, Component.translatable("gui.wpn.device.chunk"), CORE_CHUNK_Y, device.isChunkLoading(), true);
        }
        NetworkEntry entry = linkedEntry();
        boolean owner = entry != null && entry.isOwner();
        drawButton(graphics, SLOT_X[0], SLOT_BUTTON_WIDTH, Component.translatable("gui.wpn.core.save"), TEXT, true, mouseX, mouseY);
        drawButton(graphics, SLOT_X[1], SLOT_BUTTON_WIDTH, Component.translatable("gui.wpn.core.networks"), TEXT, true, mouseX, mouseY);
        Component delete = Component.translatable(deleteArmed ? "gui.wpn.core.confirm_delete" : "gui.wpn.core.delete");
        drawButton(graphics, SLOT_X[2], SLOT_BUTTON_WIDTH, delete, DANGER, owner, mouseX, mouseY);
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
            drawNotice(graphics, "gui.wpn.core.no_network");
            return;
        }
        if (linkedEntry() == null) {
            drawNotice(graphics, "gui.wpn.core.no_access");
            return;
        }
        graphics.text(font, Component.translatable("gui.wpn.device.stored"), leftPos + WELL_X + 1, topPos + HEADER_Y, DIM, false);
        Component stored = Component.translatable("gui.wpn.energy.amount", compact(menu.energy()), compact(menu.capacity()));
        graphics.text(font, stored, leftPos + CONTENT_RIGHT - font.width(stored), topPos + HEADER_Y, TEXT, false);
        drawWell(graphics, WELL_Y, WELL_HEIGHT);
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
        drawEnergyBar(graphics, OVERVIEW_BAR_Y, menu.energy(), menu.capacity(), device == null ? TEXT : device.getTintColor());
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

    private void drawDevices(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        List<DeviceEntry> devices = menu.devices();
        graphics.text(font, Component.translatable("gui.wpn.devices.title"), leftPos + WELL_X + 1, topPos + HEADER_Y, DIM, false);
        String total = String.valueOf(devices.size());
        graphics.text(font, Component.literal(total), leftPos + CONTENT_RIGHT - font.width(total), topPos + HEADER_Y, DIM, false);
        drawWell(graphics, WELL_Y, WELL_HEIGHT);
        if (devices.isEmpty()) {
            Component text = Component.translatable("gui.wpn.devices.empty");
            graphics.text(font, text, leftPos + (imageWidth - font.width(text)) / 2, topPos + WELL_Y + WELL_HEIGHT / 2 - 4, DIM, false);
            return;
        }
        int hovered = rowAt(mouseX, mouseY, WELL_Y, VISIBLE_ROWS, deviceScroll, devices.size());
        int left = leftPos + WELL_X + 1;
        int right = leftPos + WELL_X + WELL_WIDTH - 1;
        for (int i = 0; i < VISIBLE_ROWS && deviceScroll + i < devices.size(); i++) {
            DeviceEntry entry = devices.get(deviceScroll + i);
            int y = topPos + WELL_Y + 1 + i * ROW_HEIGHT;
            if (deviceScroll + i == hovered) {
                graphics.fill(left, y, right, y + ROW_HEIGHT, ROW_HOVER);
            }
            graphics.item(stackFor(entry.type()), left + 2, y);
            Component label = deviceName(entry);
            String shown = font.plainSubstrByWidth(label.getString(), right - ROW_EDIT_OFFSET - left - 24);
            graphics.text(font, Component.literal(shown), left + 21, y + 4, TEXT, false);
            drawRowIcon(graphics, right - ROW_EDIT_OFFSET, y + 1, EDIT_U, mouseX, mouseY);
            drawRowIcon(graphics, right - ROW_UNLINK_OFFSET, y + 1, UNLINK_U, mouseX, mouseY);
        }
    }

    private void drawRowIcon(GuiGraphicsExtractor graphics, int x, int y, int u, int mouseX, int mouseY) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, x, y, u, ROW_ICON_V, ROW_ICON_SIZE, ROW_ICON_SIZE, 256, 256);
        if (isOver(mouseX, mouseY, x, y, ROW_ICON_SIZE, ROW_ICON_SIZE)) {
            graphics.fill(x, y, x + ROW_ICON_SIZE, y + ROW_ICON_SIZE, TAB_HOVER);
        }
    }

    private void drawEditor(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        DeviceEntry entry = editingEntry();
        if (entry == null) {
            return;
        }
        Component position = Component.literal(entry.pos().getX() + ", " + entry.pos().getY() + ", " + entry.pos().getZ());
        graphics.text(font, position, leftPos + CONTENT_RIGHT - font.width(position), topPos + PRIORITY_Y - LABEL_OFFSET, DIM, false);
        if (entry.type() != DeviceEntry.CORE) {
            drawStepper(graphics, Component.translatable("gui.wpn.device.priority"), PRIORITY_Y, Component.literal(String.valueOf(entry.priority())));
        }
        if (entry.maxLimit() > 0) {
            drawLimit(graphics, entry.limit(), entry.bypass());
        }
        drawToggle(graphics, Component.translatable("gui.wpn.device.chunk"), CHUNK_Y, entry.chunkLoading(), true);
        drawButton(graphics, BUTTON_CENTER_X, BUTTON_WIDTH, Component.translatable("gui.wpn.devices.back"), TEXT, true, mouseX, mouseY);
    }

    private void drawMembers(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (linkedId() == -1) {
            drawNotice(graphics, "gui.wpn.core.no_network");
            return;
        }
        NetworkEntry entry = linkedEntry();
        if (entry == null) {
            drawNotice(graphics, "gui.wpn.core.no_access");
            return;
        }
        boolean manage = entry.canManage();
        drawStepper(graphics, Component.translatable("gui.wpn.members.security"), SECURITY_Y, Component.translatable(SECURITY_KEYS[entry.security()]));
        if (!manage) {
            graphics.fill(leftPos + STEPPER_LEFT, topPos + SECURITY_Y, leftPos + CONTENT_RIGHT, topPos + SECURITY_Y + SMALL_SIZE, TAB_DIM);
        }
        if (passwordVisible()) {
            drawField(graphics, PASSWORD_Y, passwordBox, Component.translatable(entry.hasPassword() ? "gui.wpn.members.password_set" : "gui.wpn.members.password_none"));
        }
        int top = memberTop(entry);
        int rows = memberRows(entry);
        drawWell(graphics, top, MEMBER_BOTTOM - top);
        List<MemberEntry> members = menu.members();
        int hovered = rowAt(mouseX, mouseY, top, rows, memberScroll, members.size());
        int left = leftPos + WELL_X + 1;
        int right = leftPos + WELL_X + WELL_WIDTH - 1;
        for (int i = 0; i < rows && memberScroll + i < members.size(); i++) {
            MemberEntry member = members.get(memberScroll + i);
            int y = topPos + top + 1 + i * ROW_HEIGHT;
            if (memberScroll + i == hovered) {
                graphics.fill(left, y, right, y + ROW_HEIGHT, ROW_HOVER);
            }
            Component role = Component.translatable(ROLE_KEYS[member.role()]);
            int roleX = right - ROW_UNLINK_OFFSET - 4 - font.width(role);
            String shown = font.plainSubstrByWidth(member.name().isEmpty() ? "?" : member.name(), roleX - left - 12);
            graphics.text(font, Component.literal(shown), left + 7, y + 4, TEXT, false);
            graphics.text(font, role, roleX, y + 4, member.role() == WPNNetwork.ROLE_USER ? DIM : TEXT, false);
            if (canRemove(entry.role(), member.role())) {
                drawRowIcon(graphics, right - ROW_UNLINK_OFFSET, y + 1, UNLINK_U, mouseX, mouseY);
            }
        }
        if (manage) {
            drawField(graphics, ADD_Y, addBox, Component.translatable("gui.wpn.members.add"));
        }
    }

    private int memberTop(NetworkEntry entry) {
        return entry.canManage() && entry.security() == WPNNetwork.SECURITY_ENCRYPTED ? MEMBER_TOP_ENCRYPTED : MEMBER_TOP;
    }

    private int memberRows(NetworkEntry entry) {
        return (MEMBER_BOTTOM - memberTop(entry) - 2) / ROW_HEIGHT;
    }

    private static boolean canRemove(int viewer, int role) {
        if (role == WPNNetwork.ROLE_OWNER || role == WPNNetwork.ROLE_NONE) {
            return false;
        }
        return viewer == WPNNetwork.ROLE_OWNER || (viewer == WPNNetwork.ROLE_ADMIN && role == WPNNetwork.ROLE_USER);
    }

    private void drawCharging(GuiGraphicsExtractor graphics) {
        NetworkEntry entry = linkedEntry();
        if (entry == null) {
            return;
        }
        boolean enabled = entry.charges(WPNNetwork.CHARGE_ENABLED);
        drawToggle(graphics, Component.translatable("gui.wpn.charging.enabled"), CHARGE_ENABLED_Y, enabled, true);
        for (int i = 0; i < CHARGE_SLOT_Y.length; i++) {
            drawToggle(graphics, Component.translatable(CHARGE_SLOT_KEYS[i]), CHARGE_SLOT_Y[i], entry.charges(1 << (i + 1)), enabled);
        }
        graphics.text(font, Component.translatable("gui.wpn.charging.rate"), leftPos + STEPPER_LEFT, topPos + INFO_Y, DIM, false);
        Component rate = Component.translatable("gui.wpn.energy.rate", format(WPNConfig.WIRELESS_CHARGE_RATE.get()));
        graphics.text(font, rate, leftPos + CONTENT_RIGHT - font.width(rate), topPos + INFO_Y, TEXT, false);
    }

    private void drawNotice(GuiGraphicsExtractor graphics, String key) {
        Component text = Component.translatable(key);
        graphics.text(font, text, leftPos + (imageWidth - font.width(text)) / 2, topPos + imageHeight / 2 - 4, DIM, false);
    }

    private void drawSettings(GuiGraphicsExtractor graphics) {
        DeviceBlockEntity device = menu.device();
        if (device == null) {
            return;
        }
        if (!canUse()) {
            drawNotice(graphics, "gui.wpn.device.no_access");
            return;
        }
        drawStepper(graphics, Component.translatable("gui.wpn.device.priority"), PRIORITY_Y, Component.literal(String.valueOf(device.getPriority())));
        if (device.maxLimit() > 0) {
            drawLimit(graphics, device.getLimit(), device.isBypassLimit());
        } else if (device instanceof BatteryBlockEntity) {
            graphics.text(font, Component.translatable("gui.wpn.device.stored"), leftPos + STEPPER_LEFT, topPos + STORED_LABEL_Y, DIM, false);
            drawEnergyBar(graphics, BAR_Y, menu.energy(), menu.capacity(), device.getTintColor());
            Component stored = Component.translatable("gui.wpn.energy.amount", compact(menu.energy()), compact(menu.capacity()));
            graphics.text(font, stored, leftPos + (imageWidth - font.width(stored)) / 2, topPos + STORED_AMOUNT_Y, TEXT, false);
        }
        drawToggle(graphics, Component.translatable("gui.wpn.device.chunk"), CHUNK_Y, device.isChunkLoading(), true);
        graphics.text(font, Component.translatable("gui.wpn.device.throughput"), leftPos + STEPPER_LEFT, topPos + INFO_Y, DIM, false);
        Component rate = Component.translatable("gui.wpn.energy.rate", format(menu.transfer()));
        graphics.text(font, rate, leftPos + CONTENT_RIGHT - font.width(rate), topPos + INFO_Y, TEXT, false);
    }

    private void drawArea(GuiGraphicsExtractor graphics) {
        if (!(menu.device() instanceof MastBlockEntity mast)) {
            return;
        }
        if (!canUse()) {
            drawNotice(graphics, "gui.wpn.device.no_access");
            return;
        }
        for (Direction direction : Direction.values()) {
            int index = direction.get3DDataValue();
            drawCompactStepper(graphics, Component.translatable(AREA_KEYS[index]), AREA_X[index % 2], AREA_Y[index / 2], Component.literal(String.valueOf(mast.getExtent(direction))));
        }
        drawToggle(graphics, Component.translatable("gui.wpn.area.show"), AREA_TOGGLE_Y, MastWireframeRenderer.isActive(mast.getBlockPos()), true);
        graphics.text(font, Component.translatable("gui.wpn.area.targets"), leftPos + STEPPER_LEFT, topPos + INFO_Y, DIM, false);
        Component count = Component.translatable("gui.wpn.area.count", menu.targets(), WPNConfig.MAST_MAX_TARGETS.get());
        graphics.text(font, count, leftPos + CONTENT_RIGHT - font.width(count), topPos + INFO_Y, TEXT, false);
    }

    private void drawCompactStepper(GuiGraphicsExtractor graphics, Component label, int x, int y, Component value) {
        int fieldX = x + SMALL_SIZE + 2;
        int fieldWidth = AREA_WIDTH - SMALL_SIZE * 2 - 4;
        graphics.text(font, label, leftPos + x, topPos + y - LABEL_OFFSET, DIM, false);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + x, topPos + y, MINUS_U, SMALL_V, SMALL_SIZE, SMALL_SIZE, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + x + AREA_WIDTH - SMALL_SIZE, topPos + y, PLUS_U, SMALL_V, SMALL_SIZE, SMALL_SIZE, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + fieldX, topPos + y, STEPPER_FIELD_U, STEPPER_FIELD_V, fieldWidth - BUTTON_CAP, SMALL_SIZE, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + fieldX + fieldWidth - BUTTON_CAP, topPos + y, STEPPER_FIELD_U + STEPPER_FIELD_WIDTH - BUTTON_CAP, STEPPER_FIELD_V, BUTTON_CAP, SMALL_SIZE, 256, 256);
        graphics.text(font, value, leftPos + fieldX + (fieldWidth - font.width(value)) / 2, topPos + y + 2, TEXT, false);
    }

    private boolean clickArea(double x, double y) {
        if (!(menu.device() instanceof MastBlockEntity mast) || !canUse()) {
            return false;
        }
        boolean large = minecraft != null && minecraft.hasShiftDown();
        for (Direction direction : Direction.values()) {
            int index = direction.get3DDataValue();
            int areaX = AREA_X[index % 2];
            int areaY = AREA_Y[index / 2];
            if (isOver(x, y, areaX, areaY, SMALL_SIZE, SMALL_SIZE)) {
                press(DeviceMenu.areaButton(direction, false, large));
                return true;
            }
            if (isOver(x, y, areaX + AREA_WIDTH - SMALL_SIZE, areaY, SMALL_SIZE, SMALL_SIZE)) {
                press(DeviceMenu.areaButton(direction, true, large));
                return true;
            }
        }
        if (toggleHit(x, y, AREA_TOGGLE_Y)) {
            MastWireframeRenderer.toggle(mast.getBlockPos());
            playClick();
            return true;
        }
        return false;
    }

    private List<Component> areaTooltip(double x, double y) {
        for (int index = 0; index < AREA_KEYS.length; index++) {
            int areaX = AREA_X[index % 2];
            int areaY = AREA_Y[index / 2];
            boolean down = isOver(x, y, areaX, areaY, SMALL_SIZE, SMALL_SIZE);
            boolean up = isOver(x, y, areaX + AREA_WIDTH - SMALL_SIZE, areaY, SMALL_SIZE, SMALL_SIZE);
            if (down || up) {
                String sign = up ? "+" : "-";
                return List.of(
                        Component.translatable("gui.wpn.stepper.click", sign + "1").withColor(TEXT),
                        Component.translatable("gui.wpn.stepper.shift", sign + DeviceMenu.AREA_LARGE_STEP).withColor(DIM));
            }
        }
        return List.of();
    }

    private void drawLimit(GuiGraphicsExtractor graphics, int limit, boolean bypass) {
        Component value = bypass ? Component.translatable("gui.wpn.device.bypassed") : Component.translatable("gui.wpn.energy.rate", format(limit));
        drawStepper(graphics, Component.translatable("gui.wpn.device.limit"), LIMIT_Y, value);
        if (bypass) {
            graphics.fill(leftPos + STEPPER_LEFT, topPos + LIMIT_Y, leftPos + CONTENT_RIGHT, topPos + LIMIT_Y + SMALL_SIZE, TAB_DIM);
        }
        drawToggle(graphics, Component.translatable("gui.wpn.device.bypass"), BYPASS_Y, bypass, true);
    }

    private void drawEnergyBar(GuiGraphicsExtractor graphics, int y, long energy, long capacity, int tint) {
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + BAR_X, topPos + y, 0, BAR_V, BAR_WIDTH, BAR_HEIGHT, 256, 256);
        int filled = capacity <= 0 ? 0 : (int) (FILL_WIDTH * Math.min(energy, capacity) / capacity);
        if (filled > 0) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + BAR_X + 1, topPos + y + 1, FILL_U, FILL_V, filled, FILL_HEIGHT, 256, 256, ARGB.opaque(tint));
        }
    }

    private void drawToggle(GuiGraphicsExtractor graphics, Component label, int y, boolean on, boolean active) {
        graphics.text(font, label, leftPos + STEPPER_LEFT, topPos + y, active ? TEXT : DIM, false);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + TOGGLE_X, topPos + y, TOGGLE_U, on ? TOGGLE_ON_V : TOGGLE_OFF_V, TOGGLE_WIDTH, TOGGLE_HEIGHT, 256, 256);
        if (!active) {
            graphics.fill(leftPos + TOGGLE_X, topPos + y, leftPos + TOGGLE_X + TOGGLE_WIDTH, topPos + y + TOGGLE_HEIGHT, TAB_DIM);
        }
    }

    private void drawStepper(GuiGraphicsExtractor graphics, Component label, int y, Component value) {
        graphics.text(font, label, leftPos + STEPPER_LEFT, topPos + y - LABEL_OFFSET, DIM, false);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + STEPPER_LEFT, topPos + y, MINUS_U, SMALL_V, SMALL_SIZE, SMALL_SIZE, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + STEPPER_RIGHT, topPos + y, PLUS_U, SMALL_V, SMALL_SIZE, SMALL_SIZE, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + STEPPER_FIELD_X, topPos + y, STEPPER_FIELD_U, STEPPER_FIELD_V, STEPPER_FIELD_WIDTH, SMALL_SIZE, 256, 256);
        graphics.text(font, value, leftPos + STEPPER_FIELD_X + (STEPPER_FIELD_WIDTH - font.width(value)) / 2, topPos + y + 2, TEXT, false);
    }

    private void drawButton(GuiGraphicsExtractor graphics, int x, int width, Component label, int color, boolean enabled, int mouseX, int mouseY) {
        boolean over = enabled && isOver(mouseX - leftPos, mouseY - topPos, x, BUTTON_Y, width, BUTTON_HEIGHT);
        int v = over ? BUTTON_HOVER_V : BUTTON_V;
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + x, topPos + BUTTON_Y, 0, v, width - BUTTON_CAP, BUTTON_HEIGHT, 256, 256);
        graphics.blit(RenderPipelines.GUI_TEXTURED, WIDGETS, leftPos + x + width - BUTTON_CAP, topPos + BUTTON_Y, BUTTON_WIDTH - BUTTON_CAP, v, BUTTON_CAP, BUTTON_HEIGHT, 256, 256);
        graphics.text(font, label, leftPos + x + (width - font.width(label)) / 2, topPos + BUTTON_Y + 3, color, false);
        if (!enabled) {
            graphics.fill(leftPos + x, topPos + BUTTON_Y, leftPos + x + width, topPos + BUTTON_Y + BUTTON_HEIGHT, TAB_DIM);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        DeviceEntry entry = tab == TAB_DEVICES ? editingEntry() : null;
        Component shown = entry == null ? title : deviceName(entry);
        graphics.text(font, shown, (imageWidth - font.width(shown)) / 2, TITLE_TEXT_Y - TITLE_BAR_HEIGHT, TEXT, false);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        List<Component> tooltip = tooltipAt(mouseX, mouseY);
        if (!tooltip.isEmpty()) {
            graphics.setComponentTooltipForNextFrame(font, tooltip, mouseX, mouseY);
        }
    }

    private List<Component> tooltipAt(int mouseX, int mouseY) {
        int hovered = tabAt(mouseX, mouseY);
        if (hovered >= 0) {
            return List.of(Component.translatable(TAB_KEYS[tabs()[hovered]]));
        }
        double x = mouseX - leftPos;
        double y = mouseY - topPos;
        if (tab == TAB_SETTINGS && !isCore() && canUse()) {
            DeviceBlockEntity device = menu.device();
            if (device != null) {
                List<Component> stepper = stepperTooltip(x, y, true, device.maxLimit() > 0, device.isBypassLimit());
                if (!stepper.isEmpty()) {
                    return stepper;
                }
            }
        }
        if (tab == TAB_AREA && canUse()) {
            List<Component> area = areaTooltip(x, y);
            if (!area.isEmpty()) {
                return area;
            }
        }
        if (networkListView() && !unlockView() && !creating) {
            List<NetworkEntry> networks = visibleNetworks();
            int row = rowAt(mouseX, mouseY, WELL_Y, VISIBLE_ROWS, scroll, networks.size());
            if (row >= 0 && networks.get(row).locked()) {
                return List.of(Component.translatable("gui.wpn.network.locked"));
            }
        }
        Component exact = Component.translatable("gui.wpn.energy.amount", format(menu.energy()), format(menu.capacity()));
        if (tab == TAB_SETTINGS && isBattery() && canUse() && isOver(x, y, BAR_X, BAR_Y, BAR_WIDTH, BAR_HEIGHT)) {
            return List.of(exact);
        }
        NetworkEntry linked = linkedEntry();
        if (linked == null) {
            return List.of();
        }
        if (tab == TAB_MEMBERS) {
            return membersTooltip(mouseX, mouseY, x, y, linked);
        }
        if (tab == TAB_OVERVIEW) {
            if (isOver(x, y, BAR_X, OVERVIEW_BAR_Y, BAR_WIDTH, BAR_HEIGHT)) {
                return List.of(exact);
            }
            int sample = sampleAt(mouseX, mouseY);
            if (sample >= 0) {
                List<Long> input = menu.inputHistory();
                List<Long> output = menu.outputHistory();
                double seconds = (input.size() - 1 - sample) * NetworkStats.SAMPLE_TICKS / 20.0;
                return List.of(
                        Component.translatable("gui.wpn.overview.in_rate", format(input.get(sample))).withColor(GRAPH_IN),
                        Component.translatable("gui.wpn.overview.out_rate", format(output.get(sample))).withColor(GRAPH_OUT),
                        Component.translatable("gui.wpn.overview.ago", String.format("%.1f", seconds)).withColor(DIM));
            }
        }
        if (tab == TAB_DEVICES && linked.canManage()) {
            DeviceEntry entry = editingEntry();
            if (entry != null) {
                return stepperTooltip(x, y, entry.type() != DeviceEntry.CORE, entry.maxLimit() > 0, entry.bypass());
            }
            List<DeviceEntry> devices = menu.devices();
            int row = rowAt(mouseX, mouseY, WELL_Y, VISIBLE_ROWS, deviceScroll, devices.size());
            if (row >= 0) {
                int rowY = topPos + WELL_Y + 1 + (row - deviceScroll) * ROW_HEIGHT + 1;
                int right = leftPos + WELL_X + WELL_WIDTH - 1;
                if (isOver(mouseX, mouseY, right - ROW_EDIT_OFFSET, rowY, ROW_ICON_SIZE, ROW_ICON_SIZE)) {
                    return List.of(Component.translatable("gui.wpn.devices.edit"));
                }
                if (isOver(mouseX, mouseY, right - ROW_UNLINK_OFFSET, rowY, ROW_ICON_SIZE, ROW_ICON_SIZE)) {
                    return List.of(Component.translatable("gui.wpn.devices.disconnect"));
                }
                return deviceTooltip(devices.get(row));
            }
        }
        return List.of();
    }

    private List<Component> membersTooltip(int mouseX, int mouseY, double x, double y, NetworkEntry linked) {
        if (isOver(x, y, STEPPER_LEFT, SECURITY_Y, CONTENT_RIGHT - STEPPER_LEFT, SMALL_SIZE)) {
            List<Component> lines = new ArrayList<>();
            lines.add(Component.translatable(SECURITY_KEYS[linked.security()] + ".info").withColor(TEXT));
            if (linked.canManage()) {
                lines.add(Component.translatable("gui.wpn.members.security_cycle").withColor(DIM));
            }
            return lines;
        }
        List<MemberEntry> members = menu.members();
        int top = memberTop(linked);
        int row = rowAt(mouseX, mouseY, top, memberRows(linked), memberScroll, members.size());
        if (row < 0) {
            return List.of();
        }
        MemberEntry member = members.get(row);
        int rowY = topPos + top + 1 + (row - memberScroll) * ROW_HEIGHT + 1;
        int right = leftPos + WELL_X + WELL_WIDTH - 1;
        if (canRemove(linked.role(), member.role()) && isOver(mouseX, mouseY, right - ROW_UNLINK_OFFSET, rowY, ROW_ICON_SIZE, ROW_ICON_SIZE)) {
            return List.of(Component.translatable("gui.wpn.members.remove"));
        }
        if (linked.isOwner() && member.role() != WPNNetwork.ROLE_OWNER) {
            return List.of(Component.translatable(member.role() == WPNNetwork.ROLE_ADMIN ? "gui.wpn.members.make_user" : "gui.wpn.members.make_admin"));
        }
        return List.of();
    }

    private List<Component> stepperTooltip(double x, double y, boolean hasPriority, boolean hasLimit, boolean bypass) {
        for (int rowY : new int[]{PRIORITY_Y, LIMIT_Y}) {
            boolean priority = rowY == PRIORITY_Y;
            if (priority ? !hasPriority : !hasLimit || bypass) {
                continue;
            }
            boolean down = isOver(x, y, STEPPER_LEFT, rowY, SMALL_SIZE, SMALL_SIZE);
            boolean up = isOver(x, y, STEPPER_RIGHT, rowY, SMALL_SIZE, SMALL_SIZE);
            if (!down && !up) {
                continue;
            }
            String sign = up ? "+" : "-";
            if (priority) {
                return List.of(
                        Component.translatable("gui.wpn.stepper.click", sign + "1").withColor(TEXT),
                        Component.translatable("gui.wpn.stepper.shift", sign + "10").withColor(DIM));
            }
            return List.of(
                    Component.translatable("gui.wpn.stepper.click", Component.translatable("gui.wpn.energy.rate", sign + format(1_000))).withColor(TEXT),
                    Component.translatable("gui.wpn.stepper.shift", Component.translatable("gui.wpn.energy.rate", sign + format(10_000))).withColor(DIM),
                    Component.translatable("gui.wpn.stepper.control", Component.translatable("gui.wpn.energy.rate", sign + format(100_000))).withColor(DIM));
        }
        return List.of();
    }

    private List<Component> deviceTooltip(DeviceEntry entry) {
        List<Component> lines = new ArrayList<>();
        lines.add(deviceName(entry).copy().withColor(TEXT));
        lines.add(Component.translatable("gui.wpn.devices.position", entry.pos().getX(), entry.pos().getY(), entry.pos().getZ()).withColor(DIM));
        if (minecraft != null && minecraft.level != null && !entry.dimension().equals(minecraft.level.dimension())) {
            lines.add(Component.translatable("gui.wpn.devices.dimension", entry.dimension().identifier().toString()).withColor(DIM));
        }
        switch (entry.type()) {
            case DeviceEntry.PLUG -> {
                lines.add(Component.translatable("gui.wpn.devices.input", format(entry.transfer())).withColor(GRAPH_IN));
                lines.add(Component.translatable("gui.wpn.devices.buffer", format(entry.stored())).withColor(DIM));
            }
            case DeviceEntry.POINT -> lines.add(Component.translatable("gui.wpn.devices.output", format(entry.transfer())).withColor(GRAPH_OUT));
            case DeviceEntry.MAST -> {
                lines.add(Component.translatable("gui.wpn.devices.output", format(entry.transfer())).withColor(GRAPH_OUT));
                lines.add(Component.translatable("gui.wpn.devices.targets", entry.stored()).withColor(DIM));
                lines.add(Component.translatable("gui.wpn.devices.area",
                        MastBlockEntity.unpackArea(entry.area(), Direction.DOWN), MastBlockEntity.unpackArea(entry.area(), Direction.UP),
                        MastBlockEntity.unpackArea(entry.area(), Direction.NORTH), MastBlockEntity.unpackArea(entry.area(), Direction.SOUTH),
                        MastBlockEntity.unpackArea(entry.area(), Direction.WEST), MastBlockEntity.unpackArea(entry.area(), Direction.EAST)).withColor(DIM));
            }
            case DeviceEntry.BATTERY -> {
                lines.add(Component.translatable("gui.wpn.devices.throughput", format(entry.transfer())).withColor(DIM));
                lines.add(Component.translatable("gui.wpn.devices.stored", format(entry.stored())).withColor(DIM));
            }
            default -> {
            }
        }
        if (entry.type() != DeviceEntry.CORE) {
            lines.add(Component.translatable("gui.wpn.devices.priority", entry.priority()).withColor(DIM));
        }
        if (entry.maxLimit() > 0) {
            Component limit = entry.bypass() ? Component.translatable("gui.wpn.device.bypassed") : Component.translatable("gui.wpn.energy.rate", format(entry.limit()));
            lines.add(Component.translatable("gui.wpn.devices.limit", limit).withColor(DIM));
        }
        lines.add(Component.translatable("gui.wpn.devices.chunk", Component.translatable(entry.chunkLoading() ? "gui.wpn.devices.on" : "gui.wpn.devices.off")).withColor(DIM));
        return lines;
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
            boolean handled = switch (tab) {
                case TAB_SETTINGS -> isCore() ? clickCoreSettings(event.x(), event.y(), x, y, armed) : clickSettings(x, y);
                case TAB_NETWORK -> clickNetworkView(event.x(), event.y(), x, y);
                case TAB_DEVICES -> canManage() && (editingEntry() != null ? clickEditor(x, y) : clickDevices(event.x(), event.y()));
                case TAB_MEMBERS -> clickMembers(event.x(), event.y(), x, y);
                case TAB_CHARGING -> canManage() && clickCharging(x, y);
                case TAB_AREA -> clickArea(x, y);
                default -> false;
            };
            if (handled) {
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    private boolean clickNetworkView(double mouseX, double mouseY, double x, double y) {
        if (unlockView()) {
            return clickUnlock(x, y);
        }
        if (creating) {
            return clickCreate(x, y);
        }
        return clickNetworks(mouseX, mouseY, x, y);
    }

    private boolean clickNetworks(double mouseX, double mouseY, double x, double y) {
        List<NetworkEntry> networks = visibleNetworks();
        int row = rowAt(mouseX, mouseY, WELL_Y, VISIBLE_ROWS, scroll, networks.size());
        if (row >= 0) {
            NetworkEntry entry = networks.get(row);
            if (entry.locked()) {
                unlocking = entry.id();
                unlockFailed = false;
                unlockWait = 0;
                if (passwordBox != null) {
                    passwordBox.setValue("");
                }
                updateBoxes();
                playClick();
            } else if (isCore() && entry.id() == linkedId()) {
                closeBrowser();
            } else {
                press(DeviceMenu.BUTTON_LINK + entry.id());
            }
            return true;
        }
        if (isCore() && linkedId() != -1) {
            return clickBrowseButtons(x, y);
        }
        if (!isOver(x, y, BUTTON_CENTER_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
            return false;
        }
        if (isCore()) {
            startCreate();
            return true;
        }
        if (linkedId() != -1 && canUse()) {
            press(DeviceMenu.BUTTON_UNLINK);
            return true;
        }
        return false;
    }

    private boolean clickBrowseButtons(double x, double y) {
        if (isOver(x, y, SLOT_X[0], BUTTON_Y, SLOT_BUTTON_WIDTH, BUTTON_HEIGHT)) {
            startCreate();
            return true;
        }
        if (isOver(x, y, SLOT_X[1], BUTTON_Y, SLOT_BUTTON_WIDTH, BUTTON_HEIGHT)) {
            press(DeviceMenu.BUTTON_UNLINK);
            return true;
        }
        if (isOver(x, y, SLOT_X[2], BUTTON_Y, SLOT_BUTTON_WIDTH, BUTTON_HEIGHT)) {
            closeBrowser();
            return true;
        }
        return false;
    }

    private void startCreate() {
        creating = true;
        name = "";
        colorIndex = 0;
        if (nameBox != null) {
            nameBox.setValue("");
        }
        updateBoxes();
        playClick();
    }

    private void closeBrowser() {
        browsing = false;
        loadNetworkFields();
        updateBoxes();
        playClick();
    }

    private boolean clickUnlock(double x, double y) {
        if (isOver(x, y, BUTTON_LEFT_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
            sendUnlock();
            return true;
        }
        if (isOver(x, y, BUTTON_RIGHT_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
            unlocking = -1;
            updateBoxes();
            playClick();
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
            updateBoxes();
            playClick();
            return true;
        }
        return false;
    }

    private boolean clickCoreSettings(double mouseX, double mouseY, double x, double y, boolean armed) {
        if (linkedId() == -1 || browsing) {
            return clickNetworkView(mouseX, mouseY, x, y);
        }
        if (!canManage()) {
            return false;
        }
        if (toggleHit(x, y, CORE_CHUNK_Y)) {
            press(DeviceMenu.BUTTON_CHUNK);
            return true;
        }
        if (clickSwatch(x, y)) {
            return true;
        }
        if (isOver(x, y, SLOT_X[0], BUTTON_Y, SLOT_BUTTON_WIDTH, BUTTON_HEIGHT)) {
            save();
            return true;
        }
        if (isOver(x, y, SLOT_X[1], BUTTON_Y, SLOT_BUTTON_WIDTH, BUTTON_HEIGHT)) {
            browsing = true;
            scroll = 0;
            updateBoxes();
            playClick();
            return true;
        }
        NetworkEntry entry = linkedEntry();
        if (entry != null && entry.isOwner() && isOver(x, y, SLOT_X[2], BUTTON_Y, SLOT_BUTTON_WIDTH, BUTTON_HEIGHT)) {
            if (armed) {
                press(DeviceMenu.BUTTON_DELETE);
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
        DeviceBlockEntity device = menu.device();
        if (device == null || !canUse()) {
            return false;
        }
        int action = settingsAction(x, y, device.maxLimit() > 0, device.isBypassLimit(), true);
        if (action >= 0) {
            press(action);
            return true;
        }
        return false;
    }

    private boolean clickEditor(double x, double y) {
        DeviceEntry entry = editingEntry();
        if (entry == null) {
            return false;
        }
        if (isOver(x, y, BUTTON_CENTER_X, BUTTON_Y, BUTTON_WIDTH, BUTTON_HEIGHT)) {
            editing = null;
            playClick();
            return true;
        }
        int action = settingsAction(x, y, entry.maxLimit() > 0, entry.bypass(), entry.type() != DeviceEntry.CORE);
        if (action >= 0) {
            remote(entry, action);
            return true;
        }
        return false;
    }

    private int settingsAction(double x, double y, boolean hasLimit, boolean bypass, boolean hasPriority) {
        boolean shift = minecraft != null && minecraft.hasShiftDown();
        boolean control = minecraft != null && minecraft.hasControlDown();
        if (hasPriority && isOver(x, y, STEPPER_LEFT, PRIORITY_Y, SMALL_SIZE, SMALL_SIZE)) {
            return shift ? DeviceMenu.BUTTON_PRIORITY_DOWN_TEN : DeviceMenu.BUTTON_PRIORITY_DOWN;
        }
        if (hasPriority && isOver(x, y, STEPPER_RIGHT, PRIORITY_Y, SMALL_SIZE, SMALL_SIZE)) {
            return shift ? DeviceMenu.BUTTON_PRIORITY_UP_TEN : DeviceMenu.BUTTON_PRIORITY_UP;
        }
        if (hasLimit) {
            int step = (control ? 2 : shift ? 1 : 0) * 2;
            if (!bypass && isOver(x, y, STEPPER_LEFT, LIMIT_Y, SMALL_SIZE, SMALL_SIZE)) {
                return DeviceMenu.BUTTON_LIMIT_DOWN + step;
            }
            if (!bypass && isOver(x, y, STEPPER_RIGHT, LIMIT_Y, SMALL_SIZE, SMALL_SIZE)) {
                return DeviceMenu.BUTTON_LIMIT_UP + step;
            }
            if (toggleHit(x, y, BYPASS_Y)) {
                return DeviceMenu.BUTTON_BYPASS;
            }
        }
        if (toggleHit(x, y, CHUNK_Y)) {
            return DeviceMenu.BUTTON_CHUNK;
        }
        return -1;
    }

    private boolean clickDevices(double mouseX, double mouseY) {
        List<DeviceEntry> devices = menu.devices();
        int row = rowAt(mouseX, mouseY, WELL_Y, VISIBLE_ROWS, deviceScroll, devices.size());
        if (row < 0) {
            return false;
        }
        DeviceEntry entry = devices.get(row);
        int rowY = topPos + WELL_Y + 1 + (row - deviceScroll) * ROW_HEIGHT + 1;
        int right = leftPos + WELL_X + WELL_WIDTH - 1;
        if (isOver(mouseX, mouseY, right - ROW_EDIT_OFFSET, rowY, ROW_ICON_SIZE, ROW_ICON_SIZE)) {
            editing = entry;
            playClick();
            return true;
        }
        if (isOver(mouseX, mouseY, right - ROW_UNLINK_OFFSET, rowY, ROW_ICON_SIZE, ROW_ICON_SIZE)) {
            remote(entry, DeviceMenu.BUTTON_UNLINK);
            return true;
        }
        return false;
    }

    private boolean clickMembers(double mouseX, double mouseY, double x, double y) {
        NetworkEntry entry = linkedEntry();
        if (entry == null || !entry.canManage()) {
            return false;
        }
        if (isOver(x, y, STEPPER_LEFT, SECURITY_Y, SMALL_SIZE, SMALL_SIZE)) {
            press(DeviceMenu.BUTTON_SECURITY_DOWN);
            return true;
        }
        if (isOver(x, y, STEPPER_RIGHT, SECURITY_Y, SMALL_SIZE, SMALL_SIZE)) {
            press(DeviceMenu.BUTTON_SECURITY_UP);
            return true;
        }
        List<MemberEntry> members = menu.members();
        int top = memberTop(entry);
        int row = rowAt(mouseX, mouseY, top, memberRows(entry), memberScroll, members.size());
        if (row < 0) {
            return false;
        }
        MemberEntry member = members.get(row);
        int rowY = topPos + top + 1 + (row - memberScroll) * ROW_HEIGHT + 1;
        int right = leftPos + WELL_X + WELL_WIDTH - 1;
        if (canRemove(entry.role(), member.role()) && isOver(mouseX, mouseY, right - ROW_UNLINK_OFFSET, rowY, ROW_ICON_SIZE, ROW_ICON_SIZE)) {
            sendMemberAction(member, MemberActionPayload.REMOVE);
            return true;
        }
        if (entry.isOwner() && member.role() != WPNNetwork.ROLE_OWNER) {
            sendMemberAction(member, MemberActionPayload.TOGGLE_ADMIN);
            return true;
        }
        return false;
    }

    private boolean clickCharging(double x, double y) {
        if (toggleHit(x, y, CHARGE_ENABLED_Y)) {
            press(DeviceMenu.BUTTON_CHARGING);
            return true;
        }
        for (int i = 0; i < CHARGE_SLOT_Y.length; i++) {
            if (toggleHit(x, y, CHARGE_SLOT_Y[i])) {
                press(DeviceMenu.BUTTON_CHARGING + i + 1);
                return true;
            }
        }
        return false;
    }

    private boolean toggleHit(double x, double y, int rowY) {
        return isOver(x, y, STEPPER_LEFT, rowY - 2, CONTENT_RIGHT - STEPPER_LEFT, TOGGLE_HEIGHT + 4);
    }

    private int selectedColor() {
        return colorIndex >= 0 ? PRESETS[colorIndex] : customColor;
    }

    private void submit() {
        ClientPacketDistributor.sendToServer(new CreateNetworkPayload(menu.containerId, name, selectedColor()));
        creating = false;
        updateBoxes();
        playClick();
    }

    private void save() {
        ClientPacketDistributor.sendToServer(new UpdateNetworkPayload(menu.containerId, name, selectedColor()));
        playClick();
    }

    private void sendUnlock() {
        if (passwordBox == null || unlocking == -1) {
            return;
        }
        ClientPacketDistributor.sendToServer(new UnlockPayload(menu.containerId, unlocking, passwordBox.getValue()));
        passwordBox.setValue("");
        unlockFailed = false;
        unlockWait = UNLOCK_WAIT_TICKS;
        playClick();
    }

    private void sendPassword() {
        if (passwordBox == null) {
            return;
        }
        ClientPacketDistributor.sendToServer(new PasswordPayload(menu.containerId, passwordBox.getValue()));
        passwordBox.setValue("");
        setFocused(null);
        playClick();
    }

    private void sendAddMember() {
        if (addBox == null || addBox.getValue().isBlank()) {
            return;
        }
        ClientPacketDistributor.sendToServer(new AddMemberPayload(menu.containerId, addBox.getValue()));
        addBox.setValue("");
        playClick();
    }

    private void sendMemberAction(MemberEntry member, int action) {
        ClientPacketDistributor.sendToServer(new MemberActionPayload(menu.containerId, member.id(), action));
        playClick();
    }

    private void remote(DeviceEntry entry, int action) {
        ClientPacketDistributor.sendToServer(new DeviceActionPayload(menu.containerId, entry.dimension(), entry.pos(), action));
        playClick();
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (getFocused() instanceof EditBox box && box.visible && event.key() != GLFW.GLFW_KEY_ESCAPE) {
            if (event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_KP_ENTER) {
                if (box == nameBox) {
                    if (creating) {
                        submit();
                    } else {
                        save();
                    }
                } else if (box == passwordBox) {
                    if (unlockView()) {
                        sendUnlock();
                    } else {
                        sendPassword();
                    }
                } else if (box == addBox) {
                    sendAddMember();
                }
                return true;
            }
            box.keyPressed(event);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int step = (int) Math.signum(scrollY);
        if (networkListView() && !unlockView()) {
            scroll = Mth.clamp(scroll - step, 0, Math.max(0, visibleNetworks().size() - VISIBLE_ROWS));
            return true;
        }
        if (tab == TAB_DEVICES && editingEntry() == null) {
            deviceScroll = Mth.clamp(deviceScroll - step, 0, Math.max(0, menu.devices().size() - VISIBLE_ROWS));
            return true;
        }
        NetworkEntry entry = linkedEntry();
        if (tab == TAB_MEMBERS && entry != null) {
            memberScroll = Mth.clamp(memberScroll - step, 0, Math.max(0, menu.members().size() - memberRows(entry)));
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
        return entryById(linkedId());
    }

    private @Nullable NetworkEntry entryById(int id) {
        if (id == -1) {
            return null;
        }
        for (NetworkEntry entry : menu.networks()) {
            if (entry.id() == id) {
                return entry;
            }
        }
        return null;
    }

    private @Nullable DeviceEntry editingEntry() {
        if (editing == null) {
            return null;
        }
        for (DeviceEntry entry : menu.devices()) {
            if (entry.sameDevice(editing)) {
                return entry;
            }
        }
        editing = null;
        return null;
    }

    private static ItemStack stackFor(int type) {
        return new ItemStack(blockFor(type));
    }

    private static Block blockFor(int type) {
        return switch (type) {
            case DeviceEntry.CORE -> WPNBlocks.CORE.get();
            case DeviceEntry.PLUG -> WPNBlocks.PLUG.get();
            case DeviceEntry.BATTERY -> WPNBlocks.BATTERY.get();
            case DeviceEntry.MAST -> WPNBlocks.MAST.get();
            default -> WPNBlocks.POINT.get();
        };
    }

    private static Component deviceName(DeviceEntry entry) {
        MutableComponent name = blockFor(entry.type()).getName();
        return entry.count() > 1 ? Component.translatable("gui.wpn.devices.count", name, entry.count()) : name;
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

    private int rowAt(double mouseX, double mouseY, int top, int rows, int offset, int size) {
        double x = mouseX - leftPos - WELL_X - 1;
        double y = mouseY - topPos - top - 1;
        if (x < 0 || x >= WELL_WIDTH - 2 || y < 0) {
            return -1;
        }
        int row = (int) (y / ROW_HEIGHT);
        int index = offset + row;
        return row < rows && index < size ? index : -1;
    }

    private int sampleAt(double mouseX, double mouseY) {
        if (tab != TAB_OVERVIEW || linkedEntry() == null) {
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