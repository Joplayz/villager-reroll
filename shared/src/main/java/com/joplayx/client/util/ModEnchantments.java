package com.joplayx.client.util;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

/**
 * Enchantments that installed mods ship as data ({@code data/<namespace>/enchantment/<path>.json}).
 * Used only before a world is loaded, when there is no registry to ask. In a world the synced
 * enchantment registry is the source of truth and already includes every mod's enchantments.
 */
public final class ModEnchantments {
    private static List<String> cached;
    private ModEnchantments() {}

    public static synchronized List<String> installed() {
        if(cached!=null) return cached;
        Set<String> ids=new TreeSet<>();
        for(var mod:FabricLoader.getInstance().getAllMods())
            for(Path root:mod.getRootPaths()) collect(root,ids);
        cached=List.copyOf(ids);
        return cached;
    }

    /** Adds every non-vanilla enchantment id found under {@code root/data}. Unreadable roots are skipped. */
    public static void collect(Path root,Set<String> ids) {
        Path data=root.resolve("data");
        if(!Files.isDirectory(data)) return;
        try(Stream<Path> namespaces=Files.list(data)) {
            for(Path ns:namespaces.toList()) {
                String namespace=ns.getFileName().toString().replace("/","");
                // Vanilla ids come from the fallback list; a mod overriding one of those files adds nothing new.
                if(namespace.equals("minecraft")) continue;
                Path dir=ns.resolve("enchantment");
                if(!Files.isDirectory(dir)) continue;
                try(Stream<Path> files=Files.walk(dir)) {
                    for(Path f:files.filter(f->f.getFileName().toString().endsWith(".json")).toList()) {
                        String path=dir.relativize(f).toString().replace('\\','/');
                        ids.add(namespace+":"+path.substring(0,path.length()-".json".length()));
                    }
                }
            }
        } catch(IOException|RuntimeException ignored) {
            // The in-world registry still covers anything missed here.
        }
    }
}
