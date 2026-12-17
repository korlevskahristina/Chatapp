package com.example.chatapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import android.content.Context;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.chatapp.util.Avatars;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ExampleInstrumentedTest {

    @Test
    public void useAppContext() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("com.example.chatapp", appContext.getPackageName());
    }

    @Test
    public void everyAvatarNameResolvesToAPicture() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        for (String name : Avatars.NAMES) {
            assertNotEquals(name, 0, Avatars.resolve(context, name));
        }
        // Old numeric ids from v1 fall back to the default picture.
        assertEquals(R.drawable.cwm_logo, Avatars.resolve(context, "2131165276"));
    }
}
