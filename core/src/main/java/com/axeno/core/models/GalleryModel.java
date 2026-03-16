package com.axeno.core.models;

import com.axeno.core.models.GalleryImageModel;
import com.axeno.core.services.GalleryService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.*;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.SlingObject;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import java.util.ArrayList;
import java.util.List;


@Model(
        adaptables = SlingHttpServletRequest.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class GalleryModel {

    @SlingObject
    private SlingHttpServletRequest request;

    @OSGiService
    private GalleryService galleryService;

    @ValueMapValue
    private String damFolderPath;

    public String getDamFolderPath() {
        return (damFolderPath == null || damFolderPath.trim().isEmpty()) ? "" : damFolderPath;
    }

    public List<GalleryImageModel> getImages() {
        List<Resource> assets = galleryService.getImageAssets(getDamFolderPath(), request.getResourceResolver());

        List<GalleryImageModel> models = new ArrayList<>();
        for (Resource r : assets) {
            GalleryImageModel img = r.adaptTo(GalleryImageModel.class);
            if (img != null) {
                models.add(img);
            }
        }
        return models;
    }
}