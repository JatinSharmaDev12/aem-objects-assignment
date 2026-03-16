package com.axeno.core.servlets;

import com.axeno.core.services.PracticeService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.propertytypes.ServiceDescription;

import javax.servlet.Servlet;
import java.io.IOException;

@Component(service = {Servlet.class})

@SlingServletResourceTypes(
        resourceTypes = "",
        methods = HttpConstants.METHOD_GET,
        extensions ="txt")

@ServiceDescription("Simple Demo Servlet")
public class ResourceTypeServlet extends SlingSafeMethodsServlet {
    private static final long serialVersionUID = 1L;

    @Reference
    PracticeService practiceService;
    @Override
    protected void doGet(final SlingHttpServletRequest request , final SlingHttpServletResponse response) throws IOException {
        response.setContentType("text/plain");
        response.getWriter().write("Hello World " + practiceService.getName());
    }
}
