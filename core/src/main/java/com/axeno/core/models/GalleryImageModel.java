package com.axeno.core.models;

import com.day.cq.dam.api.Asset;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.*;

import org.apache.sling.models.annotations.injectorspecific.Self;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

@Model(
        adaptables = Resource.class,
        defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL
)
public class GalleryImageModel {

    @Self
    private Resource assetResource;

    public String getTitle() {
        Asset asset = assetResource.adaptTo(Asset.class);
        if (asset == null) return assetResource.getName();

        String title = asset.getMetadataValue("dc:title");
        return (title == null || title.trim().isEmpty()) ? asset.getName() : title;
    }

    public String getUrl() {
        Asset asset = assetResource.adaptTo(Asset.class);
        if (asset == null) return "";

        return asset.getPath() + "/_jcr_content/renditions/original";
    }

    public String getCreatedDate() {
        Date created = assetResource.getValueMap().get("jcr:created", Date.class);
        if (created == null) return "N/A";

        return String.valueOf(created);
    }
}