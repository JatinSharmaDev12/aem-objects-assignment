package com.axeno.core.services.impl;

import com.axeno.core.services.PageInfoService;
import com.axeno.core.services.PageSelectorService;
import com.google.gson.JsonObject;
import org.apache.sling.api.resource.Resource;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

@Component(service = PageSelectorService.class,immediate = true)
public class PageSelectorServiceImpl implements PageSelectorService {


    @Reference(target = "(mode=BasicPage)")
   private PageInfoService basicPageService;
  @Reference(target = "(mode=DetailPage)")
   private PageInfoService detailPageInfoService;


    @Override
    public PageInfoService getSelectorService(String selector) {
        if(selector.equals("info") || selector.equals("basic"))
        {
            return basicPageService;
        }
        else if(selector.equals("detailed"))
        {
           return detailPageInfoService;

        }
        // write correct code this
        return null;
    }
}
