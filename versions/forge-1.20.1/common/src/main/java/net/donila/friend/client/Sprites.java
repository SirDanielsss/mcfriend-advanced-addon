package net.donila.friend.client;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

/**
 * Drawing of the mod's own UI pictures.
 *
 * <p>1.20.1 has no GUI sprite atlas and no per-sprite metadata: a picture is a plain texture
 * file. So the size comes from the texture itself, and drawing the whole picture into a
 * rectangle is a normal blit with that size. The lookup is cached, it happens once per picture.
 *
 * <p><b>Sprite ids vs texture ids.</b> The 1.21 code drew most pictures by <i>sprite id</i>
 * ({@code mcfriend:skills/glow}), and vanilla resolved it into the GUI atlas, i.e. into the file
 * {@code textures/gui/sprites/skills/glow.png}. 1.20.1 has no such atlas, so the same id handed
 * to {@code blit} points at {@code textures/skills/glow.png} — a file that does not exist, which
 * is exactly the magenta picture. {@link #текстура} restores the 1.21 resolution rule.
 */
public final class Sprites {

    /** Where the GUI sprite atlas of 1.21 kept every sprite. */
    private static final String SPRITES = "gui/sprites/";

    private static final Map<ResourceLocation, int[]> SIZES = new HashMap<>();
    private static final Map<ResourceLocation, ResourceLocation> TEXTURES = new HashMap<>();

    private Sprites() {
    }

    /**
     * The texture a picture id actually lives in.
     *
     * <p>Order: a real texture first ({@code textures/<path>.png}), then the 1.21 sprite location
     * ({@code textures/gui/sprites/<path>.png}), otherwise the id is returned untouched so a
     * missing picture still shows as missing instead of silently drawing something else.
     */
    public static ResourceLocation texture2(ResourceLocation id) {
        ResourceLocation wasThere = TEXTURES.get(id);
        if (wasThere != null) {
            return wasThere;
        }

        // В 1.20.1 идентификатор для blit/getTexture — это полный путь файла внутри assets:
        // SimpleTexture отдаёт его провайдеру как есть, префикс "textures/" не подставляется.
        ResourceLocation directValue = new ResourceLocation(id.getNamespace(), "textures/" + id.getPath() + ".png");
        ResourceLocation found;
        if (exists(directValue)) {
            found = directValue;
        } else if (exists(sprite(id.getNamespace(), id.getPath()))) {
            found = sprite(id.getNamespace(), id.getPath());
        } else if (exists(sprite("mcfriend", id.getPath()))) {
            // Ванильные спрайты 1.21 (сердца, еда, полоска опыта, кнопки, замок) в 1.20.1
            // отдельными файлами не лежат — их копии едут вместе с модом.
            found = sprite("mcfriend", id.getPath());
        } else {
            found = id;
        }

        TEXTURES.put(id, found);
        return found;
    }

    private static ResourceLocation sprite(String namespace, String path) {
        return new ResourceLocation(namespace, "textures/" + SPRITES + path + ".png");
    }

    private static boolean exists(ResourceLocation file) {
        return Minecraft.getInstance().getResourceManager().getResource(file).isPresent();
    }

    /** Width and height of the picture file, or {@code null} when it cannot be read. */
    public static int[] size(ResourceLocation id) {
        int[] wasThere = SIZES.get(id);
        if (wasThere != null) {
            return wasThere;
        }

        int[] found = readIt(texture2(id));
        SIZES.put(id, found);
        return found;
    }

    private static int[] readIt(ResourceLocation file) {
        try {
            Resource resource = Minecraft.getInstance().getResourceManager().getResource(file).orElse(null);
            if (resource == null) {
                return null;
            }

            try (InputStream stream = resource.open(); NativeImage picture2 = NativeImage.read(stream)) {
                return new int[]{picture2.getWidth(), picture2.getHeight()};
            }
        } catch (Exception didNotWork) {
            return null;
        }
    }

    /** Draw the whole picture into the rectangle, stretching it to fit. */
    public static void blitImage(GuiGraphics g, ResourceLocation id, int x, int y, int w, int h) {
        int[] size = size(id);
        int width = size == null || size[0] <= 0 ? w : size[0];
        int height = size == null || size[1] <= 0 ? h : size[1];
        g.blit(texture2(id), x, y, w, h, 0.0F, 0.0F, width, height, width, height);
    }

    /** Draw the part {@code (u, v, w, h)} of a {@code tw} × {@code th} picture into the rectangle. */
    public static void blitImage(GuiGraphics g, ResourceLocation id, int tw, int th, int x, int y, int u, int v, int w, int h) {
        g.blit(texture2(id), x, y, w, h, (float) u, (float) v, w, h, tw <= 0 ? w : tw, th <= 0 ? h : th);
    }
}
