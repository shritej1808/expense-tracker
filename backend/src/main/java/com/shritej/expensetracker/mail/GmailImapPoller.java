package com.shritej.expensetracker.mail;

import com.shritej.expensetracker.service.IngestService;
import jakarta.mail.*;
import jakarta.mail.search.FlagTerm;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.mail-poller.enabled", havingValue = "true")
public class GmailImapPoller {
    private static final Logger log = LoggerFactory.getLogger(GmailImapPoller.class);
    private final IngestService ingest;
    private final String user, password, folder;

    public GmailImapPoller(IngestService ingest, @Value("${app.mail-poller.username}") String user,
                           @Value("${app.mail-poller.app-password}") String password,
                           @Value("${app.mail-poller.folder}") String folder) {
        this.ingest = ingest;
        this.user = user;
        this.password = password;
        this.folder = folder;
    }

    @Scheduled(fixedDelayString = "${app.mail-poller.poll-ms}")
    public void poll() {
        Properties p = new Properties();
        p.put("mail.store.protocol", "imaps");
        try (Store store = Session.getInstance(p).getStore()) {
            store.connect("imap.gmail.com", user, password);
            Folder f = store.getFolder(folder);
            f.open(Folder.READ_WRITE);
            for (Message m : f.search(new FlagTerm(new Flags(Flags.Flag.SEEN), false))) {
                String text = text(m);
                LocalDateTime at = m.getReceivedDate() == null ? LocalDateTime.now()
                        : LocalDateTime.ofInstant(m.getReceivedDate().toInstant(), ZoneId.of("Asia/Kolkata"));
                ingest.ingest(text, "EMAIL", at).ifPresent(t -> log.info("Ingested {} {} {}", t.getBank(), t.getType(), t.getAmount()));
            }
            f.close(false);
        } catch (Exception e) {
            log.warn("Mail poll failed: {}", e.getMessage());
        }
    }

    private static String text(Part p) throws Exception {
        if (p.isMimeType("text/plain")) return (String) p.getContent();
        if (p.isMimeType("text/html")) return ((String) p.getContent()).replaceAll("<[^>]+>", " ");
        if (p.isMimeType("multipart/*")) {
            Multipart mp = (Multipart) p.getContent();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < mp.getCount(); i++) sb.append(text(mp.getBodyPart(i))).append(' ');
            return sb.toString();
        }
        return "";
    }
}
