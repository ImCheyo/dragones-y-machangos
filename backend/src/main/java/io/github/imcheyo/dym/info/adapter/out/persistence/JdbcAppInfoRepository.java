package io.github.imcheyo.dym.info.adapter.out.persistence;

import io.github.imcheyo.dym.info.application.port.out.AppInfoRepository;
import io.github.imcheyo.dym.info.domain.AppInfo;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
class JdbcAppInfoRepository implements AppInfoRepository {

    private static final int APP_INFO_ID = 1;

    private final JdbcClient jdbcClient;

    JdbcAppInfoRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    @Override
    public Optional<AppInfo> find() {
        return jdbcClient.sql("SELECT message FROM app_info WHERE id = :id")
            .param("id", APP_INFO_ID)
            .query(String.class)
            .optional()
            .map(AppInfo::new);
    }
}
