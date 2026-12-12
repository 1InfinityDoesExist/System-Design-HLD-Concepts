package com.codivora.education.hld.apidesign.service;

import com.codivora.education.hld.apidesign.domain.Tweet;
import java.util.List;

public record FeedResult(List<Tweet> tweets, Long nextCursor) {}
