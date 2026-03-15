package com.axeno.core.servlets;

import com.axeno.core.services.PageInfoService;
import com.axeno.core.services.PageSelectorService;
import com.google.gson.Gson;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import java.io.IOException;

@Component(service = Servlet.class)
@SlingServletResourceTypes(
        resourceTypes = "cq/Page",
        selectors = "info",
        extensions = "json",
        methods = HttpConstants.METHOD_GET
)
public class PageInfoServlet extends SlingSafeMethodsServlet {

    private static final Gson GSON = new Gson();
    private static final Logger LOGGER = LoggerFactory.getLogger(PageInfoServlet.class);

    @Reference
    PageSelectorService pageSelectorService;
    @Reference
    PageInfoService pageInfoService;
    @Override
    protected void doGet(SlingHttpServletRequest request,
                         SlingHttpServletResponse response) throws IOException {

        LOGGER.info("PageInfoServlet invoked for URL: {}", request.getRequestURI());

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        Resource resource = request.getResource();
        LOGGER.info("Resolved resource path: {}", resource.getPath());

        String selector = request.getRequestPathInfo().getSelectorString();

        pageInfoService =pageSelectorService.getSelectorService(selector);
        response.getWriter().write(GSON.toJson(pageInfoService.getProperties(resource)));



    }
}