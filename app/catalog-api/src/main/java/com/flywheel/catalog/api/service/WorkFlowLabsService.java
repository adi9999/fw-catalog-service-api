package com.flywheel.catalog.api.service;

import com.flywheel.catalog.api.model.casecreator.WflGetTicketModel;

import java.io.IOException;
import java.nio.file.Path;

public interface WorkFlowLabsService {
    String createTicket(Long organizationId, String title, String description, String workflow)  throws IOException, InterruptedException;

    WflGetTicketModel getTicket(String ticketId) throws IOException, InterruptedException;

    String createAttachment(String discussionId, Path path) throws IOException, InterruptedException;
}
