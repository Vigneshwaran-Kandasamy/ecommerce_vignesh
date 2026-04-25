package com.vignesh.ecommerce.upload;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.uploads")
public class UploadProperties {

    /** Filesystem directory where uploaded files are written. */
    private String dir = "./var/uploads";

    /** Public URL prefix the files are served under. */
    private String urlPrefix = "/uploads";

    public String getDir() { return dir; }
    public void setDir(String dir) { this.dir = dir; }

    public String getUrlPrefix() { return urlPrefix; }
    public void setUrlPrefix(String urlPrefix) { this.urlPrefix = urlPrefix; }
}
