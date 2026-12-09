package com.joplayx;
import com.joplayx.client.util.ModEnchantments;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.file.*;
import java.util.*;
public class ModEnchantmentsTest {
    private static void touch(Path p) throws Exception { Files.createDirectories(p.getParent()); Files.writeString(p,"{}"); }
    @Test public void findsModEnchantmentsAndSkipsVanillaAndOtherData() throws Exception {
        Path root=Files.createTempDirectory("mod-root");
        touch(root.resolve("data/somemod/enchantment/lumberjack.json"));
        touch(root.resolve("data/somemod/enchantment/nested/deep_dive.json"));
        touch(root.resolve("data/othermod/enchantment/luck.json"));
        touch(root.resolve("data/minecraft/enchantment/power.json"));
        touch(root.resolve("data/somemod/recipe/card.json"));
        touch(root.resolve("data/somemod/enchantment/readme.txt"));
        Set<String> ids=new TreeSet<>();
        ModEnchantments.collect(root,ids);
        assertEquals(List.of("othermod:luck","somemod:lumberjack","somemod:nested/deep_dive"),List.copyOf(ids));
    }
    @Test public void rootWithoutDataAddsNothing() throws Exception {
        Set<String> ids=new TreeSet<>();
        ModEnchantments.collect(Files.createTempDirectory("empty-root"),ids);
        assertTrue(ids.isEmpty());
    }
}
