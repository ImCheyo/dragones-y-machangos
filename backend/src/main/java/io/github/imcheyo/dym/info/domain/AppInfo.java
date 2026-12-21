package io.github.imcheyo.dym.info.domain;

import java.util.Objects;

public record AppInfo(String message) {

    public AppInfo {
        Objects.requireNonNull(message, "message must not be null");
    }
}
