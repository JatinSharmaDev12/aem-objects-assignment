package com.axeno.core.jobs;

import com.axeno.core.services.ArticleArchiveService;
import com.axeno.core.services.ServiceUserResolverService;
import com.google.gson.JsonObject;
import org.apache.jackrabbit.util.ISO8601;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.event.jobs.Job;
import org.apache.sling.event.jobs.consumer.JobConsumer;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.List;

@Component(
        service = JobConsumer.class,
        property = {
                JobConsumer.PROPERTY_TOPICS + "=newshub/article/archive"
        }
)

public class ArticleArchiveJobConsumer implements JobConsumer {


    private static final Logger LOG = LoggerFactory.getLogger(ArticleArchiveJobConsumer.class);

    @Reference
    private ServiceUserResolverService resolverService;

    @Reference
    private ArticleArchiveService archiveService;



    @Override
    public JobResult process(Job job) {
        String newsRoot = job.getProperty("newsRoot",String.class);
        int batchSize = job.getProperty("batchSize",20);
        int daysLimit = job.getProperty("daysLimit",365);
        LOG.info("Processing archive job for {}",newsRoot );

        try(ResourceResolver resolver=resolverService.getContentWriterResolver())
        {
            Iterator<Resource> results = findOldArticles(resolver,newsRoot,daysLimit);

            List<Resource> articleList=new ArrayList<>();
            results.forEachRemaining(articleList::add);

            int totalArticles = articleList.size();
            LOG.info("Found {} articles",totalArticles);

            for(int i=0;i<totalArticles;i+=batchSize)
            {
                int batchEnd=Math.min(i+batchSize,totalArticles);

                for(int j=i;j<batchEnd;j++)
                {
                    Resource articleContent = articleList.get(j);
                    String articlePath = articleContent.getParent().getPath();

                    JsonObject result = archiveService.archiveArticle(articlePath);

                    if(!result.get("success").getAsBoolean())
                    {
                        LOG.error("Archiving failed for {}",articlePath);
                        resolver.revert();
                        return JobResult.FAILED;
                    }
                }
                resolver.commit();
                LOG.info("Batch {} - {} successfully committed",i,batchEnd);
            }

        } catch (PersistenceException e) {
            LOG.error("Archive job failed",e);
            return JobResult.FAILED;
        }
        return JobResult.OK;
    }

    private Iterator<Resource> findOldArticles(ResourceResolver resolver, String newsRoot, int daysLimit) {
        Calendar limitDate = Calendar.getInstance();
        limitDate.add(Calendar.DAY_OF_YEAR,-daysLimit);

        String query = "SELECT * FROM [cq:PageContent] AS s WHERE ISDESCENDANTNODE(s, '" + newsRoot + "') " +
                "AND s.[cq:lastReplicated] < CAST('" + ISO8601.format(limitDate) + "' AS DATE)";

        return resolver.findResources(query, "JCR-SQL2");

    }
}
