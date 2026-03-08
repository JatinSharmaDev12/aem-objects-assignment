package com.axeno.core.servlets;

import com.axeno.core.services.ArticleRestoreService;
import com.google.gson.JsonObject;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Servlet;
import java.io.IOException;

@Component(service = Servlet.class)
@SlingServletPaths("/bin/newshub/restore")
public class ArticleRestoreServlet extends SlingAllMethodsServlet {

    @Reference
    private ArticleRestoreService restoreService;

    @Override
    protected void doPost(SlingHttpServletRequest request, SlingHttpServletResponse response)
            throws IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        String articlePath = request.getParameter("articlePath");

        JsonObject result = restoreService.restoreArticle(articlePath);


        response.getWriter().write(result.toString());
    }
}