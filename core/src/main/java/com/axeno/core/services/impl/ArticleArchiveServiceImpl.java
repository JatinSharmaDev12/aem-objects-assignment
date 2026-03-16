package com.axeno.core.services.impl;

import com.axeno.core.services.ArticleArchiveService;
import com.axeno.core.services.ServiceUserResolverService;
import com.day.cq.replication.ReplicationActionType;
import com.day.cq.replication.ReplicationException;
import com.day.cq.replication.Replicator;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.day.cq.wcm.api.WCMException;
import com.google.gson.JsonObject;
import org.apache.sling.api.resource.ModifiableValueMap;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Session;

@Component(service = ArticleArchiveService.class)
public class ArticleArchiveServiceImpl implements ArticleArchiveService {

    private static final Logger LOG = LoggerFactory.getLogger(ArticleArchiveServiceImpl.class);

    private static final String NEWS_ROOT = "/content/newshub/en/news";
    private static final String ARCHIVE_ROOT = "/content/newshub/en/archive";
    private static final String ORIGINAL_PATH_PROPERTY = "originalPath";

    @Reference
    private ServiceUserResolverService resolverService;

    @Reference
    private Replicator replicator;

    @Override
    public JsonObject archiveArticle(String articlePath) {
        String validationMessage = validateArticlePath(articlePath);
        if (validationMessage != null) {
            return buildErrorResponse(validationMessage);
        }

        articlePath = articlePath.trim();

        try (ResourceResolver resolver = resolverService.getContentWriterResolver()) {

            PageManager pageManager = resolver.adaptTo(PageManager.class);
            if (pageManager == null) {
                return buildErrorResponse("Could not adapt to PageManager");
            }

            Page articlePage = pageManager.getPage(articlePath);
            if (articlePage == null) {
                return buildErrorResponse("Article not found");
            }

            Resource contentResource = articlePage.getContentResource();
            if (contentResource != null) {
                ModifiableValueMap properties = contentResource.adaptTo(ModifiableValueMap.class);
                if (properties != null) {
                    properties.put(ORIGINAL_PATH_PROPERTY, articlePath);
                } else {
                    return buildErrorResponse("Could not write metadata to article");
                }
            }

            String destinationPath = ARCHIVE_ROOT + "/" + articlePage.getName();

            if (pageManager.getPage(destinationPath) != null) {
                return buildErrorResponse("Archived article already exists at " + destinationPath);
            }


            moveArticleToArchive(pageManager, articlePage, destinationPath);

            Session session = resolver.adaptTo(Session.class);

            replicator.replicate(session, ReplicationActionType.DEACTIVATE, articlePath);
            replicator.replicate(session, ReplicationActionType.ACTIVATE, destinationPath);

            resolver.commit();

            return buildSuccessResponse(articlePath, destinationPath);

        } catch (PersistenceException e) {
            LOG.error("Persistence error while archiving article {}", articlePath, e);
            return buildErrorResponse("Failed to archive article : issues in resolver");
        } catch (WCMException e) {
            LOG.error("Unexpected error while moving article {}", articlePath, e);
            return buildErrorResponse("Unexpected error while moving  article");
        } catch (ReplicationException e) {
            LOG.error("Error in Replicating article on publish Instance {}", articlePath, e);
            return buildErrorResponse("Failed to archive article : Error in Replicating article on publish Instance ");
        }
    }

    private String validateArticlePath(String articlePath) {
        if (articlePath == null || articlePath.trim().isEmpty()) {
            return "articlePath is required";
        }

        if (!articlePath.trim().startsWith(NEWS_ROOT + "/")) {
            return "Only articles under " + NEWS_ROOT + " can be archived";
        }

        return null;
    }

    private void moveArticleToArchive(PageManager pageManager, Page articlePage, String destinationPath) throws WCMException {

        pageManager.move(articlePage, destinationPath, null, false, false, null);



    }

    private JsonObject buildSuccessResponse(String sourcePath, String destinationPath) {
        JsonObject response = new JsonObject();
        response.addProperty("success", true);
        response.addProperty("message", "Article archived successfully");
        response.addProperty("sourcePath", sourcePath);
        response.addProperty("destinationPath", destinationPath);
        return response;
    }

    private JsonObject buildErrorResponse(String message) {
        JsonObject response = new JsonObject();
        response.addProperty("success", false);
        response.addProperty("message", message);
        return response;
    }
}