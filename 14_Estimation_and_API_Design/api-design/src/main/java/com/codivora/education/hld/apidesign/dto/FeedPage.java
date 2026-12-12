package com.codivora.education.hld.apidesign.dto;

import java.util.List;

public record FeedPage(List<TweetResponse> items, String nextCursor) {}
