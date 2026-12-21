package io.github.imcheyo.dym.info.application.port.out;

import io.github.imcheyo.dym.info.domain.AppInfo;

import java.util.Optional;

public interface AppInfoRepository {

    Optional<AppInfo> find();

}
