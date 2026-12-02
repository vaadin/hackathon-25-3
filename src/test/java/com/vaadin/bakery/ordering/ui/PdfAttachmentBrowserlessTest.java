package com.vaadin.bakery.ordering.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.vaadin.bakery.Application;
import com.vaadin.bakery.TestLogin;
import com.vaadin.bakery.ordering.OrderService;
import com.vaadin.browserless.SpringBrowserlessTest;
import com.vaadin.flow.component.ComponentUtil;
import com.vaadin.flow.component.messages.MessageList;
import com.vaadin.flow.component.pdfviewer.PdfViewer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * A PDF in an order's conversation opens in the 25.4 PDF viewer, and only the
 * order it belongs to can read it. The dataset carries one, a cake brief on
 * order 75's question about a candle.
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
class PdfAttachmentBrowserlessTest extends SpringBrowserlessTest {

    private static final String WITH_BRIEF = "ORD-2026-000075";

    @Autowired
    private OrderService orders;

    @BeforeEach
    void signIn() {
        TestLogin.asBarista();
    }

    private Long briefId() {
        return orders.messages(WITH_BRIEF).stream()
                .flatMap(message -> message.attachments().stream())
                .filter(attachment -> "application/pdf".equals(attachment.contentType()))
                .findFirst().orElseThrow().id();
    }

    /** ADOPT-17. Clicking the attachment opens the viewer on it. */
    @Test
    void clickingThePdfOpensItInTheViewer() {
        navigate("orders/" + WITH_BRIEF, OrderDetailView.class);
        var panel = find(ConversationPanel.class).single();
        MessageList list = panel.list();
        int index = 0;
        while (list.getItems().get(index).getAttachments().isEmpty()) {
            index++;
        }

        var attachment = list.getItems().get(index).getAttachments().getFirst();
        assertEquals("application/pdf", attachment.mimeType(), "the type is the type");
        assertTrue(attachment.url().startsWith("attachments/"), "and the link is the link: " + attachment.url());

        ComponentUtil.fireEvent(list, new MessageList.AttachmentClickEvent(list, true, index, 0));

        var dialog = panel.pdfDialog();
        assertNotNull(dialog, "a dialog opened");
        assertTrue(dialog.isOpened());
        var viewer = (PdfViewer) dialog.getChildren().filter(PdfViewer.class::isInstance).findFirst().orElseThrow();
        assertEquals("cake-brief.pdf", viewer.getFileName());
    }

    /** ADOPT-18. Another order's reference does not reach this order's file. */
    @Test
    void anotherOrdersReferenceReadsNothing() {
        var id = briefId();

        assertTrue(orders.attachment(WITH_BRIEF, id).isPresent(), "its own order reads it");
        assertTrue(orders.attachment("ORD-2026-000001", id).isEmpty(), "another order does not");
        assertTrue(new String(orders.attachment(WITH_BRIEF, id).get().data(), 0, 5,
                java.nio.charset.StandardCharsets.ISO_8859_1).equals("%PDF-"), "and it is a PDF");
    }
}
