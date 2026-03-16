package com.axeno.core.config;

import org.osgi.service.metatype.annotations.AttributeDefinition;
import org.osgi.service.metatype.annotations.ObjectClassDefinition;

@ObjectClassDefinition(name = "Newshub Article Archiver Configuration")
public @interface ArticleArchiverConfig {

    @AttributeDefinition(name = "Cron Expression", description = "3:00 AM is 0 0 3 * * ?")
    String scheduler_expression() default "0 0 3 * * ?";

    @AttributeDefinition(name = "News Root Path")
    String news_root() default "/content/newshub/en/news";

    @AttributeDefinition(name = "Archive Root Path")
    String archive_root() default "/content/newshub/en/archive";

    @AttributeDefinition(name = "Archive After (Days)", description = "Articles older than this will be moved.")
    int days_limit() default 365;

    @AttributeDefinition(name = "Batch Size")
    int batch_size() default 20;
}