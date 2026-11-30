package ru.bsuedu.sem2.lab1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class MessageControllerTest {

    private MessageController controller;

    @BeforeEach
    void setUp() {
        controller = new MessageController();
    }

    @Test
    void getMessageByIndexReturnsMessageForValidIndex() {
        controller.publishMessage("Первое сообщение");

        var response = controller.getMessageByIndex(0);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("Первое сообщение", response.getBody());
    }

    @Test
    void getMessageByIndexReturnsNotFoundForInvalidIndex() {
        var response = controller.getMessageByIndex(0);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void blankMessageIsRejected() {
        var response = controller.publishMessage("  ");

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(controller.getAllMessages().isEmpty());
    }

    @Test
    void updateAndDeleteChangeMessageList() {
        controller.publishMessage("Старое сообщение");

        assertEquals(HttpStatus.OK,
                controller.updateMessage(0, "Новое сообщение").getStatusCode());
        assertEquals(List.of("Новое сообщение"), controller.getAllMessages());

        assertEquals(HttpStatus.OK, controller.deleteMessage(0).getStatusCode());
        assertTrue(controller.getAllMessages().isEmpty());
    }
}
