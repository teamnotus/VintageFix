package org.embeddedt.vintagefix.dynamicresources.helpers;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.resources.DefaultResourcePack;
import org.embeddedt.vintagefix.VintageFix;
import org.embeddedt.vintagefix.dynamicresources.ResourcePackHelper;
import org.embeddedt.vintagefix.util.Util;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.*;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipError;

public class DefaultPackAdapter implements ResourcePackHelper.Adapter<DefaultResourcePack> {
    private static List<String> walkAssets(Path basePath, Predicate<String> filter) throws IOException {
        if(!Files.exists(basePath))
            return ImmutableList.of();
        try (Stream<Path> stream = Files.walk(basePath)) {
            return stream.map(basePath::relativize).map(p -> "/assets/" + Util.normalizePathToString(p))
                    .filter(filter)
                    .collect(Collectors.toList());
        }
    }

    /**
     * Walk all file systems that the DefaultResourcePack would normally access. This includes the main mcassetsroot jar,
     * and any other jars on the classpath.
     * <p>
     * This method is synchronized to avoid multiple threads concurrently opening and closing filesystems, which can
     * cause weird filesystem not found errors.
     */
    private static synchronized Iterator<String> walkFileSystems(Class<?> clz, Predicate<String> filter) throws IOException {
        Set<String> set;
        FileSystem mainFs;
        try {
            URI uri = clz.getResource("/assets/.mcassetsroot").toURI();
            if ("jar".equals(uri.getScheme())) {
                try {
                    mainFs = FileSystems.getFileSystem(uri);
                } catch (FileSystemNotFoundException var11) {
                    mainFs = FileSystems.newFileSystem(uri, Collections.emptyMap());
                }
            } else
                throw new IOException("Wrong URI scheme: " + uri.getScheme());
        } catch (URISyntaxException e) {
            throw new IOException("Couldn't list vanilla resources", e);
        }
        set = new HashSet<>(walkAssets(mainFs.getPath("/assets"), filter));
        mainFs.close();
        if(clz.getClassLoader() instanceof URLClassLoader) {
            URLClassLoader cl = (URLClassLoader)clz.getClassLoader();
            for(URL url : cl.getURLs()) {
                // Only handle classpath entries we understand. Java 9+ adds jrt: and other providers that cannot be
                // turned into a jar filesystem, and some launchers expose synthetic schemes (asmgen:, etc).
                String protocol = url.getProtocol();
                if(!Objects.equals(protocol, "file") && !Objects.equals(protocol, "jar")) continue;
                List<String> newList = ImmutableList.of();
                URI uri = null;
                try {
                    if(Objects.equals(protocol, "file")) {
                        Path dirPath = Paths.get(url.toURI());
                        if(Files.isDirectory(dirPath)) {
                            newList = walkAssets(dirPath.resolve("assets"), filter);
                            if(newList.size() > 0)
                                set.addAll(newList);
                            continue;
                        }
                    }
                    // A jar: URL is already a filesystem URI; file: URLs need the jar: prefix.
                    uri = Objects.equals(protocol, "jar") ? url.toURI() : new URI("jar:" + url.toString());
                    boolean needClose = false;
                    FileSystem fs;
                    try {
                        fs = FileSystems.getFileSystem(uri);
                    } catch(FileSystemNotFoundException e) {
                        fs = FileSystems.newFileSystem(uri, Collections.emptyMap());
                        needClose = true;
                    }
                    try {
                        newList = walkAssets(fs.getPath("/assets"), filter);
                    } catch(IOException ignored) {}
                    if(newList.size() > 0)
                        set.addAll(newList);
                    if(needClose)
                        fs.close();
                } catch(IOException | URISyntaxException | RuntimeException | ZipError e) {
                    VintageFix.LOGGER.error("Error accessing resource pack on classpath{}", (uri != null ? " (with URI " + uri + ")" : null), e);
                }
            }
        }
        return set.iterator();
    }

    @Override
    public Iterator<String> getAllPaths(DefaultResourcePack pack, Predicate<String> filter) throws IOException {
        return walkFileSystems(DefaultResourcePack.class, filter);
    }
}
