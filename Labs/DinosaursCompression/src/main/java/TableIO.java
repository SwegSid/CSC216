

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Reads and writes the frequency/code table as a tab-separated file. */
public final class TableIO {

    private static final String HEADER = "codepoint\tsymbol\tfrequency\tcode";

    private TableIO() {}

    public static void write(Path file, List<Huffman.TableEntry> table) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            w.write(HEADER);
            w.write('\n');
            for (Huffman.TableEntry e : table) {
                w.write(e.codePoint() + "\t" + display(e.codePoint()) + "\t" + e.frequency() + "\t" + e.code() + "\n");
            }
        }
    }

    /** Only the codepoint, frequency and code columns are used; the symbol column is for humans. */
    public static List<Huffman.TableEntry> read(Path file) throws IOException {
        List<Huffman.TableEntry> table = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line = r.readLine(); // header
            while ((line = r.readLine()) != null) {
                if (line.isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\t", -1);
                if (parts.length != 4) {
                    throw new IOException("bad table row: " + line);
                }
                table.add(new Huffman.TableEntry(
                        Integer.parseInt(parts[0]), Long.parseLong(parts[2]), parts[3]));
            }
        }
        return table;
    }

    /** Human-readable name for a symbol (whitespace would otherwise be invisible). */
    public static String display(int codePoint) {
        return switch (codePoint) {
            case ' ' -> "space";
            case '\n' -> "\\n";
            case '\r' -> "\\r";
            case '\t' -> "\\t";
            default -> new String(Character.toChars(codePoint));
        };
    }
}
