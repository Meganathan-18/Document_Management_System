package com.dms.Management.System.service.email;

import org.springframework.stereotype.Service;

@Service
public class EmailService {

    public void sendShareInvite(
            String toEmail,
            String documentTitle,
            String ownerName
    ) {
        System.out.println(
                "Invite sent to " + toEmail +
                        " for document '" + documentTitle +
                        "' by " + ownerName
        );
    }
}
