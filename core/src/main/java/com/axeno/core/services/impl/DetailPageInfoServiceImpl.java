package com.axeno.core.services.impl;

import com.axeno.core.services.PageInfoService;
import com.day.cq.wcm.api.Page;
import com.google.gson.JsonObject;
import org.apache.sling.api.resource.Resource;

import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import java.util.Date;


@Component(service = PageInfoService.class,immediate = true,property = "mode=DetailPage")
public class DetailPageInfoServiceImpl implements PageInfoService {

   @Reference(target = "(mode=BasicPage)")
    PageInfoService basicPageService;


    @Override
    public JsonObject getProperties(Resource resource) {

        JsonObject jsonObject= basicPageService.getProperties(resource);
        Page detailedPage=resource.adaptTo(Page.class);

        assert detailedPage != null;
         Date pageCreationDate= detailedPage.getProperties().get("jcr:created", Date.class);
        Date pagePublishDate= detailedPage.getProperties().get("cq:lastReplicated_publish",Date.class);
        String pageResourceType=detailedPage.getProperties().get("sling:resourceType", String.class);
        String pageTemplate= detailedPage.getProperties().get("cq:template",String.class);

        jsonObject.addProperty("Page Creation Date: ", String.valueOf(pageCreationDate));
        jsonObject.addProperty("Page Publish Date: ", String.valueOf(pagePublishDate));

        jsonObject.addProperty("Page Resource Type: ",pageResourceType);
        jsonObject.addProperty("Page Template: ",pageTemplate);
        return jsonObject;

    }

}
