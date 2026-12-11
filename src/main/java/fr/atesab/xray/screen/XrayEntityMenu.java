package fr.atesab.xray.screen;

import fr.atesab.xray.color.BlockEntityTypeIcon;
import fr.atesab.xray.color.EntityTypeIcon;
import fr.atesab.xray.color.EnumElement;
import fr.atesab.xray.config.ESPConfig;
import fr.atesab.xray.utils.GuiUtils;
import fr.atesab.xray.widget.XrayButton;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class XrayEntityMenu extends Screen {
    public record EntityUnion(EntityType<?> type, BlockEntityType<?> blockType, String text) implements EnumElement {
        EntityUnion(EntityType<?> type) {
            this(type, null, computeText(type, null));
        }

        EntityUnion(BlockEntityType<?> blockType) {
            this(null, blockType, computeText(null, blockType));
        }

        @Override
        public ItemStack getIcon() {
            if (type != null) {
                return EntityTypeIcon.getIcon(type);
            } else {
                return BlockEntityTypeIcon.getIcon(blockType);
            }
        }

        @Override
        public Component getTitle() {
            return Component.translatable(text());
        }

        static String computeText(EntityType<?> type, BlockEntityType<?> blockType) {
            if (type != null) {
                return type.getDescriptionId();
            } else {
                Identifier id = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(blockType);
                if (id == null) {
                    return blockType.getClass().getCanonicalName();
                }
                return id.toLanguageKey();
            }
        }
    }

    private static final Component ADD = Component.literal("+").withStyle(ChatFormatting.GREEN);
    private static final Component REPLACE = Component.translatable("x13.mod.menu.replace")
            .withStyle(ChatFormatting.YELLOW);
    private static final Component DELETE = Component.translatable("x13.mod.menu.delete")
            .withStyle(ChatFormatting.RED);
    private final Screen parent;
    private final ESPConfig mode;
    private final List<EntityUnion> config;
    private final List<EntityUnion> visible = new ArrayList<>();
    private EditBox searchBar;
    private Button nextPage;
    private Button lastPage;
    private int elementByPage = 1;
    private int elementsX = 1;
    private int elementsY = 1;
    private int page = 0;

    public XrayEntityMenu(Screen parent, ESPConfig mode) {
        super(Component.literal(mode.getName()));
        this.mode = mode;
        this.parent = parent;
        this.config = new ArrayList<>();
        this.config.addAll(mode.getEntities().getObjects().stream().map(EntityUnion::new).toList());
        this.config.addAll(mode.getBlockEntities().getObjects().stream().map(EntityUnion::new).toList());
    }

    @Override
    protected void init() {
        int sizeX = Math.min(width, 400);
        int sizeY = Math.min(height - 48, 400);

        elementsX = sizeX / 18;
        elementsY = sizeY / 18;
        elementByPage = elementsX * elementsY;

        int pageTop = height / 2 - sizeY / 2 - 24;
        int pageBottom = height / 2 + sizeY / 2 + 2;

        searchBar = new EditBox(font, width / 2 - sizeX / 2, pageTop + 2, sizeX, 16,
                Component.literal("")) {
            @Override
            public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
                double mouseX = event.x();
                double mouseY = event.y();
                int button = event.button();
                if (button == 1 && mouseX >= this.getX() && mouseX <= this.getX() + this.width && mouseY >= this.getY()
                        && mouseY <= this.getY() + this.height) {
                    setValue("");
                    return true;
                }
                return super.mouseClicked(event, doubleClick);
            }

            @Override
            public void setValue(String text) {
                super.setValue(text);
                updateSearch();
            }

            @Override
            public boolean keyPressed(KeyEvent event) {
                if (super.keyPressed(event)) {
                    updateSearch();
                    return true;
                }
                return false;
            }

            @Override
            public boolean charTyped(CharacterEvent event) {
                if (super.charTyped(event)) {
                    updateSearch();
                    return true;
                }
                return false;
            }
        };

        lastPage = XrayButton.builder(Component.literal("<-"), button -> {
            page--;
            updateArrows();
        }).bounds(width / 2 - 126, pageBottom, 20, 20).build();

        Button doneBtn = XrayButton.builder(Component.translatable("gui.done"), button -> {
            mode.getEntities().setObjects(config.stream().map(EntityUnion::type).filter(Objects::nonNull).toList());
            mode.getBlockEntities().setObjects(config.stream().map(EntityUnion::blockType).filter(Objects::nonNull).toList());
            minecraft.gui.setScreen(parent);
        }).bounds(width / 2 - 102, pageBottom, 100, 20).build();

        Button cancelBtn = XrayButton.builder(Component.translatable("gui.cancel"), button -> minecraft.gui.setScreen(parent)).bounds(width / 2 + 2, pageBottom, 100, 20).build();

        nextPage = XrayButton.builder(Component.literal("->"), button -> {
            page++;
            updateArrows();
        }).bounds(width / 2 + 106, pageBottom, 20, 20).build();

        addWidget(searchBar);
        addRenderableWidget(lastPage);
        addRenderableWidget(doneBtn);
        addRenderableWidget(cancelBtn);
        addRenderableWidget(nextPage);

        updateArrows();
        updateSearch();

        setFocused(searchBar);
    }

    public void updateArrows() {
        nextPage.active = (page + 1) * elementByPage < visible.size() + 1; // have last page (+1 = next button)
        lastPage.active = page * elementByPage > 0; // have next page
    }

    public void updateSearch() {
        String query = searchBar.getValue().toLowerCase();
        visible.clear();
        config.stream().filter(block -> I18n.get(block.text()).toLowerCase().contains(query))
                .forEach(visible::add);
        page = Math.min(visible.size(), page);
        updateArrows();
    }

    public List<EntityUnion> getView() {
        return visible.subList(page * elementByPage, Math.min((page + 1) * elementByPage, visible.size()));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        int mouseX = context.mouseX();
        int mouseY = context.mouseY();
        float partialTick = context.partialTicks();
        extractTransparentBackground(context);
        searchBar.extractRenderState(context);

        int left = width / 2 - elementsX * 18 / 2;
        int top = height / 2 - elementsY * 18 / 2;

        List<EntityUnion> view = getView();
        ItemStack hovered = null;
        EntityUnion hoveredBlock = null;
        int i;
        for (i = 0; i < view.size(); i++) {
            EntityUnion et = view.get(i);
            int x = left + (i % elementsX) * 18;
            int y = top + (i / elementsX) * 18;

            int color;
            ItemStack stack = et.getIcon();

            if (hovered == null && mouseX >= x && mouseX <= x + 18 && mouseY >= y && mouseY <= y + 18) {
                color = 0x446666ff;
                hovered = stack;
                hoveredBlock = et;
            } else {
                color = 0x44666699;
            }

            context.fill(x, y, x + 18, y + 18, color);
            GuiUtils.renderItemIdentity(context, stack, x + 1, y + 1);
        }
        // add [+] button
        int x = left + (i % elementsX) * 18;
        int y = top + (i / elementsX) * 18;

        int color;

        if (hovered == null && mouseX >= x && mouseX <= x + 18 && mouseY >= y && mouseY <= y + 18) {
            color = 0x4466ff66;
        } else {
            color = 0x44669966;
        }

        context.fill(x, y, x + 18, y + 18, color);
        context.text(font, ADD, x + 18 / 2 - font.width(ADD) / 2,
                y + 18 / 2 - font.lineHeight / 2, color, true);

        super.extractRenderState(context);

        if (hovered != null) {
            context.setComponentTooltipForNextFrame(font,
                    Arrays.asList(Component.translatable(hoveredBlock.text()), REPLACE, DELETE),
                    mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (super.mouseClicked(event, doubleClick))
            return true;

        int left = width / 2 - elementsX * 18 / 2;
        int top = height / 2 - elementsY * 18 / 2;

        List<EntityUnion> view = getView();
        int i;
        for (i = 0; i < view.size(); i++) {
            EntityUnion b = view.get(i);
            int x = left + (i % elementsX) * 18;
            int y = top + (i / elementsX) * 18;
            if (mouseX >= x && mouseX <= x + 18 && mouseY >= y && mouseY <= y + 18) {
                if (button == 0) { // left click: replace
                    minecraft.gui.setScreen(new EntitySelector(this) {
                        @Override
                        protected void select(EntityUnion selection) {
                            int index = config.indexOf(b);
                            if (index == -1) { // wtf?
                                config.add(selection);
                            } else {
                                config.set(index, selection);
                            }
                            updateSearch();
                        }
                    });
                    return true;
                }
                if (button == 1) { // right click: delete
                    config.remove(b);
                    updateSearch();
                    return true;
                }
                return false;
            }
        }
        int x = left + (i % elementsX) * 18;
        int y = top + (i / elementsX) * 18;
        if (button == 0 && mouseX >= x && mouseX <= x + 18 && mouseY >= y && mouseY <= y + 18) {
            // add
            minecraft.gui.setScreen(new EntitySelector(this) {
                @Override
                protected void select(EntityUnion selection) {
                    config.add(selection);
                    updateSearch();
                }
            });
            return true;
        }
        return false;
    }

    @Override
    protected void extractBlurredBackground(GuiGraphicsExtractor graphics) {

    }
}
