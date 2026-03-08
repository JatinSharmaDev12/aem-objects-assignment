package com.axeno.core.schedulers;

import com.axeno.core.config.ArticleArchiverConfig;
import com.axeno.core.services.ArticleArchiveService;
import com.axeno.core.services.ServiceUserResolverService;

import com.google.gson.JsonObject;

import org.apache.sling.api.resource.*;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Calendar;
import java.util.Iterator;

import static org.apache.xmlbeans.impl.util.XsTypeConverter.printDateTime;

@Component(service = Runnable.class, immediate = true)
@Designate(ocd = ArticleArchiverConfig.class)
public class ArticleArchiveScheduler implements Runnable {

    private static final Logger LOG = LoggerFactory.getLogger(ArticleArchiveScheduler.class);

    private ArticleArchiverConfig config;

    @Reference
    private ServiceUserResolverService resolverService;
    @Reference
    private ArticleArchiveService archiveService;

    @Activate
    @Modified
    protected void activate(ArticleArchiverConfig config) {
        this.config = config;
    }

    @Override
    public void run() {
        LOG.info("Starting Scanning Article Archiver Job...");

        int successCount = 0;
        int failureCount = 0;


        try (ResourceResolver resolver = resolverService.getContentWriterResolver()) {

            Iterator<Resource> oldArticles = findOldArticles(resolver);

            while (oldArticles.hasNext()) {
                Resource articleContent = oldArticles.next();
                String articlePath = articleContent.getParent().getPath();


                JsonObject result = archiveService.archiveArticle(articlePath);

                if(result.get("success").getAsBoolean())
                {
                    successCount++;

                }
                else{
                    LOG.error("Failed to archive {}: {}", articlePath, result.get("message").getAsString());
                    failureCount++;
                }

            }
            LOG.info("Archiver Summary: Success: {}, Failed: {}", successCount, failureCount);

        }
    }

    private Iterator<Resource> findOldArticles(ResourceResolver resolver) {
        Calendar limitDate = Calendar.getInstance();
        limitDate.add(Calendar.DAY_OF_YEAR , - config.days_limit());


        String query = "SELECT * FROM [cq:PageContent] AS s WHERE ISDESCENDANTNODE(s, '" + config.news_root() + "') " +
                "AND s.[cq:lastReplicated_publish] < CAST('" +
                printDateTime(limitDate) + "' AS DATE)";

        return resolver.findResources(query, "JCR-SQL2");
    }


}