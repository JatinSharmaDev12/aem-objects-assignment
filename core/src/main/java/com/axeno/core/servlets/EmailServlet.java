package com.axeno.core.servlets;

import com.axeno.core.services.EmailService;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.SlingHttpServletResponse;
import org.apache.sling.api.servlets.SlingSafeMethodsServlet;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

import javax.servlet.Servlet;
import java.io.IOException;


@Component(
        service = Servlet.class,
        property = {
                   "sling.servlet.paths=/bin/send-email",
                "sling.servlet.methods=GET"
                }
)
public class EmailServlet extends SlingSafeMethodsServlet {

    @Reference
    private EmailService emailService;

    @Override
    protected void doGet(SlingHttpServletRequest request , SlingHttpServletResponse response) throws IOException {
        String outputResponse = "Email not sent";
        if(emailService.sendEmail()) outputResponse="Email Sent Successfully";
        response.getWriter().write(outputResponse);
    }
}
