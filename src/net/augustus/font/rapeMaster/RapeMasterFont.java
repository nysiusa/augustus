package net.augustus.font.rapeMaster;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.util.Arrays;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

public class RapeMasterFont {
    private static final int[] colorCode = new int[32];
    private final byte[][] charwidth = new byte[256][];
    private final int[] textures = new int[256];
    private final FontRenderContext context = new FontRenderContext(new AffineTransform(), true, true);
    private Font font = null;
    private float size = 0.0F;
    private int fontWidth = 0;
    private int fontHeight = 0;
    private int textureWidth = 0;
    private int textureHeight = 0;

    public final float drawCenteredString(String text, float x2, float y2, int color) {
        return (float)this.drawString(text, x2 - (float)(this.getStringWidth(text) / 2), y2, color);
    }

    public final float drawCenteredStringNoFormat(String text, float x2, float y2, int color) {
        return (float)this.drawStringNoFormat(text, x2 - (float)(this.getStringWidth(text) / 2), y2, color, false);
    }

    public final void drawCenteredStringWithShadow(String text, float x2, float y2, int color) {
        this.drawStringWithShadow(text, x2 - (float)(this.getStringWidth(text) / 2), y2, color);
    }

    private static final String processString(String text) {
        String str = "";
        char[] var2 = text.toCharArray();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            char c = var2[var4];
            if ((c < '썐' || c > '\uea60') && c != 9917) {
                str = str + c;
            }
        }

