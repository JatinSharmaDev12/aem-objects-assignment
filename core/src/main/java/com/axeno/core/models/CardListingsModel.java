package com.axeno.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class CardListingsModel {

    @ValueMapValue
    private String cardTitle;
    @ValueMapValue
    private String cardSubtitle;
    @ValueMapValue
    private String cardDescription;
    @ValueMapValue
    private String fileReference;

    public String getFileReference() {
        return fileReference;
    }

    public String getCardDescription() {
        return cardDescription;
    }

    public String getCardSubtitle() {
        return cardSubtitle;
    }

    public String getCardTitle() {
        return cardTitle;
    }
}
