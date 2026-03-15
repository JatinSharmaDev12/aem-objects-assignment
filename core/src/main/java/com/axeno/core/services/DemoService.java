package com.axeno.core.services;

import com.adobe.cq.wcm.core.components.models.Page;

import java.util.Iterator;

public interface DemoService {
    public Iterator<Page> getPages();
}
