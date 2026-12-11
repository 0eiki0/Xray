package fr.atesab.xray.screen;

import fr.atesab.xray.XrayMain;
import fr.atesab.xray.config.LocationConfig;
import fr.atesab.xray.config.LocationFormatTool;
import fr.atesab.xray.utils.XrayUtils;
import fr.atesab.xray.widget.XrayButton;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Location HUD config screen, the format is edited line by line
 */
public class XrayLocationConfig extends XrayScreen {
    private static final int MAX_LINES = 20;
    private static final int MAX_VISIBLE_LINES = 10;
    private static final int LINE_HEIGHT = 20;

    private final List<String> lines;
    private final List<EditBox> boxes = new ArrayList<>();
    private int focusedLine = 0;
    private int cursor = 0;
    private int scroll = 0;
    private int linesTop;

    public XrayLocationConfig(Screen parent) {
        super(Component.translatable("x13.mod.showloc"), parent);
        lines = XrayMain.getMod().getConfig().getLocationConfig().getFormatLines();
    }

    private LocationConfig getLocationConfig() {
        return XrayMain.getMod().getConfig().getLocationConfig();
    }

    private void syncConfig() {
        getLocationConfig().setFormatLines(lines);
    }

    private int getVisibleLines() {
        // keep the space for the other components
        int fit = (height - 170) / LINE_HEIGHT;
        return Math.max(1, Math.min(MAX_VISIBLE_LINES, fit));
    }

    private void clampScroll() {
        int visible = getVisibleLines();
        if (focusedLine < scroll) {
            scroll = focusedLine;
        } else if (focusedLine >= scroll + visible) {
            scroll = focusedLine - visible + 1;
        }
        scroll = Math.max(0, Math.min(scroll, lines.size() - visible));
    }

