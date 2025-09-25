package guru.qa.rangiffler.tests.e2e.utils;

import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import org.apache.commons.io.FileUtils;
import org.springframework.core.io.ClassPathResource;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Paths;
import java.util.Base64;
import java.util.Objects;

@UtilityClass
public class IOUtil {

    @SneakyThrows
    public static String getImageAsBase64(String imageName) {
        URL res = IOUtil.class.getClassLoader().getResource("image/" + imageName);
        File imageFile = Paths.get(Objects.requireNonNull(res).toURI()).toFile();
        byte[] fileContent = FileUtils.readFileToByteArray(imageFile);
        return "data:image/png;base64," + Base64.getEncoder().encodeToString(fileContent);
    }

    @SneakyThrows
    public static @Nonnull InputStream getInputStream(@Nonnull String resourcePath) {
        return new ClassPathResource(resourcePath).getInputStream();
    }

    @SneakyThrows
    public static @Nullable BufferedImage getBufferedImage(String resourcePath) {
        return ImageIO.read(getInputStream(resourcePath));
    }

    @SneakyThrows
    public static void writeBufferedImage(BufferedImage image, String resourcePath) {
        File file = new File("src/test/resources/" + resourcePath);
        ImageIO.write(image, "png", file);
    }

    @SneakyThrows
    public static @Nonnull byte[] writePngImageToByteArr(BufferedImage image) {
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            ImageIO.write(image, "png", os);
            return os.toByteArray();
        }
    }
}
