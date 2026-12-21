package io.github.imcheyo.dym.info.adapter.in.web;

import io.github.imcheyo.dym.info.domain.AppInfo;

record AppInfoResponse(String message) {

    static AppInfoResponse from(AppInfo appInfo) {
        return new AppInfoResponse(appInfo.message());
    }
}
