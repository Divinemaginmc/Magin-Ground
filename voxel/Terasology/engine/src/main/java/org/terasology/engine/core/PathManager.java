// Copyright 2022 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0

package org.terasology.engine.core;

import com.google.common.collect.ImmutableList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.terasology.engine.utilities.OS;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.CodeSource;
import java.security.ProtectionDomain;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;


/**
 * Manager class that keeps track of the game's various paths and save directories.
 */
public final class PathManager {
    private static final Logger LOGGER = LoggerFactory.getLogger(PathManager.class);
    private static final String TERASOLOGY_FOLDER_NAME = "Terasology";
    private static final Path LINUX_HOME_SUBPATH = Paths.get(".local", "share", "terasology");

    private static final String SAVED_GAMES_DIR = "saves";
    private static final String RECORDINGS_LIBRARY_DIR = "recordings";
    private static final String LOG_DIR = "logs";
    private static final String SHADER_LOG_DIR = "shaders";
    private static final String MODULE_DIR = "modules";
    private static final String MODULE_CACHE_DIR = "cachedModules";
    private static final String SCREENSHOT_DIR = "screenshots";
    private static final String NATIVES_DIR = "natives";
    private static final String CONFIGS_DIR = "configs";
    private static final String SANDBOX_DIR = "sandbox";
    private static final String REGEX = "[^A-Za-z0-9-_ ]";

    private static PathManager instance;

    private Path installPath;
    private Path homePath;
    private Path savesPath;
    private Path recordingsPath;
    private Path logPath;
    private Path shaderLogPath;
    private Path currentWorldPath;
    private Path sandboxPath;

    private ImmutableList<Path> modPaths = ImmutableList.of();
    private Path screenshotPath;
    private Path nativesPath;
    private Path configsPath;

    private PathManager() {
        installPath = findInstallPath();
        homePath = installPath;
    }

    private static Path findInstallPath() {
        List<Path> installationSearchPaths = new ArrayList<>(2);

        // In a normal workspace or distribution, the jar with this code is somewhere near the natives directory.
        // Android DEX class loaders may not expose a CodeSource, so this location is optional and must not prevent the
        // app from starting; Android hosts install explicit paths before constructing the engine.
        Path codeLocation = findCodeLocation();
        if (codeLocation != null) {
            installationSearchPaths.add(codeLocation);
            LOGGER.atInfo().log("PathManager: Initial code location is " + codeLocation.toAbsolutePath());
        }

        // But that's not always true. This jar may be loaded from somewhere else on the classpath.
        // For example: CI runs module unit tests in a smaller workspace, and gradle gets engine.jar
        // the same as all its other dependencies, disconnected from the natives directory.
        //
        // Use the current directory as a fallback.
        Path currentDirectory = Paths.get("").toAbsolutePath();
        installationSearchPaths.add(currentDirectory);
        LOGGER.info("PathManager: Working directory is {}", currentDirectory);

        for (Path startPath : installationSearchPaths) {
            Path installationPath = findNativesHome(startPath, 5);
            if (installationPath != null) {
                return installationPath;
            }
        }

        LOGGER.error(
                "Native library installation directory not found. /n" +
                "Things will almost certainly crash as a result, /n" +
                "unless something else installed everything to java.library.path. /n" +
                "Searched: {}/n", installationSearchPaths
        );
        return currentDirectory;
    }

    private static Path findCodeLocation() {
        try {
            return codeLocationFrom(PathManager.class.getProtectionDomain());
        } catch (SecurityException e) {
            LOGGER.warn("PathManager: Access to the class code source was denied; "
                    + "falling back to the working directory.", e);
            return null;
        }
    }

    /**
     * Returns the code-source path when a class loader provides one. Android DEX class loaders may not have a
     * protection domain or code source, and some URL schemes cannot be represented as filesystem paths.
     *
     * @param protectionDomain the class protection domain, possibly absent
     * @return the source path, or {@code null} if the class loader does not expose a filesystem location
     */
    static Path codeLocationFrom(ProtectionDomain protectionDomain) {
        if (protectionDomain == null) {
            return null;
        }
        try {
            CodeSource codeSource = protectionDomain.getCodeSource();
            if (codeSource == null || codeSource.getLocation() == null) {
                return null;
            }
            return Paths.get(codeSource.getLocation().toURI());
        } catch (URISyntaxException | RuntimeException e) {
            LOGGER.warn("PathManager: Code source is not a filesystem path; "
                    + "falling back to the working directory.", e);
            return null;
        }
    }

    /**
     * Searches for a parent directory containing the natives directory
     *
     * @param startPath path to start from
     * @param maxDepth  max directory levels to search
     * @return the adjusted path containing the natives directory or null if not found
     */
    private static Path findNativesHome(Path startPath, int maxDepth) {
        int levelsToSearch = maxDepth;
        Path checkedPath = startPath;
        while (levelsToSearch > 0) {
            File dirToTest = new File(checkedPath.toFile(), NATIVES_DIR);
            if (dirToTest.exists()) {
                return checkedPath;
            }

            checkedPath = checkedPath.getParent();
            if (checkedPath.equals(startPath.getRoot())) {
                break;  // Uh oh, reached the root path, giving up.
            }
            levelsToSearch--;
        }
        return null;
    }

