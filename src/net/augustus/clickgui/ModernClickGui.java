package net.augustus.clickgui;

import net.augustus.Augustus;
import net.augustus.modules.Categorys;
import net.augustus.modules.Module;
import net.augustus.modules.ModuleManager;
import net.augustus.settings.*;
import net.augustus.utils.interfaces.MM;
import net.augustus.utils.interfaces.SM;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ModernClickGui extends GuiScreen implements MM, SM {
    
    private final List<CategoryPanel> categoryPanels = new ArrayList<>();
    private CategoryPanel selectedPanel;
    private float scrollOffset;
    private final Color accentColor = new Color(0, 150, 255);
    private final Color backgroundColor = new Color(15, 15, 15, 220);
    private final Color panelColor = new Color(25, 25, 25);
    private final Color hoverColor = new Color(40, 40, 40);
    
    public ModernClickGui() {
        int panelWidth = 120;
        int panelHeight = 300;
        int centerX = 100;
        int centerY = 50;
        
        for (Categorys category : Categorys.values()) {
            categoryPanels.add(new CategoryPanel(category, centerX, centerY, panelWidth, panelHeight));
            centerY += 30; // Stagger panels slightly
        }
        
        if (!categoryPanels.isEmpty()) {
            selectedPanel = categoryPanels.get(0);
        }
    }
    
    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        ScaledResolution sr = new ScaledResolution(mc);
        
        // Draw background
        drawRect(0, 0, sr.getScaledWidth(), sr.getScaledHeight(), backgroundColor.getRGB());
        
        // Handle scrolling
        handleScrolling();
        
        // Draw category tabs at top
        drawCategoryTabs(mouseX, mouseY, sr);
        
        // Draw ONLY the selected panel
        if (selectedPanel != null) {
            selectedPanel.draw(mouseX, mouseY, scrollOffset);
        }
        
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
    
    private void drawCategoryTabs(int mouseX, int mouseY, ScaledResolution sr) {
        int tabWidth = 80;
        int tabHeight = 20;
        int startX = sr.getScaledWidth() / 2 - (categoryPanels.size() * tabWidth) / 2;
        int y = 5;
        
        for (int i = 0; i < categoryPanels.size(); i++) {
            CategoryPanel panel = categoryPanels.get(i);
            Categorys category = panel.category;
            String name = category.name().charAt(0) + category.name().substring(1).toLowerCase();
            
            boolean hovered = mouseX >= startX && mouseX <= startX + tabWidth && 
                            mouseY >= y && mouseY <= y + tabHeight;
            boolean selected = selectedPanel == panel;
            
            Color color = selected ? accentColor : (hovered ? hoverColor : panelColor);
            drawRect(startX, y, startX + tabWidth, y + tabHeight, color.getRGB());
            
            // Draw border
            if (selected) {
                drawRect(startX, y + tabHeight - 2, startX + tabWidth, y + tabHeight, accentColor.brighter().getRGB());
            }
            
            // Draw text
            fontRendererObj.drawString(name, startX + tabWidth / 2 - fontRendererObj.getStringWidth(name) / 2, 
                                     y + (tabHeight - 8) / 2, Color.WHITE.getRGB(), false);
            
            startX += tabWidth;
        }
    }
    
    private void handleScrolling() {
        int scroll = Mouse.getDWheel();
        if (scroll != 0 && selectedPanel != null) {
            scrollOffset += scroll > 0 ? 20 : -20;
            scrollOffset = Math.max(0, scrollOffset);
            
            // Limit scrolling based on content height
            int totalContentHeight = selectedPanel.getTotalContentHeight();
            int maxScroll = Math.max(0, totalContentHeight - selectedPanel.height + 25);
            scrollOffset = Math.min(scrollOffset, maxScroll);
        }
    }
    
    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        // Handle category tab clicks
        int tabWidth = 80;
        int tabHeight = 20;
        int startX = width / 2 - (categoryPanels.size() * tabWidth) / 2;
        int y = 5;
        
        for (int i = 0; i < categoryPanels.size(); i++) {
            if (mouseX >= startX && mouseX <= startX + tabWidth && 
                mouseY >= y && mouseY <= y + tabHeight) {
                selectedPanel = categoryPanels.get(i);
                scrollOffset = 0; // Reset scroll when switching categories
                break;
            }
            startX += tabWidth;
        }
        
        // Handle panel interactions (ONLY for selected panel)
        if (selectedPanel != null) {
            selectedPanel.mouseClicked(mouseX, mouseY, mouseButton, scrollOffset);
        }
        
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }
    
    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        // Handle panel interactions for selected panel only
        if (selectedPanel != null) {
            selectedPanel.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
        }
        
        super.mouseClickMove(mouseX, mouseY, clickedMouseButton, timeSinceLastClick);
    }
    
    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (selectedPanel != null) {
            selectedPanel.mouseReleased(mouseX, mouseY, state);
        }
        super.mouseReleased(mouseX, mouseY, state);
    }
    
    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_RSHIFT) {
            mc.displayGuiScreen(null);
            return;
        }
        
        if (selectedPanel != null) {
            selectedPanel.keyTyped(typedChar, keyCode);
        }
        
        super.keyTyped(typedChar, keyCode);
    }
    
    // Inner class for category panels
    private class CategoryPanel {
        private final Categorys category;
        private int x, y, width, height;
        private boolean dragging = false;
        private boolean resizing = false;
        private int dragOffsetX, dragOffsetY;
        private final List<ModuleElement> moduleElements = new ArrayList<>();
        
        // Minimum sizes only
        private static final int MIN_WIDTH = 100;
        private static final int MIN_HEIGHT = 200;
        
        public CategoryPanel(Categorys category, int x, int y, int width, int height) {
            this.category = category;
            this.x = x;
            this.y = y;
            this.width = Math.max(MIN_WIDTH, width);
            this.height = Math.max(MIN_HEIGHT, height);
            
            // Create module elements
            for (Module module : mm.getModules()) {
                if (module.getCategory() == category) {
                    moduleElements.add(new ModuleElement(module, x + 5, y + 25, this.width - 10, 16));
                }
            }
        }
        
        public void draw(int mouseX, int mouseY, float scrollOffset) {
            // Draw panel background
            drawRect(x, y, x + width, y + height, panelColor.getRGB());
            
            // Draw panel header (draggable area)
            boolean headerHovered = isMouseOverHeader(mouseX, mouseY);
            Color headerColor = headerHovered ? hoverColor : accentColor;
            drawRect(x, y, x + width, y + 20, headerColor.getRGB());
            
            String categoryName = category.name().charAt(0) + category.name().substring(1).toLowerCase();
            fontRendererObj.drawString(categoryName, x + width / 2 - fontRendererObj.getStringWidth(categoryName) / 2, 
                                    y + 6, Color.WHITE.getRGB(), false);
            
            // Draw bottom-right resize handle
            drawResizeHandle(mouseX, mouseY);
            
            // Draw modules with scroll and proper positioning
            GlStateManager.pushMatrix();
            GlStateManager.translate(0, -scrollOffset, 0);
            
            int currentY = y + 25;
            for (ModuleElement element : moduleElements) {
                // Update element position and width relative to panel
                element.updatePosition(x + 5, currentY, width - 10);
                
                int elementHeight = element.getTotalHeight();
                if (currentY + elementHeight > y && currentY < y + height) {
                    element.draw(mouseX, (int)(mouseY + scrollOffset), currentY);
                }
                currentY += elementHeight + 2;
            }
            
            GlStateManager.popMatrix();
        }
        
        private void drawResizeHandle(int mouseX, int mouseY) {
            int handleSize = 8;
            int handleX = x + width - handleSize;
            int handleY = y + height - handleSize;
            
            boolean hovered = isMouseOverResizeHandle(mouseX, mouseY);
            Color handleColor = hovered ? accentColor : new Color(200, 200, 200, 150);
            
            // Draw diagonal resize indicator
            drawRect(handleX, handleY, handleX + handleSize, handleY + handleSize, handleColor.getRGB());
            
            // Draw diagonal lines for visual indicator
            drawRect(handleX + 2, handleY + handleSize - 3, handleX + 5, handleY + handleSize - 2, panelColor.getRGB());
            drawRect(handleX + 4, handleY + handleSize - 5, handleX + 6, handleY + handleSize - 3, panelColor.getRGB());
            drawRect(handleX + 6, handleY + handleSize - 7, handleX + 7, handleY + handleSize - 5, panelColor.getRGB());
        }
        
        private boolean isMouseOverResizeHandle(int mouseX, int mouseY) {
            int handleSize = 8;
            return mouseX >= x + width - handleSize && mouseX <= x + width && 
                   mouseY >= y + height - handleSize && mouseY <= y + height;
        }
        
        public boolean isMouseOverHeader(int mouseX, int mouseY) {
            return mouseX >= x && mouseX <= x + width && 
                   mouseY >= y && mouseY <= y + 20;
        }
        
        public int getTotalContentHeight() {
            int totalHeight = 25; // Header height
            for (ModuleElement element : moduleElements) {
                totalHeight += element.getTotalHeight() + 2;
            }
            return totalHeight;
        }
        
        public void mouseClicked(int mouseX, int mouseY, int button, float scrollOffset) {
            // Check for resize handle first
            if (button == 0 && isMouseOverResizeHandle(mouseX, mouseY)) {
                resizing = true;
                return;
            }
            
            // Start dragging
            if (button == 0 && isMouseOverHeader(mouseX, mouseY)) {
                dragging = true;
                dragOffsetX = mouseX - x;
                dragOffsetY = mouseY - y;
                return;
            }
            
            // Handle module clicks
            int currentY = y + 25;
            for (ModuleElement element : moduleElements) {
                int elementHeight = element.getTotalHeight();
                if (currentY + elementHeight > y && currentY < y + height) {
                    element.mouseClicked(mouseX, (int)(mouseY + scrollOffset), button, currentY);
                }
                currentY += elementHeight + 2;
            }
        }
        
        public void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
            if (dragging && clickedMouseButton == 0) {
                // Simple dragging - just follow the mouse with offset
                x = mouseX - dragOffsetX;
                y = mouseY - dragOffsetY;
                
                // Keep panel within screen bounds (optional - remove if you want it to go offscreen)
//                x = Math.max(0, Math.min(width - this.width, x));
//                y = Math.max(0, Math.min(height - this.height, y));
                
            } else if (resizing && clickedMouseButton == 0) {
                // Resize from bottom-right corner
                int newWidth = mouseX - x;
                int newHeight = mouseY - y;
                
                // Apply minimum size constraints
                width = Math.max(MIN_WIDTH, newWidth);
                height = Math.max(MIN_HEIGHT, newHeight);
            }
        }
        
        public void mouseReleased(int mouseX, int mouseY, int state) {
            dragging = false;
            resizing = false;
            
            for (ModuleElement element : moduleElements) {
                element.mouseReleased(mouseX, mouseY, state);
            }
        }
        
        public void keyTyped(char typedChar, int keyCode) {
            for (ModuleElement element : moduleElements) {
                element.keyTyped(typedChar, keyCode);
            }
        }
    }
    
    // Inner class for module elements (same as before)
    private class ModuleElement {
        private final Module module;
        private int x, y, width, height;
        private boolean expanded = false;
        private final List<SettingElement> settingElements = new ArrayList<>();
        
        public ModuleElement(Module module, int x, int y, int width, int height) {
            this.module = module;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            
            // Create setting elements
            for (Setting setting : sm.getStgs()) {
                if (setting.getParent() == module && setting.isVisible()) {
                    settingElements.add(new SettingElement(setting, x, y + height + 2, width, 14));
                }
            }
        }
        
        public void updatePosition(int newX, int newY, int newWidth) {
            this.x = newX;
            this.y = newY;
            this.width = newWidth;
            
            // Update setting positions relative to module
            int settingY = newY + height + 2;
            for (SettingElement setting : settingElements) {
                setting.updatePosition(newX, settingY, newWidth);
                settingY += setting.getHeight() + 2;
            }
        }
        
        public int getTotalHeight() {
            int totalHeight = height;
            if (expanded) {
                totalHeight += 2; // Spacing
                for (SettingElement setting : settingElements) {
                    totalHeight += setting.getHeight() + 2;
                }
            }
            return totalHeight;
        }
        
        public void draw(int mouseX, int mouseY, int drawY) {
            boolean hovered = mouseX >= x && mouseX <= x + width && 
                            mouseY >= drawY && mouseY <= drawY + height;
            
            Color bgColor = module.isToggled() ? accentColor : (hovered ? hoverColor : panelColor);
            drawRect(x, drawY, x + width, drawY + height, bgColor.getRGB());
            
            // Draw module name
            int textColor = module.isToggled() ? Color.WHITE.getRGB() : new Color(200, 200, 200).getRGB();
            fontRendererObj.drawString(module.getName(), x + 4, drawY + (height - 8) / 2, textColor, false);
            
            // Draw keybind if exists
            if (module.getKey() != 0) {
                String key = Keyboard.getKeyName(module.getKey());
                fontRendererObj.drawString(key, x + width - fontRendererObj.getStringWidth(key) - 4, 
                                         drawY + (height - 8) / 2, new Color(150, 150, 150).getRGB(), false);
            }
            
            // Draw settings if expanded
            if (expanded) {
                int settingY = drawY + height + 2;
                for (SettingElement setting : settingElements) {
                    setting.draw(mouseX, mouseY, settingY);
                    settingY += setting.getHeight() + 2;
                }
            }
        }
        
        public void mouseClicked(int mouseX, int mouseY, int button, int drawY) {
            boolean hovered = mouseX >= x && mouseX <= x + width && 
                            mouseY >= drawY && mouseY <= drawY + height;
            
            if (hovered) {
                if (button == 0) {
                    module.toggle();
                } else if (button == 1) {
                    expanded = !expanded;
                }
            }
            
            if (expanded) {
                int settingY = drawY + height + 2;
                for (SettingElement setting : settingElements) {
                    if (setting.isMouseOver(mouseX, mouseY, settingY)) {
                        setting.mouseClicked(mouseX, mouseY, button, settingY);
                    }
                    settingY += setting.getHeight() + 2;
                }
            }
        }
        
        public void mouseReleased(int mouseX, int mouseY, int state) {
            for (SettingElement setting : settingElements) {
                setting.mouseReleased(mouseX, mouseY, state);
            }
        }
        
        public void keyTyped(char typedChar, int keyCode) {
            for (SettingElement setting : settingElements) {
                setting.keyTyped(typedChar, keyCode);
            }
        }
    }
    
    // Inner class for setting elements (same as before)
    private class SettingElement {
        private final Setting setting;
        private int x, y, width, height;
        private boolean dragging = false;
        
        public SettingElement(Setting setting, int x, int y, int width, int height) {
            this.setting = setting;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }
        
        public void updatePosition(int newX, int newY, int newWidth) {
            this.x = newX;
            this.y = newY;
            this.width = newWidth;
        }
        
        public int getHeight() {
            return height;
        }
        
        public boolean isMouseOver(int mouseX, int mouseY, int drawY) {
            return mouseX >= x && mouseX <= x + width && 
                   mouseY >= drawY && mouseY <= drawY + height;
        }
        
        public void draw(int mouseX, int mouseY, int drawY) {
            boolean hovered = isMouseOver(mouseX, mouseY, drawY);
            Color bgColor = hovered ? new Color(45, 45, 45) : new Color(35, 35, 35);
            drawRect(x, drawY, x + width, drawY + height, bgColor.getRGB());
            
            // Draw setting name
            fontRendererObj.drawString(setting.getName(), x + 4, drawY + (height - 8) / 2, 
                                     new Color(180, 180, 180).getRGB(), false);
            
            // Draw setting value
            drawSettingValue(setting, x + width - 4, drawY + (height - 8) / 2);
        }
        
        private void drawSettingValue(Setting setting, int x, int y) {
            String valueText = "";
            int color = Color.WHITE.getRGB();
            
            if (setting instanceof BooleanValue) {
                boolean val = ((BooleanValue) setting).getBoolean();
                valueText = val ? "ON" : "OFF";
                color = val ? accentColor.getRGB() : new Color(150, 150, 150).getRGB();
            } else if (setting instanceof DoubleValue) {
                valueText = String.format("%.2f", ((DoubleValue) setting).getValue());
                color = accentColor.getRGB();
            } else if (setting instanceof StringValue) {
                valueText = ((StringValue) setting).getSelected();
                color = accentColor.getRGB();
            } else if (setting instanceof ColorSetting) {
                valueText = "Color";
                color = ((ColorSetting) setting).getColor().getRGB();
            }
            
            fontRendererObj.drawString(valueText, x - fontRendererObj.getStringWidth(valueText), y, color, false);
        }
        
        public void mouseClicked(int mouseX, int mouseY, int button, int drawY) {
            if (!isMouseOver(mouseX, mouseY, drawY)) return;
            
            if (setting instanceof BooleanValue) {
                if (button == 0) {
                    BooleanValue boolSetting = (BooleanValue) setting;
                    boolSetting.setBoolean(!boolSetting.getBoolean());
                }
            } else if (setting instanceof DoubleValue) {
                if (button == 0) {
                    dragging = true;
                    updateDoubleValue(mouseX);
                }
            } else if (setting instanceof StringValue) {
                if (button == 0) {
                    StringValue stringSetting = (StringValue) setting;
                    String[] options = stringSetting.getStringList();
                    int currentIndex = -1;
                    for (int i = 0; i < options.length; i++) {
                        if (options[i].equals(stringSetting.getSelected())) {
                            currentIndex = i;
                            break;
                        }
                    }
                    if (currentIndex != -1) {
                        int newIndex = (currentIndex + 1) % options.length;
                        stringSetting.setString(options[newIndex]);
                    }
                }
            }
        }
        
        public void mouseReleased(int mouseX, int mouseY, int state) {
            dragging = false;
        }
        
        private void updateDoubleValue(int mouseX) {
            if (setting instanceof DoubleValue && dragging) {
                DoubleValue doubleSetting = (DoubleValue) setting;
                double min = doubleSetting.getMinValue();
                double max = doubleSetting.getMaxValue();
                
                double percentage = (double) (mouseX - x) / width;
                percentage = Math.max(0, Math.min(1, percentage));
                
                double newValue = min + (max - min) * percentage;
                doubleSetting.setValue(newValue);
            }
        }
        
        public void keyTyped(char typedChar, int keyCode) {
            // Handle key input for settings if needed
        }
    }
}