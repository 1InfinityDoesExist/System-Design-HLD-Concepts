package com.codivora.education.hld.storage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public final class WriteAheadLog {
  private final Path path;

  public WriteAheadLog(Path path) {
    this.path = path;
    try {
      Files.deleteIfExists(path);
      Files.createFile(path);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  public void append(Row row) {
    String record =
        row.tombstone() ? "DEL\t" + row.key() : "PUT\t" + row.key() + "\t" + row.value();
    try {
      Files.writeString(
          path, record + System.lineSeparator(), StandardCharsets.UTF_8, StandardOpenOption.APPEND);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  public List<Row> replay() {
    List<Row> rows = new ArrayList<>();
    try {
      for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
        if (line.isBlank()) {
          continue;
        }
        String[] parts = line.split("\t", 3);
        if (parts[0].equals("DEL")) {
          rows.add(Row.tombstone(parts[1]));
        } else {
          rows.add(Row.live(parts[1], parts[2]));
        }
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return rows;
  }

  public void truncate() {
    try {
      Files.writeString(path, "", StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  public long byteSize() {
    try {
      return Files.size(path);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
