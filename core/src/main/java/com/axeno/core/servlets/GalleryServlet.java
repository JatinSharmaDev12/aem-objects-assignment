package com.axeno.core.servlets;

import com.day.cq.dam.api.Asset;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.resource.ResourceResolver;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.osgi.service.component.annotations.Component;

import javax.servlet.Servlet;
import java.io.IOException;
import java.util.*;

@Component(service = Servlet.class)
@SlingServletResourceTypes(
        resourceTypes = "training/components/assignmentComponents/gallery",
        selectors = "assets",
        extensions = "json",
        methods = "GET"
)
public class GalleryServlet extends SlingSafeMethodsServlet {

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    @Override
    protected void doGet(SlingHttpServletRequest request, SlingHttpServletResponse response) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String damPath = request.getParameter("path");
        if (damPath == null) {
            damPath = "/content/dam/wknd/site";
        }

        ResourceResolver resolver = request.getResourceResolver();
        Resource folder = resolver.getResource(damPath);

        List<String> assetPaths = new ArrayList<>();

        if (folder != null) {
            for (Resource child : folder.getChildren()) {


                if (!"dam:Asset".equals(child.getValueMap().get("jcr:primaryType", ""))) continue;

                Asset asset = child.adaptTo(Asset.class);
                if (asset == null) continue;

                String mime = asset.getMimeType();
                if (mime == null || !mime.startsWith("image/")) continue;

                assetPaths.add(asset.getPath());
            }
        }

        Map<String, Object> out = new HashMap<>();
        out.put("damPath", damPath);
        out.put("assets", assetPaths);

        response.getWriter().write(gson.toJson(out));
    }
}