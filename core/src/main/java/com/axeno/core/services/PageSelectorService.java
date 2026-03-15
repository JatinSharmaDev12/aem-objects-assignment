package com.axeno.core.services;


import com.google.gson.JsonObject;
import org.apache.sling.api.resource.Resource;

public interface PageSelectorService {

    public PageInfoService getSelectorService(String selector);
}
