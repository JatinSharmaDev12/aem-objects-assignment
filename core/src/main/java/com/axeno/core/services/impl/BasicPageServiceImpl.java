package com.axeno.core.services.impl;

import com.axeno.core.services.PageInfoService;
import com.day.cq.wcm.api.Page;
import com.google.gson.JsonObject;
import org.apache.sling.api.resource.Resource;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Component(service = PageInfoService.class,immediate = true,property = "mode=BasicPage")
public class BasicPageServiceImpl  implements PageInfoService {

    private static final Logger LOG = LoggerFactory.getLogger(BasicPageServiceImpl.class);

    @Override
    public JsonObject getProperties(Resource resource) {
        Page  page = resource.adaptTo(Page.class);
        JsonObject json = new JsonObject();
        String pageTitle = "";
        String pagePath="";
        if(page!=null)
        {
         pageTitle=page.getTitle();
         pagePath=page.getPath();
        }
        json.addProperty("Page Title: " , pageTitle);
        json.addProperty("Page Path: " , pagePath);
        return json;
    }
}
