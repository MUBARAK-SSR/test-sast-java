package com.sygalin.pooledprofit.configurations;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.stream.Stream;

public interface StorageService {
    void init() throws AppException;
    String store(MultipartFile file, String newFileName) throws AppException;
    Stream<Path> loadAll();
    Path load(String filename);
    Resource loadAsResource(String filename) throws AppException;
}
