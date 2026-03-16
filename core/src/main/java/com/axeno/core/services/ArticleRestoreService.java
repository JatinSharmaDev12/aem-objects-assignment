package com.axeno.core.services;

import com.google.gson.JsonObject;

public interface ArticleRestoreService {
    JsonObject restoreArticle(String archivePath);
}