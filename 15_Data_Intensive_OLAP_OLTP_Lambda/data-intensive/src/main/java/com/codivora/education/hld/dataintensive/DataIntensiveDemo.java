package com.codivora.education.hld.dataintensive;

import java.util.List;

public final class DataIntensiveDemo {
  private DataIntensiveDemo() {}

  private static final List<SalesRecord> DATA =
      List.of(
          new SalesRecord("s1", "US", "book", 1200),
          new SalesRecord("s2", "US", "desk", 8000),
          new SalesRecord("s3", "US", "lamp", 4500),
          new SalesRecord("s4", "US", "pen", 250),
          new SalesRecord("s5", "EU", "pen", 300),
          new SalesRecord("s6", "EU", "desk", 7000),
          new SalesRecord("s7", "IN", "book", 900),
          new SalesRecord("s8", "IN", "lamp", 4000));

  public static void main(String[] args) {
    System.out.println("=== A. OLTP row store: point insert + get (row-at-a-time) ===");
    RowStore rows = new RowStore();
    DATA.forEach(rows::insert);
    System.out.println("get s3 -> " + rows.get("s3").orElseThrow());

    System.out.println(
        "\n=== B. OLAP: SUM(amount) WHERE region='US' — row store vs column store ===");
    AggResult rowAgg = rows.sumAmountByRegion("US");
    ColumnStore columns = new ColumnStore(4);
    columns.load(DATA);
    AggResult colAgg = columns.sumAmountByRegion("US");
    System.out.println(
        "row store    : sum="
            + rowAgg.sum()
            + " cellsRead="
            + rowAgg.cellsRead()
            + "  (every row, all 4 columns)");
    System.out.println(
        "column store : sum="
            + colAgg.sum()
            + " cellsRead="
            + colAgg.cellsRead()
            + "  (only region+amount, blocks without 'US' skipped)");

    System.out.println(
        "\n=== C. Lambda architecture: batch layer + speed layer -> serving view ===");
    LambdaView lambda = new LambdaView();
    DATA.stream().limit(5).forEach(lambda::append);
    lambda.runBatch();
    System.out.println("batch over first 5 events -> serving = " + lambda.servingView());
    DATA.stream().skip(5).forEach(lambda::append);
    System.out.println(
        "3 new events in speed layer -> serving = "
            + lambda.servingView()
            + "  (batch + realtime)");
    lambda.runBatch();
    System.out.println(
        "re-run batch -> speed resets -> serving = "
            + lambda.servingView()
            + "  (same totals, now fully batch)");
  }
}
