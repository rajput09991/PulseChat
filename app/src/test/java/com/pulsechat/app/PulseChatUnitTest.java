package com.pulsechat.app;

import com.pulsechat.app.model.ChatMessage;
import com.pulsechat.app.model.UserProfile;
import com.pulsechat.app.util.TimeUtils;
import com.pulsechat.app.util.ValidationUtils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * JVM unit tests for PulseChat validation, formatting, and model classes.
 */
public class PulseChatUnitTest {

    @Test
    public void validationUtils_checksEmailCorrectly() {
        assertTrue(ValidationUtils.isValidEmail("alex.morgan@example.com"));
        assertFalse(ValidationUtils.isValidEmail("invalid-email"));
        assertFalse(ValidationUtils.isValidEmail(""));
        assertFalse(ValidationUtils.isValidEmail(null));
    }

    @Test
    public void validationUtils_checksPasswordAndMatch() {
        assertTrue(ValidationUtils.isValidPassword("secret6"));
        assertFalse(ValidationUtils.isValidPassword("12345"));
        assertFalse(ValidationUtils.isValidPassword(null));

        assertTrue(ValidationUtils.doPasswordsMatch("secret6", "secret6"));
        assertFalse(ValidationUtils.doPasswordsMatch("secret6", "secret7"));
    }

    @Test
    public void timeUtils_handlesInvalidAndValidTimestamps() {
        assertEquals("", TimeUtils.formatMessageTime(0L));
        assertEquals("", TimeUtils.formatMessageTime(-100L));
        assertFalse(TimeUtils.formatMessageTime(1700000000000L).isEmpty());
    }

    @Test
    public void models_storeAndReturnExpectedFields() {
        UserProfile user = new UserProfile("u1", "Alex", "alex@example.com", "", "Online");
        assertEquals("u1", user.getUid());
        assertEquals("Alex", user.getDisplayName());
        assertEquals("Online", user.getStatusText());

        ChatMessage msg = new ChatMessage("m1", "Hello!", "u1", 1700000000000L);
        assertEquals("m1", msg.getMessageId());
        assertEquals("Hello!", msg.getText());
        assertEquals("u1", msg.getSenderId());
        assertEquals(1700000000000L, msg.getTimestamp());
    }
}
