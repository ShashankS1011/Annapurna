package com.example.annapurna;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import org.junit.ClassRule;
import org.junit.Test;
import org.junit.runner.RunWith;
import tools.fastlane.screengrab.Screengrab;
import tools.fastlane.screengrab.locale.LocaleTestRule;

@RunWith(AndroidJUnit4.class)
public class ScreenshotTest {

  @ClassRule public static final LocaleTestRule localeTestRule = new LocaleTestRule();

  @Test
  public void captureHomeScreen() throws Exception {
    try (ActivityScenario<MainActivity> scenario = ActivityScenario.launch(MainActivity.class)) {
      Thread.sleep(2000);
      Screengrab.screenshot("01_home");
    }
  }
}















