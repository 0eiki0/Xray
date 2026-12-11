package fr.atesab.xray.screen.page;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

public class PagedElement<E> implements GuiEventListener {
    PagedScreen<E> parentScreen;
    private final List<Renderable> widgets = new ArrayList<>();
    private final List<GuiEventListener> guiListeners = new ArrayList<>();

    public PagedElement(PagedScreen<E> parent) {
        this.parentScreen = parent;
    }

    public PagedScreen<E> getParentScreen() {
        return parentScreen;
    }

    public E save() {
        return null;
    }

    public <W extends Renderable> W addSubRenderableWidget(W widget) {
        widgets.add(widget);
        return widget;
    }

    public <W extends GuiEventListener & Renderable> W addSubWidget(W widget) {
        guiListeners.add(widget);
        return addSubRenderableWidget(widget);
    }

    public int getParentHeight() {
        return parentScreen.height;
    }

    public void setup(int deltaY, int index) {
        widgets.clear();
        guiListeners.clear();
        this.init();
        this.updateDelta(deltaY, index);
    }

    public void init() {
    }

    public void extractRenderState(GuiGraphicsExtractor context) {
        int mouseX = context.mouseX();
        int mouseY = context.mouseY();
        float delta = context.partialTicks();
        widgets.forEach(w -> w.extractRenderState(context));
    }

    public void tick() {
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        for (GuiEventListener w : guiListeners)
            if (w.charTyped(event))
                return true;
        return false;
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        for (GuiEventListener w : guiListeners)
            if (w.keyReleased(event))
                return true;
        return false;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        for (GuiEventListener w : guiListeners)
            if (w.mouseClicked(event, doubleClick))
                return true;
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        for (GuiEventListener w : guiListeners)
            if (w.mouseDragged(event, dx, dy))
                return true;
        return false;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        for (GuiEventListener w : guiListeners)
            if (w.mouseReleased(event))
                return true;
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scroll, double verticalAmount) {
        for (GuiEventListener w : guiListeners)
            if (w.mouseScrolled(mouseX, mouseY, scroll, verticalAmount))
                return true;
        return false;
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        guiListeners.forEach(w -> w.mouseMoved(mouseX, mouseY));
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        for (GuiEventListener guiEventListener : guiListeners)
            if (guiEventListener.isMouseOver(mouseX, mouseY))
                return true;
        return false;
    }

    @Override
    public void setFocused(boolean focused) {

    }

    @Override
    public boolean isFocused() {
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        for (GuiEventListener w : guiListeners)
            if (w.keyPressed(event))
                return true;
        return false;
    }

    public void updateDelta(int delta, int index) {
    }

}
