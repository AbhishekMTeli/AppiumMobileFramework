package com.mobile.constants;

import java.io.File;

public final class FrameworkConstants {

    private FrameworkConstants() {}

    // Paths
    public static final String PROJECT_ROOT = System.getProperty("user.dir");
    public static final String RESOURCES_PATH = PROJECT_ROOT + File.separator + "src" + File.separator + "test" + File.separator + "resources";
    public static final String CONFIG_PATH = RESOURCES_PATH + File.separator + "config";
    public static final String TESTDATA_PATH = RESOURCES_PATH + File.separator + "testdata";
    public static final String APPS_PATH = PROJECT_ROOT + File.separator + "apps";
    public static final String REPORTS_PATH = PROJECT_ROOT + File.separator + "reports";
    public static final String SCREENSHOTS_PATH = PROJECT_ROOT + File.separator + "screenshots";
    public static final String VIDEOS_PATH = PROJECT_ROOT + File.separator + "videos";
    public static final String LOGS_PATH = PROJECT_ROOT + File.separator + "logs";
    public static final String EXTENT_REPORT_PATH = REPORTS_PATH + File.separator + "ExtentReport.html";

    // Config files
    public static final String GLOBAL_CONFIG = CONFIG_PATH + File.separator + "config.properties";
    public static final String ANDROID_CONFIG = CONFIG_PATH + File.separator + "android.properties";
    public static final String IOS_CONFIG = CONFIG_PATH + File.separator + "ios.properties";

    // Test data
    public static final String TESTDATA_FILE = TESTDATA_PATH + File.separator + "testdata.json";

    // Timeouts (seconds)
    public static final int EXPLICIT_WAIT = 30;
    public static final int IMPLICIT_WAIT = 10;
    public static final int PAGE_LOAD_TIMEOUT = 60;
    public static final int APPIUM_NEW_COMMAND_TIMEOUT = 120;
    public static final int SCRIPT_TIMEOUT = 30;

    // Retry
    public static final int MAX_RETRY_COUNT = 2;

    // Appium Server
    public static final String APPIUM_SERVER_URL = "http://127.0.0.1:4723";
}