    /**
     * split the lines containing a line feed option, can happen if the user is typing it
     *
     * @return if a line was split
     */
    private boolean splitLines() {
        boolean split = false;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            int idx = line.indexOf(LocationConfig.LINE_SEPARATOR);
            if (idx != -1) {
                String[] parts = line.split(Pattern.quote(LocationConfig.LINE_SEPARATOR), -1);
                lines.set(i, parts[0]);
                for (int j = 1; j < parts.length; j++) {
                    lines.add(i + j, parts[j]);
                }
                focusedLine = i + parts.length - 1;
                cursor = 0;
                split = true;
                i += parts.length - 1;
            }
        }
        return split;
    }

    private void insertFormatText(String text) {
        if (lines.isEmpty()) {
            lines.add("");
        }
        focusedLine = Math.max(0, Math.min(focusedLine, lines.size() - 1));
        String line = lines.get(focusedLine);
        int pos = Math.max(0, Math.min(cursor, line.length()));

        if (text.equals(LocationConfig.LINE_SEPARATOR)) {
            if (lines.size() >= MAX_LINES) {
                return;
            }
            lines.set(focusedLine, line.substring(0, pos));
            lines.add(focusedLine + 1, line.substring(pos));
            focusedLine++;
            cursor = 0;
        } else {
            lines.set(focusedLine, line.substring(0, pos) + text + line.substring(pos));
            cursor = pos + text.length();
        }
        syncConfig();
    }

    @Override
    protected void init() {
        LocationConfig cfg = getLocationConfig();
        boxes.clear();

        if (lines.isEmpty()) {
            lines.add("");
        }
        focusedLine = Math.max(0, Math.min(focusedLine, lines.size() - 1));
        clampScroll();

        int visible = getVisibleLines();
        int shownLines = Math.min(visible, lines.size());
        // toggles + lines + buttons + hint + hud + done
        int totalHeight = 24 + 4 + shownLines * LINE_HEIGHT + 4 + 24 + 14 + 24 + 28;
        int top = Math.max(font.lineHeight + 8, height / 2 - totalHeight / 2);
        int cx = width / 2;

        addRenderableWidget(XrayButton.builder(
                XrayUtils.getToggleable(cfg.isEnabled(), "x13.mod.location"), b -> {
                    cfg.setEnabled(!cfg.isEnabled());
                    b.setMessage(XrayUtils.getToggleable(cfg.isEnabled(), "x13.mod.location"));
                }).bounds(cx - 100, top, 98, 20).build());

        addRenderableWidget(XrayButton.builder(
                XrayUtils.getToggleable(cfg.isShowMode(), "x13.mod.location.showmodes"), b -> {
                    cfg.setShowMode(!cfg.isShowMode());
                    b.setMessage(XrayUtils.getToggleable(cfg.isShowMode(), "x13.mod.location.showmodes"));
                }).bounds(cx + 2, top, 98, 20).build());

        linesTop = top + 28;

        EditBox focusedBox = null;
        for (int row = 0; row < shownLines; row++) {
            int index = scroll + row;
            int y = linesTop + row * LINE_HEIGHT;

            EditBox box = new EditBox(font, cx - 98, y + 2, 172, 16, Component.literal(""));
            box.setMaxLength(256);
            box.setValue(lines.get(index));
            box.setResponder(value -> {
                lines.set(index, value);
                focusedLine = index;
                cursor = box.getCursorPosition();
                if (splitLines()) {
                    syncConfig();
                    rebuildWidgets();
                    return;
                }
                syncConfig();
            });
            if (index == focusedLine) {
                box.moveCursorTo(Math.max(0, Math.min(cursor, box.getValue().length())), false);
                focusedBox = box;
            }
            boxes.add(box);
            addRenderableWidget(box);

            Button remove = XrayButton.builder(Component.literal("✕").withStyle(ChatFormatting.RED), b -> {
                if (lines.size() <= 1) {
                    lines.set(0, "");
                } else {
                    lines.remove(index);
                }
                if (focusedLine >= index && focusedLine > 0) {
                    focusedLine--;
                }
                cursor = 0;
                syncConfig();
                rebuildWidgets();
            }).bounds(cx + 80, y, 20, 20).build();
            addRenderableWidget(remove);
        }

        if (lines.size() > visible) {
            Button up = XrayButton.builder(Component.literal("▲"), b -> {
                focusedLine = Math.max(0, scroll - 1);
                cursor = 0;
                rebuildWidgets();
            }).bounds(cx + 104, linesTop, 20, 20).build();
            up.active = scroll > 0;
            addRenderableWidget(up);

            Button down = XrayButton.builder(Component.literal("▼"), b -> {
                focusedLine = Math.min(lines.size() - 1, scroll + visible);
                cursor = 0;
                rebuildWidgets();
            }).bounds(cx + 104, linesTop + (shownLines - 1) * LINE_HEIGHT, 20, 20).build();
            down.active = scroll + visible < lines.size();
            addRenderableWidget(down);
        }

        int y = linesTop + shownLines * LINE_HEIGHT + 4;

        Button addLine = XrayButton.builder(Component.translatable("x13.mod.location.addLine"), b -> {
            if (lines.size() >= MAX_LINES) {
                return;
            }
            focusedLine = Math.min(focusedLine + 1, lines.size());
            lines.add(focusedLine, "");
            cursor = 0;
            syncConfig();
            rebuildWidgets();
        }).bounds(cx - 100, y, 64, 20).build();
        addLine.active = lines.size() < MAX_LINES;
        addRenderableWidget(addLine);

        addRenderableWidget(XrayButton.builder(
                Component.translatable("x13.mod.location.option"),
                btn -> minecraft.gui.setScreen(new EnumSelector<>(
                        Component.translatable("x13.mod.location.option"), this,
                        LocationFormatTool.values()) {
                    @Override
                    protected void select(LocationFormatTool e) {
                        insertFormatText(e.getOption());
                    }
                })).bounds(cx - 32, y, 64, 20).build());

        addRenderableWidget(XrayButton.builder(
                Component.translatable("x13.mod.location.reset"), btn -> {
                    lines.clear();
                    lines.addAll(List.of(LocationConfig.DEFAULT_FORMAT.split(Pattern.quote(LocationConfig.LINE_SEPARATOR), -1)));
                    focusedLine = 0;
                    cursor = 0;
                    scroll = 0;
                    syncConfig();
                    rebuildWidgets();
                }).bounds(cx + 36, y, 64, 20).build());

        y += 24 + 14;

        addRenderableWidget(XrayButton.builder(
                Component.translatable("x13.mod.location.hud"),
                btn -> minecraft.gui.setScreen(new XrayLocationConfigBoxScreen(this)))
                .bounds(cx - 100, y, 200, 20).build());

        addRenderableWidget(XrayButton.builder(Component.translatable("gui.done"),
                btn -> {
                    save();
                    minecraft.gui.setScreen(parent);
                }).bounds(cx - 100, y + 28, 200, 20).build());

        if (focusedBox != null) {
            setInitialFocus(focusedBox);
        }

        super.init();
    }

    @Override
    public void tick() {
        super.tick();
        // remember the focused line/cursor to insert the options at the right place
        for (int i = 0; i < boxes.size(); i++) {
            EditBox box = boxes.get(i);
            if (box.isFocused()) {
                focusedLine = scroll + i;
                cursor = box.getCursorPosition();
                break;
            }
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        extractTransparentBackground(context);
        int cx = width / 2;
        context.centeredText(font, Component.translatable("x13.mod.location"), cx,
                linesTop - 28 - font.lineHeight - 4, 0xffffffff);

        // line numbers
        for (int row = 0; row < boxes.size(); row++) {
            String number = (scroll + row + 1) + ":";
            context.text(font, number, cx - 102 - font.width(number),
                    linesTop + row * LINE_HEIGHT + 10 - font.lineHeight / 2, 0xffaaaaaa, false);
        }

        // format hint
        int shownLines = boxes.size();
        int hintY = linesTop + shownLines * LINE_HEIGHT + 4 + 24 + 2;
        context.centeredText(font, Component.translatable("x13.mod.location.formatHint"), cx, hintY, 0xff888888);

        super.extractRenderState(context);
    }

    protected void save() {
        // unimplemenets. save code is in XrayMenu.
    }
}
