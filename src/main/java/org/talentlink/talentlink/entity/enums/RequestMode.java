package org.talentlink.talentlink.entity.enums;

public enum RequestMode {
    ONLINE("Online"),
    OFFLINE("Offline");

    private final String displayName;

    RequestMode(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
