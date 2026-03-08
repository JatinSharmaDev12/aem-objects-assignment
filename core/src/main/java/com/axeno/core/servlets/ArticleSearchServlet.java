package com.axeno.core.servlets;


import com.axeno.core.services.ArticleSearchService;
import com.google.gson.JsonObject;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletPaths;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;


import javax.servlet.Servlet;
import javax.servlet.ServletException;
import java.io.IOException;

@Component(service = Servlet.class)
@SlingServletPaths("/bin/newshub/search")
public class ArticleSearchServlet extends SlingSafeMethodsServlet {

    @Reference
    private ArticleSearchService articleSearchService;
    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response) throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String keyword = request.getParameter("q");

        if (keyword == null || keyword.trim().isEmpty()) {

            JsonObject error = new JsonObject();
            error.addProperty("error", "Query parameter 'q' is required");

            response.setStatus(SlingHttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(error.toString());
            return;
        }

        JsonObject searchResult = articleSearchService.searchArticles(keyword.trim());

        response.setStatus(SlingHttpServletResponse.SC_OK);
        response.getWriter().write(searchResult.toString());
    }
}
