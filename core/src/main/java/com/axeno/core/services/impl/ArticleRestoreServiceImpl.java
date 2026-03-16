package com.axeno.core.services.impl;

import com.axeno.core.services.ArticleRestoreService;
import com.axeno.core.services.ServiceUserResolverService;
import com.day.cq.replication.ReplicationActionType;
import com.day.cq.replication.ReplicationException;
import com.day.cq.replication.Replicator;
import com.day.cq.wcm.api.Page;
import com.day.cq.wcm.api.PageManager;
import com.day.cq.wcm.api.WCMException;
import com.google.gson.JsonObject;
import org.apache.sling.api.resource.PersistenceException;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.resource.ValueMap;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.jcr.Session;

@Component(service = ArticleRestoreService.class)
public class ArticleRestoreServiceImpl implements ArticleRestoreService {

    private static final Logger LOG = LoggerFactory.getLogger(ArticleRestoreServiceImpl.class);
    private static final String ARCHIVE_ROOT = "/content/newshub/en/archive";
    private static final String ORIGINAL_PATH_PROP = "originalPath";

    @Reference
    private ServiceUserResolverService resolverService;


    @Reference
    private Replicator replicator;


    @Override
    public JsonObject restoreArticle(String archivePath) {
        if (archivePath == null || !archivePath.startsWith(ARCHIVE_ROOT)) {
            return buildErrorResponse("Invalid path. Article must be inside " + ARCHIVE_ROOT);
        }

        try (ResourceResolver resolver = resolverService.getContentWriterResolver()) {
            PageManager pageManager = resolver.adaptTo(PageManager.class);
            Page archivedPage = pageManager.getPage(archivePath);

            if (archivedPage == null) {
                return buildErrorResponse("Archived article not found at: " + archivePath);
            }


            ValueMap properties = archivedPage.getProperties();
            String originalPath = properties.get(ORIGINAL_PATH_PROP, String.class);

            if (originalPath == null) {
                return buildErrorResponse("Cannot restore: Original path metadata is missing.");
            }


            if (pageManager.getPage(originalPath) != null) {
                return buildErrorResponse("Restore failed: A page already exists at " + originalPath);
            }

            pageManager.move(archivedPage, originalPath, null, false, false, null);

            Session session = resolver.adaptTo(Session.class);

            replicator.replicate(session, ReplicationActionType.ACTIVATE, originalPath);
            replicator.replicate(session, ReplicationActionType.DEACTIVATE, archivePath);
            resolver.commit();
            return buildSuccessResponse(archivePath, originalPath);

        } catch (PersistenceException | WCMException e) {
            LOG.error("Error restoring article {}", archivePath, e);
            return buildErrorResponse("Restore operation failed: " + e.getMessage());
        } catch (ReplicationException e) {
            LOG.error("Error Restoring article on publish instance {}",archivePath,e);
            return buildErrorResponse("Restore operation failed on Publish Instance : " + e.getMessage());
        }
    }

    private JsonObject buildSuccessResponse(String source, String destination) {
        JsonObject response = new JsonObject();
        response.addProperty("success", true);
        response.addProperty("message", "Article successfully restored");
        response.addProperty("restoredFrom", source);
        response.addProperty("restoredTo", destination);
        return response;
    }

    private JsonObject buildErrorResponse(String message) {
        JsonObject response = new JsonObject();
        response.addProperty("success", false);
        response.addProperty("message", message);
        return response;
    }
}