package com.axeno.core.services.impl;

import com.day.cq.dam.api.Asset;
import com.axeno.core.services.GalleryService;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.service.component.annotations.Component;

import java.util.ArrayList;
import java.util.List;

@Component(service = GalleryService.class)
public class GalleryServiceImpl implements GalleryService {

    @Override
    public List<Resource> getImageAssets(String damFolderPath, ResourceResolver resolver) {
        List<Resource> out = new ArrayList<>();

        if (damFolderPath == null || damFolderPath.trim().isEmpty()) {
            damFolderPath = "/content/dam/ServletProj";
        }

        Resource folder = resolver.getResource(damFolderPath);
        if (folder == null) return out;

        for (Resource child : folder.getChildren()) {
            if (!"dam:Asset".equals(child.getValueMap().get("jcr:primaryType", ""))) continue;

            Asset asset = child.adaptTo(Asset.class);
            if (asset == null) continue;

            String mime = asset.getMimeType();
            if (mime == null || !mime.startsWith("image/")) continue;

            out.add(child);
        }

        return out;
    }
}