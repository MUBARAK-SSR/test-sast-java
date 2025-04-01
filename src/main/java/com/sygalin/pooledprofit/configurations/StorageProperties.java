package com.sygalin.pooledprofit.configurations;

import lombok.Data;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
@Configuration
public class StorageProperties {
    private String location = "upload-files";
    private List<String> listOfAllowedExtentions = new ArrayList<>();
    private Map<String,String> extensions=new HashMap<>();
    public StorageProperties(){
        listOfAllowedExtentions.add("image/png");
        listOfAllowedExtentions.add("image/jpg");
        listOfAllowedExtentions.add("image/jpeg");
        listOfAllowedExtentions.add("application/pdf");
        extensions.put("image/png",".png");
        extensions.put("image/jpg",".jpg");
        extensions.put("image/jpeg",".jpeg");
        extensions.put("application/pdf",".pdf");
    }
}
