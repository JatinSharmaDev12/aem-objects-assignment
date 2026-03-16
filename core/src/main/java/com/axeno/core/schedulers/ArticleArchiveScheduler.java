package com.axeno.core.schedulers;

import com.axeno.core.config.ArticleArchiverConfig;


import org.apache.sling.api.resource.*;
import org.apache.sling.event.jobs.JobManager;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Modified;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

import static org.apache.xmlbeans.impl.util.XsTypeConverter.printDateTime;

@Component(
        service = Runnable.class ,
        immediate = true,
        property = {
        "scheduler.expression=0 0 3 * * ?",
        "scheduler.concurrent=false"
        }

)
@Designate(ocd=ArticleArchiverConfig.class)
public class ArticleArchiveScheduler implements Runnable  {

    private static final Logger LOG = LoggerFactory.getLogger(ArticleArchiveScheduler.class);

    private ArticleArchiverConfig config;

    @Reference
    private JobManager jobManager;

    @Activate
    @Modified
    protected void activate(ArticleArchiverConfig config)
    {
        this.config=config;
    }

    @Override
    public void run() {

        LOG.info("Submitting Article Archive Job");
        Map<String, Object> jobProperties = new HashMap<>();

        jobProperties.put("newsRoot",config.news_root());
        jobProperties.put("archiveRoot",config.archive_root());
        jobProperties.put("daysLimit",config.days_limit());
        jobProperties.put("batchSize",config.batch_size());
        jobManager.addJob("newshub/article/archive",jobProperties);
    }

}