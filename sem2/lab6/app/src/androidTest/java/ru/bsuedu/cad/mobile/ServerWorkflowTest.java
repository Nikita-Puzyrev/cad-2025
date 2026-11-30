package ru.bsuedu.cad.mobile;

import android.graphics.Bitmap;
import android.os.SystemClock;
import androidx.test.core.app.ActivityScenario;
import androidx.test.espresso.NoMatchingViewException;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import java.io.File;
import java.io.FileOutputStream;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class ServerWorkflowTest {
    @Test public void entersWithRealCredentialsRefreshesAndSignsOut() throws Exception {
        try (var scenario = ActivityScenario.launch(LoginActivity.class)) {
            capture("login.png");
            onView(withId(R.id.username)).perform(replaceText("user"));
            onView(withId(R.id.password)).perform(replaceText("invalid"), closeSoftKeyboard());
            onView(withId(R.id.sign_in)).perform(click());
            awaitText(R.id.login_message, "Неверный логин или пароль.");

            onView(withId(R.id.password)).perform(replaceText("UserLab3!"), closeSoftKeyboard());
            onView(withId(R.id.sign_in)).perform(click());
            awaitText(R.id.account, "Вход выполнен как user");
            onView(withText("Проверить запасы корма")).check(matches(withId(R.id.task_title)));
            onView(withText("Подзадачи\nОткрыта — Сверить номер накладной")).check(matches(withId(R.id.task_subtasks)));
            onView(withId(R.id.refresh)).perform(click());
            awaitText(R.id.tasks_message, "Задач: 2 · открыто: 2");
            capture("tasks.png");

            onView(withId(R.id.sign_out)).perform(click());
            awaitText(R.id.sign_in, "Войти");
        }
    }

    private static void awaitText(int id, String text) {
        long end = SystemClock.uptimeMillis() + 16_000;
        do {
            try {
                onView(withId(id)).check(matches(withText(text)));
                return;
            } catch (NoMatchingViewException | AssertionError failure) {
                if (SystemClock.uptimeMillis() >= end) throw failure;
                SystemClock.sleep(180);
            }
        } while (true);
    }

    private static void capture(String filename) throws Exception {
        var instrumentation = InstrumentationRegistry.getInstrumentation();
        instrumentation.waitForIdleSync();
        Bitmap image = instrumentation.getUiAutomation().takeScreenshot();
        assertNotNull(image);
        try (var output = new FileOutputStream(new File(instrumentation.getTargetContext().getFilesDir(), filename))) {
            assertTrue(image.compress(Bitmap.CompressFormat.PNG, 100, output));
        } finally {
            image.recycle();
        }
    }
}
