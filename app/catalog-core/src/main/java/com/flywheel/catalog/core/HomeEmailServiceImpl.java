package com.flywheel.catalog.core;

import com.flywheel.catalog.api.model.homeemail.CaseAutomationModel;
import com.flywheel.catalog.api.repository.HomeEmailServiceRepository;
import com.flywheel.catalog.api.service.HomeEmailService;
import com.flywheel.commons.email.EmailRequest;
import org.assertj.core.util.Preconditions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.URLDataSource;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import java.io.*;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class HomeEmailServiceImpl implements HomeEmailService {

    @Autowired
    private HomeEmailServiceRepository homeEmailServiceRepository;

    @Value("${smtp.user}")
    private String mailUser;

    @Value("${smtp.password}")
    private String mailUserPassword;

    @Value("${smtp.fromAddress}")
    private String mailFromAddress;

    @Value("${smtp.host}")
    private String mailHost;

    @Value("${smtp.port}")
    private String mailPort;

    @Value("${smtp.tlsEnabled}")
    private String mailTlsEnabled;

    Logger LOGGER = LoggerFactory.getLogger(HomeEmailServiceImpl.class);

    @Override
    public boolean sendEmail(EmailRequest emailRequest, String emailType) {

        List<CaseAutomationModel> caseAutomationModelList = homeEmailServiceRepository.getCaseAutomationModelList(emailRequest.getBusinessUnitId());

        if (caseAutomationModelList != null && !caseAutomationModelList.isEmpty()) {
            return sendCaseAutomationStatusEmail(caseAutomationModelList,emailRequest,emailType);
        }
        return false;
    }


    private boolean sendCaseAutomationStatusEmail(List<CaseAutomationModel> caseAutomationBUEmailsList,
                                                  EmailRequest emailRequest, String emailType) {
        List<Map<String, String>> buDataMap = buildEmailList(caseAutomationBUEmailsList);
        LOGGER.info("BU List Size: {}" , buDataMap.size());
        LOGGER.info("Starts sending emails");

        Properties mailServerProperties = new Properties();
        mailServerProperties.setProperty("mail.smtp.host", Preconditions.checkNotNull(mailHost));
        mailServerProperties.setProperty("mail.smtp.port", Preconditions.checkNotNull(mailPort));
        mailServerProperties.setProperty("mail.smtp.starttls.enable", Preconditions.checkNotNull(mailTlsEnabled));


        // Get the Session object.
        Session session = Session.getInstance(mailServerProperties,
                new javax.mail.Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(mailUser, mailUserPassword);
                    }
                });

        buDataMap.forEach(emailMap -> {
            emailMap.forEach((bu, data) ->{
            try {
                Message message = new MimeMessage(session);

                message.setFrom(new InternetAddress(mailFromAddress, "Flywheel Admin"));

                List<String> emails = removeDuplicateEmails(data);
                int i = 0;
                String recipients = emails.stream().map(Objects::toString)
                        .collect(Collectors.joining(","));

                LOGGER.info("recipients :: {}",recipients);

                message.setRecipients(Message.RecipientType.BCC, InternetAddress.parse(recipients));


                InputStream inputStream = null;
                if(emailType.equalsIgnoreCase("oneSpace"))
                {
                    inputStream =  getClass().getClassLoader()
                            .getResourceAsStream("oneSpace.html");
                    message.setSubject("{name} is contacting you about collaborating with Flywheel Content Studio to enhance their product content.".replace("{name}", emailRequest.getName()));
                }
                if(emailType.equalsIgnoreCase("rbsCase"))
                {
                    inputStream =  getClass().getClassLoader()
                            .getResourceAsStream("rbsCase.html");
                    message.setSubject("{name} is contacting you about setting up RBS Case Automation for their product catalog!".replace("{name}", emailRequest.getName()));
                }
                if(emailType.equalsIgnoreCase("help"))
                {
                    inputStream =  getClass().getClassLoader()
                            .getResourceAsStream("help.html");
                    message.setSubject("{name} is contacting you about {reason}".replace("{name}", emailRequest.getName())
                            .replace("{reason}",emailRequest.getReason()));
                }

                StringBuilder textBuilder = new StringBuilder();
                try (Reader reader = new BufferedReader(new InputStreamReader
                        (inputStream, Charset.forName(StandardCharsets.UTF_8.name())))) {
                    int character = 0;
                    while ((character = reader.read()) != -1) {
                        textBuilder.append((char) character);
                    }
                }

                Multipart multipart = new MimeMultipart("related");

                BodyPart messageBodyPart = new MimeBodyPart();
                String content = textBuilder.toString().replace("{name}", emailRequest.getName());

                if(emailType.equalsIgnoreCase("help"))
                {
                    content = textBuilder.toString().replace("{name}", emailRequest.getName())
                            .replace("{reason}",emailRequest.getReason())
                            .replace("{description}",emailRequest.getDescription());
                }
                messageBodyPart.setContent(content, "text/html");
                multipart.addBodyPart(messageBodyPart);

                MimeBodyPart imagePart = new MimeBodyPart();
                imagePart.setHeader("Content-ID", "<image>");
                ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
                URL url = classLoader.getResource("flywheel.png");
                DataSource fileDataSource = new URLDataSource(url);
                imagePart.setDataHandler(new DataHandler(fileDataSource));
                multipart.addBodyPart(imagePart);

                message.setContent(multipart);

                // Send message
                Transport.send(message,mailUser,mailUserPassword);
                LOGGER.info("Email message Sent successfully to {} bu - {}" , Arrays.toString(emails.toArray()) , bu);

            } catch (MessagingException | IOException e) {
                e.printStackTrace();

            }
        });}  );
        LOGGER.info("All bu's done");
        return true;
    }


    private List<Map<String, String>> buildEmailList(List<CaseAutomationModel> caseAutomationModelList) {
        Map<String, String> emailAddressMap = null;
        List<Map<String, String>> emailList = new ArrayList<>();
        for (CaseAutomationModel model : caseAutomationModelList) {
            LOGGER.info("Business Unit ID: {}", model.getBusinessUnitId());

                if (emailAddressMap != null && emailAddressMap.containsKey(model.getBusinessUnitId()) && emailAddressMap.get(model.getBusinessUnitId())
                        .split(",").length < 50) {
                    LOGGER.info("second time: {}" , model.getBusinessUnitId());
                    String emailAddress = emailAddressMap.get(model.getBusinessUnitId());
                    emailAddress = new StringBuilder().append(emailAddress).append(",").append(model.getEmailAddress()).toString();
                    emailAddressMap.replace(model.getBusinessUnitId(), emailAddress);
                } else {
                    LOGGER.info("first Time: {}" , model.getBusinessUnitId());
                    emailAddressMap = new HashMap<>();
                    emailAddressMap.put(model.getBusinessUnitId(), model.getEmailAddress());
                    emailList.add(emailAddressMap);
                }

        }
        return emailList;
    }



    private List<String> removeDuplicateEmails(String emailAddress) {
        List<String> emails = new ArrayList<>();
        String[] emailArray = emailAddress.split(",");
        LOGGER.info("Emails Array Size: {}" , emailArray.length);
        for (String email : emailArray) {
            if (!emails.contains(email.trim())) {
                emails.add(email.trim());
            }
        }
        return emails;
    }

}
