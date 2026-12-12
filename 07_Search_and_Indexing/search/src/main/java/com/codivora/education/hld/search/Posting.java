package com.codivora.education.hld.search;

import java.util.List;

record Posting(int docId, int termFrequency, List<Integer> positions) {}
