package fr.atesab.xray.screen;

import fr.atesab.xray.utils.GuiUtils;
import fr.atesab.xray.widget.XrayButton;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public abstract class BlockSelector extends Screen {
    private final Screen parent;
    private final List<Block> blocks;
    private final List<Block> visible = new ArrayList<>();
    private EditBox searchBar;
    private Button nextPage;
    private Button lastPage;
    private int elementByPage = 1;
    private int elementsX = 1;
    private int elementsY = 1;
    private int page = 0;

    public BlockSelector(Screen parent) {
        super(Component.translatable("x13.mod.menu.selector"));
        this.parent = parent;
        blocks = new ArrayList<>();
        BuiltInRegistries.BLOCK.forEach(blocks::add);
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
        }).bounds(width / 2 - 124, pageBottom, 20, 20).build();

        Button cancelBtn = XrayButton.builder(Component.translatable("gui.cancel"), button -> minecraft.gui.setScreen(parent)).bounds(width / 2 - 100, pageBottom, 200, 20).build();

        nextPage = XrayButton.builder(Component.literal("->"), button -> {
            page++;
            updateArrows();
        }).bounds(width / 2 + 104, pageBottom, 20, 20).build();

        addWidget(searchBar);
        addRenderableWidget(lastPage);
        addRenderableWidget(cancelBtn);
        addRenderableWidget(nextPage);

        updateArrows();
        updateSearch();

        setFocused(searchBar);
    }

    public void updateArrows() {
        nextPage.active = (page + 1) * elementByPage < visible.size(); // have last page
        lastPage.active = page * elementByPage > 0; // have next page
    }

    public void updateSearch() {
        String query = searchBar.getValue().toLowerCase();
        visible.clear();
        blocks.stream().filter(block -> I18n.get(block.getDescriptionId()).toLowerCase().contains(query))
                .forEach(visible::add);
        page = Math.min(visible.size(), page);
        updateArrows();
    }

    public List<Block> getView() {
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

        List<Block> view = getView();
        Block hoveredBlock = null;
        int i;
        for (i = 0; i < view.size(); i++) {
            Block b = view.get(i);
            int x = left + (i % elementsX) * 18;
            int y = top + (i / elementsX) * 18;

            int color;
            ItemStack stack = new ItemStack(b);

            if (hoveredBlock == null && mouseX >= x && mouseX <= x + 18 && mouseY >= y && mouseY <= y + 18) {
                color = 0x4466ffff;
                hoveredBlock = b;
            } else {
                color = 0x44666699;
            }

            context.fill(x, y, x + 18, y + 18, color);
            GuiUtils.renderItemIdentity(context, stack, x + 1, y + 1);
        }
        super.extractRenderState(context);

        if (hoveredBlock != null) {
            context.setTooltipForNextFrame(font, Component.translatable(hoveredBlock.getDescriptionId()), mouseX, mouseY);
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

        List<Block> view = getView();
        int i;
        for (i = 0; i < view.size(); i++) {
            Block b = view.get(i);
            int x = left + (i % elementsX) * 18;
            int y = top + (i / elementsX) * 18;
            if (mouseX >= x && mouseX <= x + 18 && mouseY >= y && mouseY <= y + 18) {
                if (button == 0) { // left click: select
                    save(b);
                    minecraft.gui.setScreen(parent);
                    return true;
                }
                return false;
            }
        }
        return false;
    }

    /**
     * save the selected block (only call when a Block is selected, doesn't call
     * after a cancel)
     *
     * @param selection the selected block
     */
    protected abstract void save(Block selection);

    @Override
    protected void extractBlurredBackground(GuiGraphicsExtractor graphics) {

    }
}
