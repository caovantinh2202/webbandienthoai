package utils;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashSet;
import java.util.Set;

public final class UploadStorage {

    private static final String CLIENT_ASSET_ROOT = "/assets/client/img/";
    private static final String ADMIN_ASSET_ROOT = "/assets/app/img/";

    private UploadStorage() {
    }

    public static void save(Part part, ServletContext context, String folder, String fileName) throws IOException {
        save(part, context, CLIENT_ASSET_ROOT, folder, fileName);
    }

    public static void saveAdmin(Part part, ServletContext context, String folder, String fileName) throws IOException {
        save(part, context, ADMIN_ASSET_ROOT, folder, fileName);
    }

    private static void save(Part part, ServletContext context, String assetRoot, String folder, String fileName) throws IOException {
        Set<Path> folders = resolveFolders(context, assetRoot, folder);
        if (folders.isEmpty()) {
            throw new IOException("Không tìm thấy thư mục lưu ảnh.");
        }

        Path primaryFile = null;
        for (Path targetFolder : folders) {
            Files.createDirectories(targetFolder);
            Path targetFile = targetFolder.resolve(fileName);
            if (primaryFile == null) {
                try (InputStream inputStream = part.getInputStream()) {
                    Files.copy(inputStream, targetFile, StandardCopyOption.REPLACE_EXISTING);
                }
                primaryFile = targetFile;
            } else {
                Files.copy(primaryFile, targetFile, StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    private static Set<Path> resolveFolders(ServletContext context, String assetRoot, String folder) {
        Set<Path> folders = new LinkedHashSet<>();
        String cleanFolder = normalizeFolder(folder);
        String realPath = context.getRealPath(assetRoot + cleanFolder);
        if (realPath == null || realPath.trim().isEmpty()) {
            return folders;
        }

        Path deployedFolder = Path.of(realPath).normalize();
        folders.add(deployedFolder);
        addSourceMirrorFolder(folders, deployedFolder);
        return folders;
    }

    private static void addSourceMirrorFolder(Set<Path> folders, Path deployedFolder) {
        String path = deployedFolder.toString();
        String marker = "\\build\\web\\";
        int markerIndex = path.indexOf(marker);
        if (markerIndex < 0) {
            return;
        }

        String projectRoot = path.substring(0, markerIndex);
        String suffix = path.substring(markerIndex + marker.length());
        folders.add(Path.of(projectRoot, "web").resolve(suffix).normalize());
    }

    private static String normalizeFolder(String folder) {
        String value = folder == null ? "" : folder.trim().replace('\\', '/');
        while (value.startsWith("/")) {
            value = value.substring(1);
        }
        while (value.endsWith("/")) {
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }
}
