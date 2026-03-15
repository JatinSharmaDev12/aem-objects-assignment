package com.axeno.core.models;

import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.DefaultInjectionStrategy;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.injectorspecific.ChildResource;
import org.apache.sling.models.annotations.injectorspecific.ValueMapValue;

import java.util.List;


@Model(adaptables = Resource.class, defaultInjectionStrategy = DefaultInjectionStrategy.OPTIONAL)
public class CardStyleAssignmentModel {

    // Style Properties
    @ValueMapValue
    private String styleTitle ;
    @ValueMapValue
    private String styleSubtitle;
    @ValueMapValue
    private String styleDescription;


    @ChildResource(name="cardListings")

    private List<CardListingsModel> cardListings;



    public String getStyleTitle() {
        return styleTitle;
    }

    public String getStyleSubtitle() {
        return styleSubtitle;
    }

    public String getStyleDescription() {
        return styleDescription;
    }
   public List<CardListingsModel> getCardListings() {
        return cardListings;
    }


}
