package com.codivora.education.hld.consistency;

import java.util.List;

record ReadResult(VersionedValue value, List<String> replicas) {}
