package com.ghostlabs.exam_ocr.util;

import java.util.concurrent.atomic.AtomicBoolean;

public final class FeatureFlags {
    private FeatureFlags() {}

    /**
     * Feature flag gating the Jetpack Compose implementation of MainActivity.
     * Set to false to use production Java + XML layouts.
     */
    public static final AtomicBoolean ENABLE_COMPOSE_UI = new AtomicBoolean(false);
}
