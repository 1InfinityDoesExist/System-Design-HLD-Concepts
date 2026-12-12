package com.codivora.education.hld.databases.indexing;

record LookupResult(String method, int rowsExamined, int rowsFound, boolean supported) {

  static LookupResult of(String method, int rowsExamined, int rowsFound) {
    return new LookupResult(method, rowsExamined, rowsFound, true);
  }

  static LookupResult unsupported(String method, int rowsExamined, int rowsFound) {
    return new LookupResult(method, rowsExamined, rowsFound, false);
  }
}
