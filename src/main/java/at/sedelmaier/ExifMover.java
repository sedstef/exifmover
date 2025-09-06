package at.sedelmaier;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.function.BiPredicate;
import java.util.logging.Logger;
import java.util.stream.Stream;

import org.apache.commons.imaging.Imaging;
import org.apache.commons.imaging.common.GenericImageMetadata.GenericImageMetadataItem;
import org.apache.commons.imaging.common.ImageMetadata;
import org.apache.commons.imaging.formats.jpeg.JpegImageMetadata;

public class ExifMover {
    public static void main(String[] args) throws Exception {
        Path baseDir = Path.of("G:\\Meine Ablage\\Fotos\\");
        try (Stream<Path> pathStream = Files.find(baseDir,                100,
                new BiPredicate<Path, BasicFileAttributes>() {
                    @Override
                    public boolean test(Path path, BasicFileAttributes basicFileAttributes) {
                        if (!Files.isDirectory(path))
                            try {
                                ImageMetadata metadata = Imaging.getMetadata(path.toFile());
                                if (metadata instanceof JpegImageMetadata jpegMetadata) {
                                    return jpegMetadata.getItems().stream()
                                            .map(GenericImageMetadataItem.class::cast)
                                            .anyMatch(item -> {
                                                //System.out.println(item);
                                                        return "Model".equals(item.getKeyword())
                                                                && "'KODAK EASYSHARE C713 ZOOM DIGITAL CAMERA'".equals(item.getText());
                                                    }
                                            );
                                } else {
                                    Logger.getLogger(ExifMover.class.getName()).info(path.toString() + ": Unsupported MetaData " + metadata);
                                }
                            } catch (Exception ex) {
                                Logger.getLogger(ExifMover.class.getName()).fine(path.toString() + ": " + ex.getMessage());
                                //throw new RuntimeException(ex.getMessage(), ex);
                            }
                        return false;
                    }
                }
        )
        ) {
            pathStream.forEach(path ->
            {

                Path target = baseDir.resolve("Maggi").resolve(baseDir.relativize(path));
                System.out.println(path.toString() + " -> " + target);
                try {
                    Files.createDirectories(target.getParent());
                    Files.copy(path,target, StandardCopyOption.REPLACE_EXISTING);
                    Files.delete(path);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }
            );
        }
        System.out.println("ready!");
    }
}
