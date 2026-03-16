package com.axeno.core.services;

import com.google.gson.JsonObject;
import org.apache.sling.api.resource.Resource;

public interface PageInfoService {

    public JsonObject getProperties(Resource resource);
}
