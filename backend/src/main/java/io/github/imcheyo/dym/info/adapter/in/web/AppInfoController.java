package io.github.imcheyo.dym.info.adapter.in.web;

import io.github.imcheyo.dym.info.application.GetAppInfo;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/info")
class AppInfoController {

    private final GetAppInfo getAppInfo;

    AppInfoController(GetAppInfo getAppInfo) {
        this.getAppInfo = getAppInfo;
    }

    @GetMapping
    ResponseEntity<AppInfoResponse> getInfo() {
        return ResponseEntity.of(getAppInfo.execute().map(AppInfoResponse::from));
    }
}
