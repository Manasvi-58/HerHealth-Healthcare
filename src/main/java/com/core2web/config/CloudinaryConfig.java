package com.core2web.config;

import java.util.HashMap;
import java.util.Map;

import com.cloudinary.Cloudinary;

public class CloudinaryConfig {

    public static Cloudinary cloudinary;  
    public static Cloudinary getCloudinary(){
        if(cloudinary == null){
            Map<String, Object> config = new HashMap<>();
            config.put("cloud_name", AppConfig.get("CLOUDINARY_CLOUD_NAME"));
            config.put("api_key", AppConfig.get("CLOUDINARY_API_KEY"));
            config.put("api_secret", AppConfig.get("CLOUDINARY_API_SECRET"));
            config.put("secure", true);

            cloudinary = new Cloudinary(config);
        }
        return cloudinary;
    }
}
