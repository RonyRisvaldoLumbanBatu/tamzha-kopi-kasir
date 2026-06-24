package com.tamzhakopi.kasir.ui.onboarding;

/**
 * Model class representing a single onboarding slide.
 */
public class OnboardingSlide {
    private final int iconResId;
    private final String title;
    private final String description;

    public OnboardingSlide(int iconResId, String title, String description) {
        this.iconResId = iconResId;
        this.title = title;
        this.description = description;
    }

    public int getIconResId() {
        return iconResId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }
}
