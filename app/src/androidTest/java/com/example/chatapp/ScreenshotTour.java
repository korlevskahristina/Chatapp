package com.example.chatapp;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.openActionBarOverflowOrOptionsMenu;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;

import android.content.Context;
import android.graphics.Bitmap;
import android.os.SystemClock;
import android.view.View;
import android.widget.EditText;

import androidx.recyclerview.widget.RecyclerView;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.ViewInteraction;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.chatapp.ui.LoginActivity;

import org.hamcrest.Matcher;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Walks through the whole app like a person would and saves a screenshot of each screen.
 * Runs on GitHub against the local Firebase emulators (see .github/workflows/screenshots.yml),
 * so it never touches the real Firebase project.
 */
@RunWith(AndroidJUnit4.class)
public class ScreenshotTour {

    private static final long TIMEOUT_MS = 20_000;
    private static final String ROOM = "Weekend plans";
    private static final String ANNA_MSG_1 = "Hi everyone! 👋";
    private static final String ANNA_MSG_2 = "Who's up for a picnic on Saturday?";
    private static final String BEN_MSG = "Count me in! I'll bring strawberries 🍓";

    private final Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
    private int shotNumber = 0;

    @Test
    public void tour() {
        ActivityScenario.launch(LoginActivity.class);
        waitFor(() -> onView(withId(R.id.email_sign_in_button)));
        shot("login");

        // --- Anna registers, creates a room and posts ---
        register("anna@example.com", true);
        waitFor(() -> onView(withId(R.id.empty_view)));
        shot("chatrooms-empty");

        onView(withId(R.id.fab_create_chatroom)).perform(click());
        waitFor(() -> onView(isAssignableFrom(EditText.class)).inRoot(isDialog()));
        onView(isAssignableFrom(EditText.class)).inRoot(isDialog()).perform(replaceText(ROOM));
        shot("new-chatroom-dialog");
        onView(withText(R.string.create)).inRoot(isDialog()).perform(click());

        waitFor(() -> onView(withId(R.id.input_message)));
        waitFor(() -> onView(withId(R.id.empty_view)));
        shot("chat-empty");

        send(ANNA_MSG_1);
        send(ANNA_MSG_2);
        shot("chat-anna");

        onView(withId(R.id.input_message)).perform(closeSoftKeyboard());
        pressBack();
        waitFor(() -> onView(withText(ROOM)));
        shot("chatrooms-with-preview");

        // --- Profile and avatar ---
        openActionBarOverflowOrOptionsMenu(context);
        onView(withText(R.string.action_profile)).perform(click());
        waitFor(() -> onView(withId(R.id.button_edit_username)));
        shot("profile");

        onView(withId(R.id.text_choose_avatar)).perform(click());
        waitFor(() -> onView(withId(R.id.image_list_recyclerview)));
        shot("avatar-picker");
        onView(withId(R.id.image_list_recyclerview)).perform(clickItem(4));
        waitFor(() -> onView(withId(R.id.button_edit_username)));
        shot("profile-new-avatar");
        pressBack();

        // --- Anna signs out ---
        waitFor(() -> onView(withId(R.id.fab_create_chatroom)));
        openActionBarOverflowOrOptionsMenu(context);
        onView(withText(R.string.action_sign_out)).perform(click());
        waitFor(() -> onView(withText(R.string.sign_out_confirm)).inRoot(isDialog()));
        shot("sign-out-confirm");
        onView(withText(R.string.action_sign_out)).inRoot(isDialog()).perform(click());
        waitFor(() -> onView(withId(R.id.link_register)));

        // --- Ben registers, joins Anna's room and replies ---
        register("ben@example.com", false);
        waitFor(() -> onView(withText(ROOM)));
        onView(withText(ROOM)).perform(click());
        waitFor(() -> onView(withText(ANNA_MSG_2)));
        send(BEN_MSG);
        shot("chat-ben-and-anna");

        onView(withId(R.id.input_message)).perform(closeSoftKeyboard());
        openActionBarOverflowOrOptionsMenu(context);
        onView(withText(R.string.action_chatroom_user_list)).perform(click());
        waitFor(() -> onView(withId(R.id.user_list_recycler_view)));
        shot("members");
    }

    private void register(String email, boolean screenshotForm) {
        onView(withId(R.id.link_register)).perform(click());
        waitFor(() -> onView(withId(R.id.btn_register)));
        onView(withId(R.id.input_email)).perform(replaceText(email));
        onView(withId(R.id.input_password)).perform(replaceText("secret123"));
        onView(withId(R.id.input_confirm_password)).perform(replaceText("secret123"), closeSoftKeyboard());
        if (screenshotForm) shot("register");
        onView(withId(R.id.btn_register)).perform(click());
        waitFor(() -> onView(withId(R.id.fab_create_chatroom)));
    }

    private void send(String text) {
        onView(withId(R.id.input_message)).perform(replaceText(text));
        waitFor(() -> onView(allOf(withId(R.id.checkmark), isEnabled())));
        onView(withId(R.id.checkmark)).perform(click());
        waitFor(() -> onView(withText(text)));
    }

    private interface ViewSource {
        ViewInteraction get();
    }

    /** Firebase calls are asynchronous, so keep checking until the view shows up. */
    private static void waitFor(ViewSource view) {
        long deadline = SystemClock.uptimeMillis() + TIMEOUT_MS;
        while (true) {
            try {
                view.get().check(matches(isDisplayed()));
                return;
            } catch (RuntimeException | Error e) {
                if (SystemClock.uptimeMillis() > deadline) throw e;
                SystemClock.sleep(300);
            }
        }
    }

    private static ViewAction clickItem(int position) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isAssignableFrom(RecyclerView.class);
            }

            @Override
            public String getDescription() {
                return "click item " + position;
            }

            @Override
            public void perform(UiController uiController, View view) {
                RecyclerView recyclerView = (RecyclerView) view;
                RecyclerView.ViewHolder holder = recyclerView.findViewHolderForAdapterPosition(position);
                if (holder == null) throw new IllegalStateException("No item at " + position);
                holder.itemView.performClick();
                uiController.loopMainThreadUntilIdle();
            }
        };
    }

    /** Saves a PNG of the whole screen to Android/data/com.example.chatapp/files/screenshots. */
    private void shot(String name) {
        SystemClock.sleep(1200); // let images load and animations finish
        Bitmap bitmap = InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();
        File dir = new File(context.getExternalFilesDir(null), "screenshots");
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        File file = new File(dir, String.format("%02d-%s.png", ++shotNumber, name));
        try (FileOutputStream out = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out);
        } catch (IOException e) {
            throw new RuntimeException("Could not save " + file, e);
        }
    }
}
