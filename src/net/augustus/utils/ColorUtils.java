package net.augustus.utils;

import java.awt.Color;
import java.text.NumberFormat;

import org.lwjgl.opengl.GL11;

public class ColorUtils {
    private static final int[] RAINBOW_COLORS = new int[]{-234868, -234795, -2462980, -7247108, -9794308, -9775620, -2462980, -234868};
    public static final Color TRANSPARENT = new Color(0, 0, 0, 0);

    public static int blendRainbowColors(double progress) {
        return ColorUtils.blendColors(RAINBOW_COLORS, progress);
    }

    public static int blendColors(int[] Colors, double progress) {
        int size = Colors.length;
        if (progress == 1.0) {
            return Colors[0];
        }
        if (progress == 0.0) {
            return Colors[size - 1];
        }
        double mulProgress = Math.max(0.0, (1.0 - progress) * (double)(size - 1));
        int index = (int)mulProgress;
        return ColorUtils.fadeBetween(Colors[index], Colors[index + 1], mulProgress - (double)index);
    }

    public static int fadeBetween(int startColor, int endColor, double progress) {
        if (progress > 1.0) {
            progress = 1.0 - progress % 1.0;
        }
        return ColorUtils.fadeTo(startColor, endColor, progress);
    }

    public static int fadeTo(int startColor, int endColor, double progress) {
        double invert = 1.0 - progress;
        int r = (int)((double)(startColor >> 16 & 0xFF) * invert + (double)(endColor >> 16 & 0xFF) * progress);
        int g = (int)((double)(startColor >> 8 & 0xFF) * invert + (double)(endColor >> 8 & 0xFF) * progress);
        int b = (int)((double)(startColor & 0xFF) * invert + (double)(endColor & 0xFF) * progress);
        int a = (int)((double)(startColor >> 24 & 0xFF) * invert + (double)(endColor >> 24 & 0xFF) * progress);
        return (a & 0xFF) << 24 | (r & 0xFF) << 16 | (g & 0xFF) << 8 | b & 0xFF;
    }

    public static int blendRainbowColors(long offset) {
        return ColorUtils.blendRainbowColors(ColorUtils.getFadingFromSysTime(offset));
    }

    public static int getColor(Color color1, Color color2, long ms, int offset) {
        double scale = (double)((System.currentTimeMillis() + (long)offset) % ms) / (double)ms * 2.0;
        double finalScale = scale > 1.0 ? 2.0 - scale : scale;
        return ColorUtils.getGradient(color1, color2, finalScale).getRGB();
    }

    public static double getFadingFromSysTime(long offset) {
        return (double)((System.currentTimeMillis() + offset) % 2000L) / 2000.0;
    }

    public static int getColor(Color color1, Color color2, Color color3, long ms, int offset) {
        double scale = (double)((System.currentTimeMillis() + (long)offset) % ms) / (double)ms * 3.0;
        if (scale > 2.0) {
            return ColorUtils.getGradient(color3, color1, scale - 2.0).getRGB();
        }
        if (scale > 1.0) {
            return ColorUtils.getGradient(color2, color3, scale - 1.0).getRGB();
        }
        return ColorUtils.getGradient(color1, color2, scale).getRGB();
    }

