package com.axeno.core.servlets;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.HttpConstants;
import org.apache.sling.api.servlets.SlingAllMethodsServlet;
import org.apache.sling.servlets.annotations.SlingServletResourceTypes;
import org.osgi.service.component.annotations.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.Servlet;
import java.io.IOException;

@Component(service = Servlet.class)
@SlingServletResourceTypes(
        resourceTypes = "training/components/assignmentComponents/assignmentform",
        selectors="submit",
        extensions = "json",
        methods = HttpConstants.METHOD_POST
)
public class FormDetailServlet extends SlingAllMethodsServlet {


    private static final Logger LOG = LoggerFactory.getLogger(FormDetailServlet.class);
    private static final Gson GSON = new Gson();
    @Override
    protected void doPost(SlingHttpServletRequest request, SlingHttpServletResponse response) throws IOException {
        response.setContentType("application/json");
        response.setContentType("charset=UTF-8");

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        LOG.info("Form submit received for resource={}, email={}", request.getResource().getPath(), email);

        JsonObject json = new JsonObject();
        json.addProperty("Email: ",email);
        json.addProperty("Password: ",password);

        response.getWriter().write(GSON.toJson(json));
    }
}
