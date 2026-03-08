package com.axeno.core.servlets;

import com.axeno.core.services.ArticleArchiveService;
import com.google.gson.JsonObject;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Servlet;
import java.io.IOException;

@Component(service = Servlet.class)
@SlingServletPaths("/bin/newshub/archive")
public class ArticleArchiveServlet extends SlingAllMethodsServlet {

    @Reference
    private ArticleArchiveService articleArchiveService;

    @Override
    protected void doPost(SlingHttpServletRequest request,
                          SlingHttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String articlePath = request.getParameter("articlePath");

        JsonObject result = articleArchiveService.archiveArticle(articlePath);

        boolean success = result.has("success") && result.get("success").getAsBoolean();
        response.setStatus(success ? SlingHttpServletResponse.SC_OK : SlingHttpServletResponse.SC_BAD_REQUEST);

        response.getWriter().write(result.toString());
    }
}