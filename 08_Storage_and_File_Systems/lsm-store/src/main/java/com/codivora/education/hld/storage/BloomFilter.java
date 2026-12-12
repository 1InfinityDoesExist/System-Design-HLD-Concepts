package com.codivora.education.hld.storage;

import java.util.BitSet;

public final class BloomFilter {
  private final BitSet bits;
  private final int numBits;
  private final int numHashes;

  private BloomFilter(int numBits, int numHashes) {
    this.bits = new BitSet(numBits);
    this.numBits = numBits;
    this.numHashes = numHashes;
  }

  public static BloomFilter forKeys(int expectedKeys, int bitsPerKey) {
    if (expectedKeys < 1 || bitsPerKey < 1) {
      throw new IllegalArgumentException("expectedKeys and bitsPerKey must be positive");
    }
    int numBits = Math.max(8, expectedKeys * bitsPerKey);
    int numHashes = Math.max(1, (int) Math.round(bitsPerKey * Math.log(2)));
    return new BloomFilter(numBits, numHashes);
  }

  public void add(String key) {
    int[] hashes = doubleHash(key);
    for (int i = 0; i < numHashes; i++) {
      bits.set(index(hashes[0], hashes[1], i));
    }
  }

  public boolean mightContain(String key) {
    int[] hashes = doubleHash(key);
    for (int i = 0; i < numHashes; i++) {
      if (!bits.get(index(hashes[0], hashes[1], i))) {
        return false;
      }
    }
    return true;
  }

  public int numBits() {
    return numBits;
  }

  public int numHashes() {
    return numHashes;
  }

  private int index(int h1, int h2, int i) {
    long combined = (h1 & 0xffffffffL) + (long) i * (h2 & 0xffffffffL);
    return (int) Long.remainderUnsigned(combined, numBits);
  }

  private int[] doubleHash(String key) {
    int h1 = mix(key.hashCode());
    int h2 = mix(h1 ^ 0x9e3779b9) | 1;
    return new int[] {h1, h2};
  }

  private int mix(int x) {
    x ^= x >>> 16;
    x *= 0x85ebca6b;
    x ^= x >>> 13;
    x *= 0xc2b2ae35;
    x ^= x >>> 16;
    return x;
  }
}
