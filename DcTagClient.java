package pl.dctag;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class DcTagClient implements ClientModInitializer {
    public static final String[] ICON_NAMES = {"Dymek", "Serce", "Gwiazda", "Korona", "Wlasna"};
    public static String nick = "droppedbyvex_";
    public static int icon = 0;
    public static boolean enabled = true;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("dctag.properties");

    @Override
    public void onInitializeClient() {
        load();
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("dctag", "main"));
        KeyMapping menu = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.dctag.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.consumeClick()) client.setScreen(new DcTagScreen());
        });
    }

    /** Ikonka (znak z wlasnej czcionki) + nick. */
    public static Component line() {
        Style font = Style.EMPTY.withFont(
                new FontDescription.Resource(Identifier.fromNamespaceAndPath("dctag", "icons")));
        String glyph = String.valueOf((char) (0xE000 + icon));
        return Component.empty()
                .append(Component.literal(glyph).setStyle(font))
                .append(Component.literal(" " + nick));
    }

    private static void load() {
        if (!Files.exists(FILE)) return;
        try (Reader in = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
            Properties p = new Properties();
            p.load(in);
            nick = p.getProperty("nick", nick);
            icon = Math.floorMod(Integer.parseInt(p.getProperty("icon", "0")), ICON_NAMES.length);
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
        } catch (IOException | NumberFormatException e) {
            System.err.println("dctag: nie moge wczytac ustawien: " + e.getMessage());
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("nick", nick);
        p.setProperty("icon", String.valueOf(icon));
        p.setProperty("enabled", String.valueOf(enabled));
        try (Writer out = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
            p.store(out, "dctag");
        } catch (IOException e) {
            System.err.println("dctag: nie moge zapisac ustawien: " + e.getMessage());
        }
    }
}
