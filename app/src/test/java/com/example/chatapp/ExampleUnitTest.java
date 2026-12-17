package com.example.chatapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.chatapp.models.Chatroom;
import com.example.chatapp.models.User;
import com.example.chatapp.util.Check;

import org.junit.Test;

import java.util.Date;

/** Plain JVM tests: run with `gradle test`, no phone needed. */
public class ExampleUnitTest {

    @Test
    public void usernameIsTakenFromEmail() {
        assertEquals("jane.doe", User.usernameFromEmail("jane.doe@mail.com"));
        assertEquals("noatsign", User.usernameFromEmail("noatsign"));
        assertEquals("", User.usernameFromEmail(null));
    }

    @Test
    public void emptyChecksTrimSpaces() {
        assertTrue(Check.isEmpty(null));
        assertTrue(Check.isEmpty("   "));
        assertFalse(Check.isEmpty(" hi "));
    }

    @Test
    public void passwordsMustMatchExactly() {
        assertTrue(Check.doStringsMatch("secret1", "secret1"));
        assertFalse(Check.doStringsMatch("secret1", "Secret1"));
        assertFalse(Check.doStringsMatch(null, "x"));
    }

    @Test
    public void chatroomActivityPrefersLastMessageTime() {
        Chatroom room = new Chatroom();
        assertEquals(0, room.activityTime());
        room.setTimestamp(new Date(1000));
        assertEquals(1000, room.activityTime());
        room.setLast_message_at(new Date(5000));
        assertEquals(5000, room.activityTime());
    }
}
