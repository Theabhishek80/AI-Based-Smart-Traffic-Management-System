package com.traffic.controller;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.util.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;
import java.util.Map;
@RestController @RequestMapping("/api/vision")
public class VisionProxyController {
    @Value("${app.vision-service-url}") private String visionUrl;
    @PostMapping(value="/detect", consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<?,?> detect(@RequestPart("file") MultipartFile file) throws Exception {
        ByteArrayResource resource=new ByteArrayResource(file.getBytes()) {
            @Override public String getFilename(){return file.getOriginalFilename()==null?"traffic.mp4":file.getOriginalFilename();}
        };
        MultiValueMap<String,Object> body=new LinkedMultiValueMap<>();
        body.add("file",resource);
        return RestClient.create().post().uri(visionUrl+"/detect")
            .contentType(MediaType.MULTIPART_FORM_DATA).body(body).retrieve().body(Map.class);
    }
}
