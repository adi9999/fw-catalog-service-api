package com.flywheel.catalog.api.service;

import com.flywheel.commons.email.EmailRequest;

public interface HomeEmailService {

    boolean sendEmail(EmailRequest emailRequest, String emailType);
}
