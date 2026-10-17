package net.augustus.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResource;
import net.minecraft.util.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

public class ImageDimensionHelper {

    public static int[] getImageDimensions(ResourceLocation resourceLocation) {
        try {
            IResource resource = Minecraft.getMinecraft().getResourceManager().getResource(resourceLocation);
            InputStream inputStream = resource.getInputStream();
            BufferedImage image = ImageIO.read(inputStream);
            return new int[]{image.getWidth(), image.getHeight()};
        } catch (IOException e) {
            e.printStackTrace();
            return new int[]{-1, -1};
        }
    }
}