    /**
     *
     * @return An instance of the path manager for this execution.
     */
    public static PathManager getInstance() {
        if (instance == null) {
            instance = new PathManager();
        }
        return instance;
    }

    /**
     * INTERNAL: use only for testing!
     *
     * Inject a path manager instance to be used as the "singleton" instance.
     *
     * @param pathManager the new "singleton" instance, will be returned by subsequent calls to {@link #getInstance()}
     * @return the old path manager instance
     */
    static PathManager setInstance(PathManager pathManager) {
        PathManager oldInstance = instance;
        instance = pathManager;
        return oldInstance;
    }

    /**
     * Uses the given path as the home instead of the default home path.
     * @param rootPath Path to use as the home path.
     * @throws IOException Thrown when required directories cannot be accessed.
     */
    public void useOverrideHomePath(Path rootPath) throws IOException {
        this.homePath = rootPath.toRealPath();
        updateDirs();
    }

    /**
     * Configures explicit installation and user-data roots before engine initialization.
     *
     * <p>Platform hosts such as Android can use this to keep modules/assets and mutable game data under application-owned
     * directories instead of relying on desktop working-directory conventions.</p>
     *
     * @param installRoot directory containing installation resources, modules, and native libraries
     * @param userDataRoot directory for saves, configs, logs, and other writable data
     * @throws IOException if either directory cannot be created or accessed
     */
    public void useOverridePaths(Path installRoot, Path userDataRoot) throws IOException {
        this.installPath = createDirectory(installRoot);
        this.homePath = createDirectory(userDataRoot);
        updateDirs();
    }

    private static Path createDirectory(Path path) throws IOException {
        Files.createDirectories(path);
        return path.toRealPath();
    }

    /**
     * Uses a platform-specific default home path for this execution.
     * @throws IOException Thrown when required directories cannot be accessed.
     */
    public void useDefaultHomePath() throws IOException {
        switch (OS.get()) {
            case LINUX:
                homePath = Paths.get(System.getProperty("user.home")).resolve(LINUX_HOME_SUBPATH);
                break;
            case MACOSX:
                homePath = Paths.get(System.getProperty("user.home"), "Library", "Application Support", TERASOLOGY_FOLDER_NAME);
                break;
            case WINDOWS:
                // The PC facade resolves the shell's actual Saved Games/Documents folder. This fallback keeps the core
                // path manager independent of JNA and Swing for non-desktop hosts and tests.
                homePath = Paths.get(System.getProperty("user.home"), "Saved Games", TERASOLOGY_FOLDER_NAME);
                break;
            default:
                homePath = Paths.get(System.getProperty("user.home")).resolve(LINUX_HOME_SUBPATH);
                break;
        }
        updateDirs();
    }

    /**
     *
     * @return This execution's home path.
     */
    public Path getHomePath() {
        return homePath;
    }

    /**
     *
     * @return The path of the running installation.
     */
    public Path getInstallPath() {
        return installPath;
    }

    /**
     *
     * @return Path in which world saves are saved.
     */
    public Path getSavesPath() {
        return savesPath;
    }

    /**
     *
     * @return Path in which recordings are saved.
     */
    public Path getRecordingsPath() {
        return recordingsPath;
    }

    /**
     *
     * @return Path in which this execution's logs are saved.
     */
    public Path getLogPath() {
        return logPath;
    }

    /**
     *
     * @return Path in which this execution's shader logs are saved.
     */
    public Path getShaderLogPath() {
        return shaderLogPath;
    }

    /**
     *
     * @return List of paths to all of the modules.
     */
    public List<Path> getModulePaths() {
        return modPaths;
    }

    /**
     *
     * @return Path in which this execution's screen-shots are saved.
     */
    public Path getScreenshotPath() {
        return screenshotPath;
    }

    /**
     *
     * @return Path in which the game's native libraries are saved.
     */
    public Path getNativesPath() {
        return nativesPath;
    }

    /**
     *
     * @return Path in which the game's config files are saved.
     */
    public Path getConfigsPath() {
        return configsPath;
    }

    /**
     *
     * @return Path in which the modules are allowed to save files.
     */
    public Path getSandboxPath() {
        return sandboxPath;
    }

