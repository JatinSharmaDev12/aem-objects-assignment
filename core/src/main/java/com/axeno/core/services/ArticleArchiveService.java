package com.axeno.core.services;

import com.google.gson.JsonObject;

public interface ArticleArchiveService {
    JsonObject archiveArticle(String articlePath);
}