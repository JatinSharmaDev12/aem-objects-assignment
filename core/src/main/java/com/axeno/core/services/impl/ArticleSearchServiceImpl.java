package com.axeno.core.services.impl;

import com.axeno.core.services.ArticleSearchService;
import com.axeno.core.services.ServiceUserResolverService;
import com.day.cq.search.PredicateGroup;
import com.day.cq.search.Query;
import com.day.cq.search.QueryBuilder;
import com.day.cq.search.result.Hit;
import com.day.cq.search.result.SearchResult;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import javax.jcr.Session;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;


@Component(service = ArticleSearchService.class)
public class ArticleSearchServiceImpl implements ArticleSearchService {

    private static final Logger LOG= LoggerFactory.getLogger(ArticleSearchServiceImpl.class);

    private static final String SEARCH_ROOT = "/content/newshub/en/news";

    @Reference
   private ServiceUserResolverService serviceUserResolverService;

    @Reference
    private QueryBuilder queryBuilder;

    private Query buildSearchQuery(String keyword,Session session)
    {
        keyword = keyword.toLowerCase();
        Map<String,String> predicates=new HashMap<>();
        predicates.put("path",SEARCH_ROOT);
        predicates.put("type","cq:Page");

        predicates.put("group.p.or","true");

        predicates.put("group.1_property", "jcr:content/jcr:title");
        predicates.put("group.1_property.operation", "like");
        predicates.put("group.1_property.value", "%" + keyword + "%");

        predicates.put("group.2_property", "jcr:content/subtitle");
        predicates.put("group.2_property.operation", "like");
        predicates.put("group.2_property.value", "%" + keyword + "%");

        predicates.put("orderby", "@jcr:content/cq:lastReplicated_publish");
        predicates.put("orderby.sort", "desc");
        LOG.info("Predicates: {}", predicates);
        return queryBuilder.createQuery(PredicateGroup.create(predicates),session);
    }

    @Override
    public JsonObject searchArticles(String keyword) {
       JsonArray resultArticlesArray= new JsonArray();
       JsonObject responseJson = new JsonObject();

       try(ResourceResolver resolver = serviceUserResolverService.getContentReaderResolver())
       {
           LOG.info("Service resolver user: {}", resolver.getUserID());
           Session session =resolver.adaptTo(Session.class);
           if(session==null)
           {
               LOG.error("Could not adapt ResourceResolver to Session");
               return responseJson;
           }
           Query query = buildSearchQuery(keyword,session);
           SearchResult searchResult = query.getResult();
           LOG.info("Total matches from service: {}", searchResult.getTotalMatches());
           long totalMatches = searchResult.getTotalMatches();
           for(Hit hit : searchResult.getHits())
           {
               JsonObject articleJson = mapHitToJson(hit);
               if(articleJson !=null)
               {
                   resultArticlesArray.add(articleJson);
               }
           }

           responseJson.addProperty("query", keyword);
           responseJson.addProperty("totalResults", totalMatches);
           responseJson.addProperty("resultsReturned", resultArticlesArray.size());
           responseJson.add("results", resultArticlesArray);
       }
       catch (RuntimeException e) {
           LOG.error("Error while searching articles for keyword: {}",keyword);
       }

       return responseJson;
    }

    private JsonObject mapHitToJson(Hit hit) {
        try {
            Resource pageResource = hit.getResource();
            LOG.info("Hit path from service: {}", hit.getPath());
            if (pageResource == null) {
                return null;
            }

            Resource contentResource = pageResource.getChild("jcr:content");
            if (contentResource == null) {
                return null;
            }

            JsonObject articleObj = new JsonObject();
            articleObj.addProperty("path", pageResource.getPath());
            articleObj.addProperty("title", contentResource.getValueMap().get("jcr:title", ""));
            articleObj.addProperty("subtitle", contentResource.getValueMap().get("subtitle", ""));
            articleObj.addProperty("url", pageResource.getPath() + ".html");

            Object publishDate = contentResource.getValueMap().get("cq:lastReplicated_publish");

            String formattedDate = "";

            if (publishDate instanceof Calendar) {
                Calendar calendar = (Calendar) publishDate;

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss");
                formattedDate = sdf.format(calendar.getTime());
            }
            articleObj.addProperty("publishDate", formattedDate);

            return articleObj;

        } catch (Exception e) {
            LOG.error("Error mapping search result", e);
            return null;
        }
    }
}
