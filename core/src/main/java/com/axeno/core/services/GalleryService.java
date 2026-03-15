package com.axeno.core.services;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;

import java.util.List;

public interface GalleryService {
    List<Resource> getImageAssets(String damFolderPath, ResourceResolver resolver);
}
