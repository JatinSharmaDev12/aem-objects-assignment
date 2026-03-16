package com.axeno.core.services.impl;

import com.axeno.core.config.EmailServiceConfig;
import com.axeno.core.services.EmailService;
import com.day.cq.mailer.MessageGateway;
import com.day.cq.mailer.MessageGatewayService;
import org.apache.commons.mail.HtmlEmail;
import org.osgi.service.component.annotations.Activate;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.metatype.annotations.Designate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Component(service = EmailService.class,immediate = true)
@Designate(ocd = EmailServiceConfig.class)
public class EmailServiceImpl implements EmailService {
    private static final Logger LOG = LoggerFactory.getLogger(EmailServiceImpl.class);

    @Reference
    private MessageGatewayService messageGatewayService;

    private EmailServiceConfig config;

    @Activate
    protected  void activate(EmailServiceConfig config)
    {
        this.config=config;
        LOG.info("[EmailService] Configuration Activated");
    }

    @Override
    public boolean sendEmail()
    {
        try {
            MessageGateway<HtmlEmail> messageGateway = messageGatewayService.getGateway(HtmlEmail.class);

            if (messageGateway == null) {
                LOG.error("[EmailService] Message Gateway is null");
                return false;
            }
            HtmlEmail email = new HtmlEmail();
            email.setFrom(config.senderEmail(), config.senderName());

            email.addTo(config.receiverEmail(), config.receiverName());
            email.setSubject(config.emailSubject());
            email.setHtmlMsg("<h2>Hii , i am Assignment Email from EmailService </h2>");
            messageGateway.send(email);
            LOG.info("[EmailService] Email sent successfully to {}", config.receiverEmail());
        }catch (Exception e)
        {
            LOG.error("[EmailService] Failed to send email",e );
            return false;
        }
        return  true;
    }
}
