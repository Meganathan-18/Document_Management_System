package com.dms.Management.System.config;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.io.File;

@Configuration
@Getter
public class FileStorageConfig {

    @Value("${file.storage.path}")
    private String storagePath;

    @PostConstruct
    public void init() {
        File baseDir = new File(storagePath);
        if (!baseDir.exists()) {
            baseDir.mkdirs();
        }
    }
}
