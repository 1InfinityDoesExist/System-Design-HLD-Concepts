package com.codivora.education.hld.databases.indexing;

public final class IndexingDemo {

  private IndexingDemo() {}

  public static void main(String[] args) {
    IndexedTable table = new IndexedTable();
    for (long id = 0; id < 1_000_000; id += 1000) {
      table.insert(new Row(id, "payload-" + id));
    }
    System.out.println("=== INDEX LOOKUP: hash vs sorted (n=" + table.size() + " rows) ===");
    System.out.println("rowsExamined makes the big-O concrete.");
    System.out.println();

    System.out.println("-- POINT lookup id = 500000 --");
    print(table.fullScanPoint(500_000));
    print(table.hashPoint(500_000));
    print(table.sortedPoint(500_000));
    System.out.println("  -> hash wins point lookups (single bucket hop).");
    System.out.println();

    System.out.println("-- RANGE lookup id BETWEEN 400000 AND 450000 --");
    print(table.fullScanRange(400_000, 450_000));
    print(table.hashRange(400_000, 450_000));
    print(table.sortedRange(400_000, 450_000));
    System.out.println("  -> sorted index wins ranges; a hash index has NO range order,");
    System.out.println("     so a range query degrades to a full scan.");
    System.out.println();
    System.out.println("Write-path note: B-tree updates in place (read-optimized);");
    System.out.println("LSM-tree appends to a memtable then compacts (write-optimized).");
  }

  private static void print(LookupResult r) {
    String support = r.supported() ? "" : "  [NOT natively supported]";
    System.out.println(
        "  "
            + pad(r.method())
            + " examined="
            + r.rowsExamined()
            + " found="
            + r.rowsFound()
            + support);
  }

  private static String pad(String s) {
    return String.format("%-46s", s);
  }
}
