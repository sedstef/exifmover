package at.sedelmaier;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.function.BiPredicate;
import java.util.stream.Stream;

public class FindDuplicate {
    public static void main(String[] args) throws Exception {
        Path baseDir = Path.of("G:\\Meine Ablage\\Fotos\\");
        try (Stream<Path> pathStream = Files.find(baseDir,                100,
                new BiPredicate<Path, BasicFileAttributes>() {
                    @Override
                    public boolean test(Path path, BasicFileAttributes basicFileAttributes) {
                        return path.getFileName().toString().contains("_1_1.");
                    }
                }
        )
        ) {
            pathStream.forEach(path ->
            {
                Path duplicate = baseDir.relativize(path);
                Path original = baseDir.resolve(duplicate.getParent())
                        .resolve(duplicate.getFileName().toString().replace("_1_1.", "."));
                if(Files.exists(original)){
                    System.out.print(path.toString() + " -> "+ original.toString());
                    try {
                        if(Files.size(path) == Files.size(original)){
                            System.out.print(" same size ");
                        }
                        Files.delete(path);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                    System.out.println("");
                }
            }
            );
        }
        System.out.println("ready!");
    }
}