    /**
     * Updates all of the path manager's file/directory references to match the path settings. Creates directories if they don't already exist.
     * @throws IOException Thrown when required directories cannot be accessed.
     */
    private void updateDirs() throws IOException {
        savesPath = homePath.resolve(SAVED_GAMES_DIR);
        recordingsPath = homePath.resolve(RECORDINGS_LIBRARY_DIR);
        logPath = homePath.resolve(LOG_DIR);
        shaderLogPath = logPath.resolve(SHADER_LOG_DIR);
        screenshotPath = homePath.resolve(SCREENSHOT_DIR);
        nativesPath = installPath.resolve(NATIVES_DIR);
        configsPath = homePath.resolve(CONFIGS_DIR);
        if (currentWorldPath == null) {
            currentWorldPath = homePath;
        }
        sandboxPath = homePath.resolve(SANDBOX_DIR);

        modPaths = defaultModPaths();

        for (Path path : getAllPaths()) {
            try {
                Files.createDirectories(path);
            } catch (FileAlreadyExistsException e) {
                // It's okay if it exists as a symlink to a directory.
                if (!(Files.isSymbolicLink(path) && Files.isDirectory(path))) {
                    throw e;
                }
            }
        }

        // --------------------------------- Setup native paths ---------------------
        // Two layouts coexist, so they need two paths.
        //
        // LWJGL natives are extracted per architecture - natives/windows-amd64, natives/macos-arm64
        // and so on - because "natives-windows" is a substring of "natives-windows-arm64", so a
        // single directory had one architecture silently overwriting the other. JNBullet and JNLua
        // still extract to the legacy per-OS directory. Pointing every loader at one path leaves
        // whichever library is not in that path unable to load.
        final String legacyDirName;
        final String lwjglOsName;
        switch (OS.get()) {
            case WINDOWS:
                legacyDirName = "windows";
                lwjglOsName = "windows";
                break;
            case MACOSX:
                legacyDirName = "macosx";
                lwjglOsName = "macos";  // deliberately not "macosx" - matches the LWJGL classifier
                break;
            case LINUX:
                legacyDirName = "linux";
                lwjglOsName = "linux";
                break;
            default:
                throw new UnsupportedOperationException("Unsupported operating system: " + System.getProperty("os" +
                        ".name"));
        }
        final String natives = nativesPath.resolve(legacyDirName).toAbsolutePath().toString();
        final String lwjglNatives =
                nativesPath.resolve(lwjglOsName + "-" + nativeArchName()).toAbsolutePath().toString();

        System.setProperty("org.lwjgl.librarypath", lwjglNatives);
        System.setProperty("net.java.games.input.librarypath", natives);  // libjinput
        System.setProperty("org.terasology.librarypath", natives); // JNBullet

    }

    /**
     * "amd64" or "arm64", matching the suffix on the native directories produced by the build.
     *
     * <p>The JVM reports "aarch64" for arm64 on every OS, and "amd64" or "x86_64" depending on the
     * platform for the other - normalize both down to the two buckets LWJGL ships classifiers for.
     * Kept in step with {@code nativeArchName()} in build-logic's {@code exec.kt}, which names the
     * directories this resolves against.
     */
    private static String nativeArchName() {
        String arch = System.getProperty("os.arch");
        switch (arch) {
            case "aarch64":
            case "arm64":
                return "arm64";
            case "amd64":
            case "x86_64":
                return "amd64";
            default:
                throw new UnsupportedOperationException("Unsupported native architecture: " + arch);
        }
    }

    protected ImmutableList<Path> defaultModPaths() throws IOException {
        Path homeModPath = homePath.resolve(MODULE_DIR);
        Path modCachePath = homePath.resolve(MODULE_CACHE_DIR);

        if (homePath.equals(installPath)) {
            return ImmutableList.of(modCachePath, homeModPath);
        } else {
            Path installModPath = installPath.resolve(MODULE_DIR);
            return ImmutableList.of(installModPath, modCachePath, homeModPath);
        }
    }

    public Path getHomeModPath() {
        return modPaths.get(0);
    }

    public Path getSavePath(String title) {
        return getSavesPath().resolve(title.replaceAll(REGEX, ""));
    }

    public Path getRecordingPath(String title) {
        return getRecordingsPath().resolve(title.replaceAll(REGEX, ""));
    }

    public Path getSandboxPath(String title) {
        return getSandboxPath().resolve(title.replaceAll(REGEX, ""));
    }

    /**
     * The Path value from a Field.
     *
     * Provided as a workaround for the fact that we can't have checked exceptions in iterator methods.
     */
    private Path getField(Field field) {
        try {
            return (Path) field.get(this);
        } catch (IllegalAccessException e) {
            throw new RuntimeException("Failed to get own field " + field, e);
        }
    }

    /** All Paths known to this PathManager. */
    private List<Path> getAllPaths() {
        // This uses reflection to be less likely to be out of date after we add more Path fields.
        List<Path> allPaths = Arrays.stream(PathManager.class.getDeclaredFields())
                .filter(field -> Path.class.isAssignableFrom(field.getType()))
                .map(this::getField).collect(Collectors.toList());
        allPaths.addAll(modPaths);
        return allPaths;
    }
}
