package com.axeno.core.services;

import com.google.gson.JsonObject;

public interface ArticleSearchService {

    JsonObject searchArticles(String keyword);
}
