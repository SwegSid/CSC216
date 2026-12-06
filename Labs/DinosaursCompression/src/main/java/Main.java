
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;


public class Main {

    public static void main(String[] args) throws IOException {
        String text = args.length > 0
                ? new String(Files.readAllBytes(Path.of(args[0])), StandardCharsets.UTF_8)
                : "Hello World";
        Path dir = Path.of(args.length > 1 ? args[1] : "output");
        Files.createDirectories(dir);

        Huffman.Compressed result = Huffman.compress(text);
        TableIO.write(dir.resolve("table.tsv"), result.table());
        Files.writeString(dir.resolve("compressed.txt"), result.bits(), StandardCharsets.UTF_8);

        if (result.table().size() <= 40) {
            System.out.printf("%-8s %9s  %s%n", "Symbol", "Frequency", "Code");
            for (Huffman.TableEntry e : result.table()) {
                System.out.printf("%-8s %9d  %s%n", TableIO.display(e.codePoint()), e.frequency(), e.code());
            }
            System.out.println();
        }
        if (result.bits().length() <= 200) {
            System.out.println("Compressed: " + result.bits());
        }

        // Round trip from what was written to disk
        List<Huffman.TableEntry> table = TableIO.read(dir.resolve("table.tsv"));
        String bits = Files.readString(dir.resolve("compressed.txt"), StandardCharsets.UTF_8);
        String restored = Huffman.decompress(bits, table);

        long originalBits = text.getBytes(StandardCharsets.UTF_8).length * 8L;
        System.out.printf("%d distinct symbols, %,d bits (UTF-8 original: %,d bits, %.1f%% of original, table not counted)%n",
                result.table().size(), result.bits().length(), originalBits,
                originalBits == 0 ? 0.0 : 100.0 * result.bits().length() / originalBits);
        System.out.println("Round trip matches original: " + restored.equals(text));
        System.out.println("Files written to " + dir.toAbsolutePath());
    }
}
