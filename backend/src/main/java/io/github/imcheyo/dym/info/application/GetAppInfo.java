package io.github.imcheyo.dym.info.application;

import io.github.imcheyo.dym.info.application.port.out.AppInfoRepository;
import io.github.imcheyo.dym.info.domain.AppInfo;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class GetAppInfo {

    private final AppInfoRepository repository;

    public GetAppInfo(AppInfoRepository repository) {
        this.repository = repository;
    }

    public Optional<AppInfo> execute() {
        return repository.find();
    }
}