        text = str.replace("§r", "").replace('▬', '=').replace('❤', '♥').replace('⋆', '☆').replace('☠', '☆').replace('✰', '☆').replace("✫", "☆").replace("✙", "+");
        text = text.replace('⬅', '←').replace('⬆', '↑').replace('⬇', '↓').replace('➡', '→').replace('⬈', '↗').replace('⬋', '↙').replace('⬉', '↖').replace('⬊', '↘');
        return text;
    }

    public RapeMasterFont(Font font, int size) {
        this.font = font;
        this.size = (float)size;
        Arrays.fill(this.textures, -1);
        Rectangle2D maxBounds = font.getMaxCharBounds(this.context);
        this.fontWidth = (int)Math.ceil(maxBounds.getWidth());
        this.fontHeight = (int)Math.ceil(maxBounds.getHeight());
        if (this.fontWidth <= 127 && this.fontHeight <= 127) {
            this.textureWidth = this.resizeToOpenGLSupportResolution(this.fontWidth * 16);
            this.textureHeight = this.resizeToOpenGLSupportResolution(this.fontHeight * 16);
        } else {
            throw new IllegalArgumentException("Font size to large!");
        }
    }

    public String trimStringToWidth(String p_trimStringToWidth_1_, int p_trimStringToWidth_2_, boolean p_trimStringToWidth_3_) {
        StringBuilder stringbuilder = new StringBuilder();
        int i = 0;
        int j2 = p_trimStringToWidth_3_ ? p_trimStringToWidth_1_.length() - 1 : 0;
        int k2 = p_trimStringToWidth_3_ ? -1 : 1;
        boolean flag = false;
        boolean flag1 = false;

        for(int l2 = j2; l2 >= 0 && l2 < p_trimStringToWidth_1_.length() && i < p_trimStringToWidth_2_; l2 += k2) {
            char c0 = p_trimStringToWidth_1_.charAt(l2);
            int i1 = this.getStringWidth(String.valueOf(c0));
            if (flag) {
                flag = false;
                if (c0 != 'l' && c0 != 'L') {
                    if (c0 == 'r' || c0 == 'R') {
                        flag1 = false;
                    }
                } else {
                    flag1 = true;
                }
            } else if (i1 < 0) {
                flag = true;
            } else {
                i += i1;
                if (flag1) {
                    ++i;
                }
            }

            if (i > p_trimStringToWidth_2_) {
                break;
            }

            if (p_trimStringToWidth_3_) {
                stringbuilder.insert(0, c0);
            } else {
                stringbuilder.append(c0);
            }
        }

        return stringbuilder.toString();
    }

    public final int getHeight() {
        return this.fontHeight / 2;
    }

    public final int getFontHeight() {
        return this.fontHeight / 2;
    }

    protected final int drawChar(char chr, float x2, float y2) {
        int region = chr >> 8;
        int id = chr & 255;
        int xTexCoord = (id & 15) * this.fontWidth;
        int yTexCoord = (id >> 4) * this.fontHeight;
        byte width = this.getOrGenerateCharWidthMap(region)[id];
        GlStateManager.bindTexture(this.getOrGenerateCharTexture(region));
        GlStateManager.enableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(770, 771);
        GL11.glBegin(7);
        GL11.glTexCoord2d(this.wrapTextureCoord(xTexCoord, this.textureWidth), this.wrapTextureCoord(yTexCoord, this.textureHeight));
        GL11.glVertex2f(x2, y2);
        GL11.glTexCoord2d(this.wrapTextureCoord(xTexCoord, this.textureWidth), this.wrapTextureCoord(yTexCoord + this.fontHeight, this.textureHeight));
        GL11.glVertex2f(x2, y2 + (float)this.fontHeight);
        GL11.glTexCoord2d(this.wrapTextureCoord(xTexCoord + width, this.textureWidth), this.wrapTextureCoord(yTexCoord + this.fontHeight, this.textureHeight));
        GL11.glVertex2f(x2 + (float)width, y2 + (float)this.fontHeight);
        GL11.glTexCoord2d(this.wrapTextureCoord(xTexCoord + width, this.textureWidth), this.wrapTextureCoord(yTexCoord, this.textureHeight));
        GL11.glVertex2f(x2 + (float)width, y2);
        GL11.glEnd();
        return width;
    }

    public int drawString(String str, float x2, float y2, int color) {
        return this.drawString(str, x2, y2, color, false);
    }

    public final int drawStringNoFormat(String str, float x2, float y2, int color, boolean darken) {
        str = str.replace("▬", "=");
        y2 -= 2.0F;
        x2 *= 2.0F;
        y2 *= 2.0F;
        y2 -= 2.0F;
        int offset = 0;
        if (darken) {
            color = (color & 16579836) >> 2 | color & -16777216;
        }

        float r2 = (float)(color >> 16 & 255) / 255.0F;
        float g2 = (float)(color >> 8 & 255) / 255.0F;
        float b2 = (float)(color & 255) / 255.0F;
        float a = (float)(color >> 24 & 255) / 255.0F;
        if (a == 0.0F) {
            a = 1.0F;
        }

        GlStateManager.color(r2, g2, b2, a);
        GL11.glPushMatrix();
        GL11.glScaled(0.5, 0.5, 0.5);
        char[] chars = str.toCharArray();

        for(int i = 0; i < chars.length; ++i) {
            char chr = chars[i];
            if (chr == 167 && i != chars.length - 1) {
                ++i;
                if ((color = "0123456789abcdef".indexOf(chars[i])) != -1 && darken) {
                    color |= 16;
                }
            } else {
                offset += this.drawChar(chr, x2 + (float)offset, y2);
            }
        }

        GL11.glPopMatrix();
        return offset;
    }

    public final int drawString(String str, float x2, float y2, int color, boolean darken) {
        str = str.replace("▬", "=");
        y2 -= 2.0F;
        x2 *= 2.0F;
        y2 *= 2.0F;
        y2 -= 2.0F;
        int offset = 0;
        if (darken) {
            color = (color & 16579836) >> 2 | color & -16777216;
        }

        float r2 = (float)(color >> 16 & 255) / 255.0F;
        float g2 = (float)(color >> 8 & 255) / 255.0F;
        float b2 = (float)(color & 255) / 255.0F;
        float a = (float)(color >> 24 & 255) / 255.0F;
        if (a == 0.0F) {
            a = 1.0F;
        }

        GlStateManager.color(r2, g2, b2, a);
        GL11.glPushMatrix();
        GL11.glScaled(0.5, 0.5, 0.5);
        char[] chars = str.toCharArray();

        for(int i = 0; i < chars.length; ++i) {
            char chr = chars[i];
            if (chr == 167 && i != chars.length - 1) {
                ++i;
                if ((color = "0123456789abcdef".indexOf(chars[i])) != -1) {
                    if (darken) {
                        color |= 16;
                    }

                    color = colorCode[color];
                    r2 = (float)(color >> 16 & 255) / 255.0F;
                    g2 = (float)(color >> 8 & 255) / 255.0F;
                    b2 = (float)(color & 255) / 255.0F;
                    GlStateManager.color(r2, g2, b2, a);
                }
            } else {
                offset += this.drawChar(chr, x2 + (float)offset, y2);
            }
        }

        GL11.glPopMatrix();
        return offset;
    }

    public float getMiddleOfBox(float height) {
        return height / 2.0F - (float)this.getHeight() / 2.0F;
    }

    public final int getStringWidth(String text) {
        if (text == null) {
            return 0;
        } else {
            int width = 0;
            char[] currentData = text.toCharArray();
            int size = text.length();

            for(int i = 0; i < size; ++i) {
                char chr = currentData[i];
                char character = text.charAt(i);
                if (character == 167) {
                    ++i;
                } else {
                    width += this.getOrGenerateCharWidthMap(chr >> 8)[chr & 255];
                }
            }

            return width / 2;
        }
    }

    public final float getSize() {
        return this.size;
    }

    private final int generateCharTexture(int id) {
        int textureId = GL11.glGenTextures();
        int offset = id << 8;
        BufferedImage img = new BufferedImage(this.textureWidth, this.textureHeight, 2);
        Graphics2D g2 = (Graphics2D)img.getGraphics();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g2.setFont(this.font);
        g2.setColor(Color.WHITE);
        FontMetrics fontMetrics = g2.getFontMetrics();

        for(int y2 = 0; y2 < 16; ++y2) {
            for(int x2 = 0; x2 < 16; ++x2) {
                String chr = String.valueOf((char)(y2 << 4 | x2 | offset));
                g2.drawString(chr, x2 * this.fontWidth, y2 * this.fontHeight + fontMetrics.getAscent());
            }
        }

        GL11.glBindTexture(3553, textureId);
        GL11.glTexParameteri(3553, 10241, 9728);
        GL11.glTexParameteri(3553, 10240, 9728);
        GL11.glTexImage2D(3553, 0, 6408, this.textureWidth, this.textureHeight, 0, 6408, 5121, imageToBuffer(img));
        return textureId;
    }

    private final int getOrGenerateCharTexture(int id) {
        if (this.textures[id] == -1) {
            this.textures[id] = this.generateCharTexture(id);
            return this.textures[id];
        } else {
            return this.textures[id];
        }
    }

    private final int resizeToOpenGLSupportResolution(int size) {
        int power;
        for(power = 0; size > 1 << power; ++power) {
        }

        return 1 << power;
    }

    private final byte[] generateCharWidthMap(int id) {
        int offset = id << 8;
        byte[] widthmap = new byte[256];

        for(int i = 0; i < widthmap.length; ++i) {
            widthmap[i] = (byte)((int)Math.ceil(this.font.getStringBounds(String.valueOf((char)(i | offset)), this.context).getWidth()));
        }

        return widthmap;
    }

    private final byte[] getOrGenerateCharWidthMap(int id) {
        if (this.charwidth[id] == null) {
            this.charwidth[id] = this.generateCharWidthMap(id);
            return this.charwidth[id];
        } else {
            return this.charwidth[id];
        }
    }

    private final double wrapTextureCoord(int coord, int size) {
        return (double)coord / (double)size;
    }

    private static final ByteBuffer imageToBuffer(BufferedImage img) {
        int[] arr = img.getRGB(0, 0, img.getWidth(), img.getHeight(), (int[])null, 0, img.getWidth());
        ByteBuffer buf = ByteBuffer.allocateDirect(4 * arr.length);
        int[] var3 = arr;
        int var4 = arr.length;

        for(int var5 = 0; var5 < var4; ++var5) {
            int i = var3[var5];
            buf.putInt(i << 8 | i >> 24 & 255);
        }

        buf.flip();
        return buf;
    }

    protected final void finalize() throws Throwable {
        int[] var1 = this.textures;
        int var2 = var1.length;

        for(int var3 = 0; var3 < var2; ++var3) {
            int textureId = var1[var3];
            if (textureId != -1) {
                GL11.glDeleteTextures(textureId);
            }
        }

    }

    public final void drawStringWithShadow(String newstr, float i, float i1, int rgb) {
        this.drawString(newstr, i + 0.5F, i1 + 0.5F, rgb, true);
        this.drawString(newstr, i, i1, rgb);
    }

    public final void drawLimitedString(String text, float x2, float y2, int color, float maxWidth) {
        this.drawLimitedStringWithAlpha(text, x2, y2, color, (float)(color >> 24 & 255) / 255.0F, maxWidth);
    }

    public final void drawLimitedStringWithAlpha(String text, float x2, float y2, int color, float alpha, float maxWidth) {
        y2 *= 2.0F;
        float originalX = x2 *= 2.0F;
        float curWidth = 0.0F;
        GL11.glPushMatrix();
        GL11.glScaled(0.5, 0.5, 0.5);
        boolean wasBlend = GL11.glGetBoolean(3042);
        GlStateManager.enableAlpha();
        GL11.glEnable(3042);
        GL11.glBlendFunc(770, 771);
        GL11.glEnable(3553);
        int currentColor = color;
        char[] characters = text.toCharArray();
        int index = 0;
        char[] var13 = characters;
        int var14 = characters.length;

        for(int var15 = 0; var15 < var14; ++var15) {
            char c = var13[var15];
            if (c == '\r') {
                x2 = originalX;
            }

            if (c == '\n') {
                y2 += (float)this.getFontHeight() * 2.0F;
            }

            if (c != 167 && (index == 0 || index == characters.length - 1 || characters[index - 1] != 167)) {
                if (index >= 1 && characters[index - 1] == 167) {
                    continue;
                }

                GL11.glPushMatrix();
                this.drawString(Character.toString(c), x2, y2, reAlpha(new Color(currentColor), (int)alpha).getRGB(), false);
                GL11.glPopMatrix();
                curWidth += (float)this.getStringWidth(Character.toString(c)) * 2.0F;
                x2 += (float)this.getStringWidth(Character.toString(c)) * 2.0F;
                if (curWidth > maxWidth) {
                    break;
                }
            } else if (c == ' ') {
                x2 += (float)this.getStringWidth(" ");
            } else if (c == 167 && index != characters.length - 1) {
                int codeIndex = "0123456789abcdefklmnor".indexOf(text.charAt(index + 1));
                if (codeIndex < 0) {
                    continue;
                }

                if (codeIndex < 16) {
                    currentColor = colorCode[codeIndex];
                } else if (codeIndex == 21) {
                    currentColor = Color.WHITE.getRGB();
                }
            }

            ++index;
        }

        if (!wasBlend) {
            GL11.glDisable(3042);
        }

        GL11.glPopMatrix();
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public final void drawOutlinedString(String str, float x2, float y2, int internalCol, int externalCol) {
        this.drawString(str, x2 - 0.5F, y2, externalCol);
        this.drawString(str, x2 + 0.5F, y2, externalCol);
        this.drawString(str, x2, y2 - 0.5F, externalCol);
        this.drawString(str, x2, y2 + 0.5F, externalCol);
        this.drawString(str, x2, y2, internalCol);
    }

    public void drawStringWithShadow(String z, double x2, double positionY, int mainTextColor) {
        this.drawStringWithShadow(z, (float)x2, (float)positionY, mainTextColor);
    }

    public double getStringHeight() {
        return (double)this.getHeight();
    }

    public float drawStringWithShadow(String text, double x2, double y2, double sWidth, int color) {
        float shadowWidth = (float)this.drawString(text, (float)(x2 + sWidth), (float)(y2 + sWidth), color, true);
        return Math.max(shadowWidth, (float)this.drawString(text, (float)x2, (float)y2, color, false));
    }

    public static Color reAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    static {
        for(int i = 0; i < 32; ++i) {
            int base = (i >> 3 & 1) * 85;
            int r2 = (i >> 2 & 1) * 170 + base;
            int g2 = (i >> 1 & 1) * 170 + base;
            int b2 = (i & 1) * 170 + base;
            if (i == 6) {
                r2 += 85;
            }

            if (i >= 16) {
                r2 /= 4;
                g2 /= 4;
                b2 /= 4;
            }

            colorCode[i] = (r2 & 255) << 16 | (g2 & 255) << 8 | b2 & 255;
        }

    }
}