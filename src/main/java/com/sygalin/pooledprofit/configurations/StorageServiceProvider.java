package com.sygalin.pooledprofit.configurations;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.stream.Stream;


public class StorageServiceProvider implements StorageService{
    private  final  Path rootLocation;
    private StorageProperties properties;
    public StorageServiceProvider(StorageProperties properties) throws AppException {
        if (properties.getLocation().trim().isEmpty()){
            throw new AppException("File upload location can not be Empty.", HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
        this.rootLocation = Paths.get(properties.getLocation());
        this.properties = properties;
    }
    @Override
    public void init() throws AppException {
        try {
            Files.createDirectories(rootLocation);
        }
        catch (IOException e) {
            throw new AppException("Could not initialize storage", HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    public String store(MultipartFile file, String newFileName) throws AppException {
        try {
            if (file.isEmpty()){
                throw new AppException("Failed to store empty file.",HttpStatus.BAD_REQUEST.value());
            }
            String fileType = file.getContentType();
            System.out.println("format >>>>>>>>>>>>>>>"+file.getContentType()+" content "+properties.getListOfAllowedExtentions().contains(fileType));

            if (!properties.getListOfAllowedExtentions().contains(fileType)){
                throw new AppException("Invalid file format. Only these files are allowed: png,jpg,jpeg,pdf",HttpStatus.BAD_REQUEST.value());
            }
            int extensionIndex = Objects.requireNonNull(file.getOriginalFilename()).lastIndexOf(".");
            if (extensionIndex <= 0){
                throw new AppException("Invalid file format. Only these files are allowed: png,jpg,jpeg,pdf",HttpStatus.BAD_REQUEST.value());
            }
            String extension = file.getOriginalFilename().substring(extensionIndex+1);
            Path destinationFile = this.rootLocation.resolve(Paths.get(newFileName+"."+extension))
                    .normalize().toAbsolutePath();
            if (!destinationFile.getParent().equals(this.rootLocation.toAbsolutePath())){
                throw new AppException("Cannot store file outside current directory.",HttpStatus.INTERNAL_SERVER_ERROR.value());
            }
            try(InputStream inputStream = file.getInputStream()){
                Files.copy(inputStream,destinationFile, StandardCopyOption.REPLACE_EXISTING);
                return newFileName+"."+extension;
            }
        } catch (AppException e) {
            throw new AppException(e.getMessage(),e.getStatus());
        }
        catch (IOException e){
            throw new AppException("Failed to store file.",HttpStatus.INTERNAL_SERVER_ERROR.value());
        }
    }

    @Override
    public Stream<Path> loadAll() {
        return null;
    }

    @Override
    public Path load(String filename) {
        return rootLocation.resolve(filename);
    }

    @Override
    public Resource loadAsResource(String filename) throws AppException {
        try {
            Path file = load(filename);
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()){
                return  resource;
            }else{
                throw new AppException("Could not read file: "+filename,HttpStatus.INTERNAL_SERVER_ERROR.value());
            }
        } catch (MalformedURLException e) {
            throw new AppException("Could not read file: "+filename,HttpStatus.INTERNAL_SERVER_ERROR.value());
        } catch (AppException e) {
            throw new AppException(e.getMessage(),e.getStatus());
        }
    }
}