    public static Color applyOpacity(Color color, float opacity) {
        opacity = Math.min(1.0f, Math.max(0.0f, opacity));
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)((float)color.getAlpha() * opacity));
    }

    public static void color(double red, double green, double blue, double alpha) {
        GL11.glColor4d(red, green, blue, alpha);
    }

    public static int applyOpacity(int color, float opacity) {
        Color old = new Color(color);
        return ColorUtils.applyOpacity(old, opacity).getRGB();
    }

    public static void color(Color color) {
        if (color == null) {
            color = Color.white;
        }
        ColorUtils.color((float)color.getRed() / 255.0f, (float)color.getGreen() / 255.0f, (float)color.getBlue() / 255.0f, (float)color.getAlpha() / 255.0f);
    }

    public static Color getGradient(Color color1, Color color2, double scale) {
        scale = Math.max(0.0, Math.min(1.0, scale));
        return new Color((int)((double)color1.getRed() + (double)(color2.getRed() - color1.getRed()) * scale), (int)((double)color1.getGreen() + (double)(color2.getGreen() - color1.getGreen()) * scale), (int)((double)color1.getBlue() + (double)(color2.getBlue() - color1.getBlue()) * scale));
    }

    public static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)ColorUtils.clamp(0.0, 255.0, alpha));
    }

    public static Color interpolateColorsBackAndForth(int speed, int index, int start, int end, boolean trueColor) {
        int angle = (int)((System.currentTimeMillis() / (long)speed + (long)index) % 360L);
        angle = (angle >= 180 ? 360 - angle : angle) * 2;
        Color startColor = new Color(start);
        Color endColor = new Color(end);
        return trueColor ? ColorUtils.interpolateColorHue(startColor, endColor, (float)angle / 360.0f) : ColorUtils.interpolateColorC(startColor, endColor, (float)angle / 360.0f);
    }

    public static Color interpolateColorsBackAndForth(int speed, int index, Color start, Color end, boolean trueColor) {
        int angle = (int)((System.currentTimeMillis() / (long)speed + (long)index) % 360L);
        angle = (angle >= 180 ? 360 - angle : angle) * 2;
        return trueColor ? ColorUtils.interpolateColorHue(start, end, (float)angle / 360.0f) : ColorUtils.interpolateColorC(start, end, (float)angle / 360.0f);
    }

    public static Color interpolateColorC(Color color1, Color color2, float amount) {
        amount = Math.min(1.0f, Math.max(0.0f, amount));
        return new Color(interpolateInt(color1.getRed(), color2.getRed(), amount), interpolateInt(color1.getGreen(), color2.getGreen(), amount), interpolateInt(color1.getBlue(), color2.getBlue(), amount), interpolateInt(color1.getAlpha(), color2.getAlpha(), amount));
    }

    public static Color interpolateColorHue(Color color1, Color color2, float amount) {
        amount = Math.min(1.0f, Math.max(0.0f, amount));
        float[] color1HSB = Color.RGBtoHSB(color1.getRed(), color1.getGreen(), color1.getBlue(), null);
        float[] color2HSB = Color.RGBtoHSB(color2.getRed(), color2.getGreen(), color2.getBlue(), null);
        Color resultColor = Color.getHSBColor(interpolateFloat(color1HSB[0], color2HSB[0], amount), interpolateFloat(color1HSB[1], color2HSB[1], amount), interpolateFloat(color1HSB[2], color2HSB[2], amount));
        return ColorUtils.applyOpacity(resultColor, (float)interpolateInt(color1.getAlpha(), color2.getAlpha(), amount) / 255.0f);
    }

    public static void glColor(int color) {
        int r = color >> 16 & 0xFF;
        int g = color >> 8 & 0xFF;
        int b = color & 0xFF;
        int a = color >> 24 & 0xFF;
        GL11.glColor4f((float)r / 255.0f, (float)g / 255.0f, (float)b / 255.0f, (float)a / 255.0f);
    }

    public static Color interpolate(Color from, Color to, double value) {
        double progress = value > 1.0 ? 1.0 : (value < 0.0 ? 0.0 : value);
        int redDiff = to.getRed() - from.getRed();
        int greenDiff = to.getGreen() - from.getGreen();
        int blueDiff = to.getBlue() - from.getBlue();
        int alphaDiff = to.getAlpha() - from.getAlpha();
        int newRed = (int)((double)from.getRed() + (double)redDiff * progress);
        int newGreen = (int)((double)from.getGreen() + (double)greenDiff * progress);
        int newBlue = (int)((double)from.getBlue() + (double)blueDiff * progress);
        int newAlpha = (int)((double)from.getAlpha() + (double)alphaDiff * progress);
        return new Color(newRed, newGreen, newBlue, newAlpha);
    }

    public static Color fadeBetween(int speed, int index, Color start, Color end) {
        int tick = (int)((System.currentTimeMillis() / (long)speed + (long)index) % 360L);
        tick = (tick >= 180 ? 360 - tick : tick) * 2;
        return ColorUtils.interpolate(start, end, (float)tick / 360.0f);
    }

    public static Color blendColors(float[] fractions, Color[] colors, float progress) {
        if (fractions == null) {
            throw new IllegalArgumentException("Fractions can't be null");
        }
        if (colors == null) {
            throw new IllegalArgumentException("Colours can't be null");
        }
        if (fractions.length == colors.length) {
            int[] getFractionBlack = ColorUtils.getFraction(fractions, progress);
            float[] range = new float[]{fractions[getFractionBlack[0]], fractions[getFractionBlack[1]]};
            Color[] colorRange = new Color[]{colors[getFractionBlack[0]], colors[getFractionBlack[1]]};
            float max = range[1] - range[0];
            float value = progress - range[0];
            float weight = value / max;
            return ColorUtils.blend(colorRange[0], colorRange[1], 1.0f - weight);
        }
        throw new IllegalArgumentException("Fractions and colours must have equal number of elements");
    }

    public static int[] getFraction(float[] fractions, float progress) {
        int startPoint;
        int[] range = new int[2];
        for (startPoint = 0; startPoint < fractions.length && fractions[startPoint] <= progress; ++startPoint) {
        }
        if (startPoint >= fractions.length) {
            startPoint = fractions.length - 1;
        }
        range[0] = startPoint - 1;
        range[1] = startPoint;
        return range;
    }

    public static Color blend(Color color1, Color color2, double ratio) {
        float r = (float)ratio;
        float ir = 1.0f - r;
        float[] rgb1 = new float[3];
        float[] rgb2 = new float[3];
        color1.getColorComponents(rgb1);
        color2.getColorComponents(rgb2);
        float red = rgb1[0] * r + rgb2[0] * ir;
        float green = rgb1[1] * r + rgb2[1] * ir;
        float blue = rgb1[2] * r + rgb2[2] * ir;
        if (red < 0.0f) {
            red = 0.0f;
        } else if (red > 255.0f) {
            red = 255.0f;
        }
        if (green < 0.0f) {
            green = 0.0f;
        } else if (green > 255.0f) {
            green = 255.0f;
        }
        if (blue < 0.0f) {
            blue = 0.0f;
        } else if (blue > 255.0f) {
            blue = 255.0f;
        }
        Color color3 = null;
        try {
            color3 = new Color(red, green, blue);
        } catch (IllegalArgumentException exp) {
            NumberFormat nf = NumberFormat.getNumberInstance();
            exp.printStackTrace();
        }
        return color3;
    }

    public static double clamp(double min, double max, double n) {
        return Math.max(min, Math.min(max, n));
    }
    
    public static Double interpolate(double oldValue, double newValue, double interpolationValue) {
        return oldValue + (newValue - oldValue) * interpolationValue;
    }

    public static float interpolateFloat(float oldValue, float newValue, double interpolationValue) {
        return interpolate(oldValue, newValue, (float)interpolationValue).floatValue();
    }
    
    public static int interpolateInt(int oldValue, int newValue, double interpolationValue) {
        return interpolate(oldValue, newValue, (float)interpolationValue).intValue();
    }
}

