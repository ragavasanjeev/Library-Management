package library;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.Base64;

public final class LibraryDataStore {
    public LibraryService load(Path path) throws IOException {
        LibraryService library = new LibraryService();
        if (!Files.exists(path)) {
            return library;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    loadRecord(library, line.split("\t", -1));
                } catch (RuntimeException e) {
                    throw new IOException("Invalid library data at line " + lineNumber + ".", e);
                }
            }
        }

        try {
            library.validateRestoredData();
        } catch (RuntimeException e) {
            throw new IOException("Library data contains inconsistent records.", e);
        }
        return library;
    }

    public void save(Path path, LibraryService library) throws IOException {
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Path temporaryFile = path.resolveSibling(path.getFileName().toString() + ".tmp");
        try {
            writeData(temporaryFile, library);
            try {
                Files.move(temporaryFile, path, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicMoveFailure) {
                Files.move(temporaryFile, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    private void writeData(Path path, LibraryService library) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            for (Book book : library.getBooks()) {
                writer.write("B\t" + book.getId() + "\t" + encode(book.getTitle()) + "\t"
                        + encode(book.getAuthor()) + "\t" + encode(book.getIsbn()) + "\t"
                        + book.getTotalCopies());
                writer.newLine();
            }
            for (Member member : library.getMembers()) {
                writer.write("M\t" + member.getId() + "\t" + encode(member.getName()) + "\t"
                        + encode(member.getEmail()));
                writer.newLine();
            }
            for (Loan loan : library.getLoans()) {
                writer.write("L\t" + loan.getBookId() + "\t" + loan.getMemberId() + "\t"
                        + loan.getBorrowedOn() + "\t" + loan.getDueOn());
                writer.newLine();
            }
        }
    }

    private void loadRecord(LibraryService library, String[] fields) {
        if (fields.length == 0) {
            throw new IllegalArgumentException("Empty record.");
        }
        switch (fields[0]) {
            case "B":
                requireFieldCount(fields, 6);
                library.restoreBook(new Book(positiveInt(fields[1]), decode(fields[2]),
                        decode(fields[3]), decode(fields[4]), positiveInt(fields[5])));
                break;
            case "M":
                requireFieldCount(fields, 4);
                library.restoreMember(new Member(positiveInt(fields[1]), decode(fields[2]),
                        decode(fields[3])));
                break;
            case "L":
                requireFieldCount(fields, 5);
                library.restoreLoan(new Loan(positiveInt(fields[1]), positiveInt(fields[2]),
                        LocalDate.parse(fields[3]), LocalDate.parse(fields[4])));
                break;
            default:
                throw new IllegalArgumentException("Unknown record type.");
        }
    }

    private static void requireFieldCount(String[] fields, int expected) {
        if (fields.length != expected) {
            throw new IllegalArgumentException("Unexpected field count.");
        }
    }

    private static int positiveInt(String value) {
        int parsed = Integer.parseInt(value);
        if (parsed < 1) {
            throw new IllegalArgumentException("Expected a positive number.");
        }
        return parsed;
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }
}
