package com.core2web.controller;

import java.io.File;
import java.util.Map;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.core2web.config.CloudinaryConfig;
import com.core2web.config.AppConfig;

public class ImageUploadController {

    private static final String CLOUD_NAME = AppConfig.get("CLOUDINARY_CLOUD_NAME");

    public String imageUpload(File file) {

        if (file == null) {
            System.out.println("❌ Image upload failed: File is null.");
            return null;
        }

        if (!file.exists()) {
            System.out.println(
                    "❌ Image upload failed: File does not exist: "
                            + file.getAbsolutePath()
            );
            return null;
        }

        Cloudinary cloudinary = CloudinaryConfig.getCloudinary();

        try {

            Map<String, Object> result =
                    cloudinary.uploader().upload(
                            file,
                            ObjectUtils.asMap(
                                    "resource_type", "image"
                            )
                    );

            Object u = result.get("secure_url");

            if (u == null) {
                System.out.println(
                        "⚠️ Image upload failed: " + result
                );
                return null;
            }

            String url = u.toString();

            System.out.println(
                    "📤 Image uploaded successfully: " + url
            );

            return url;

        } catch (Exception e) {

            System.err.println(
                    "❌ Cloudinary image upload error:"
            );

            e.printStackTrace();

            return null;
        }
    }

    public String documentUpload(File file) {

        return documentUpload(file, "general");
    }

    public String documentUpload(File file, String userEmail) {

        if (file == null) {

            System.out.println(
                    "❌ Document upload failed: File is null."
            );

            return null;
        }

        if (!file.exists()) {

            System.out.println(
                    "❌ Document upload failed: File does not exist."
            );

            System.out.println(
                    "File: " + file.getAbsolutePath()
            );

            return null;
        }

        Cloudinary cloudinary =
                CloudinaryConfig.getCloudinary();

        try {

            // ----------------------------------------------------
            // Clean email for Cloudinary folder
            // ----------------------------------------------------
            String safeEmail = userEmail;

            if (safeEmail == null ||
                    safeEmail.trim().isEmpty()) {

                safeEmail = "general";
            }

            safeEmail = safeEmail.trim()
                    .replace("@", "_at_")
                    .replace(".", "_")
                    .replaceAll("[^a-zA-Z0-9_-]", "_");

            // ----------------------------------------------------
            // Cloudinary folder
            // ----------------------------------------------------
            String folderName =
                    "her-health/documents/" + safeEmail;

            System.out.println(
                    "=========================================="
            );

            System.out.println(
                    "📤 CLOUDINARY DOCUMENT UPLOAD"
            );

            System.out.println(
                    "📄 File: " + file.getName()
            );

            System.out.println(
                    "📁 Folder: " + folderName
            );

            System.out.println(
                    "=========================================="
            );

            // ----------------------------------------------------
            // Upload
            //
            // This allows PDF + images
            // ----------------------------------------------------
            Map<String, Object> result =
                    cloudinary.uploader().upload(
                            file,
                            ObjectUtils.asMap(
                                    "resource_type", "auto",
                                    "folder", folderName
                            )
                    );

            // ----------------------------------------------------
            // Get secure URL
            // ----------------------------------------------------
            Object u = result.get("secure_url");

            if (u == null) {

                System.out.println(
                        "⚠️ Document upload failed."
                );

                System.out.println(
                        "Cloudinary Response: " + result
                );

                return null;
            }

            String url = u.toString();

            System.out.println(
                    "=========================================="
            );

            System.out.println(
                    "✅ DOCUMENT UPLOAD SUCCESSFUL"
            );

            System.out.println(
                    "📄 File: " + file.getName()
            );

            System.out.println(
                    "🔗 URL: " + url
            );

            System.out.println(
                    "=========================================="
            );

            return url;

        } catch (Exception e) {

            System.err.println(
                    "❌ Cloudinary document upload error:"
            );

            System.err.println(
                    "File: " + file.getName()
            );

            e.printStackTrace();

            return null;
        }
    }

    public static String documentViewUrl(String stored) {

        if (stored == null ||
                stored.trim().isEmpty()) {

            return null;
        }

        String s = stored.trim();

        // --------------------------------------------------------
        // If full URL is already stored
        // --------------------------------------------------------
        if (s.startsWith("http://") ||
                s.startsWith("https://")) {

            return buildViewUrlFromCloudinaryUrl(s);
        }

        // --------------------------------------------------------
        // --------------------------------------------------------
        String publicId = s;

        // Remove accidental leading/trailing spaces
        publicId = publicId.trim();

        if (publicId.isEmpty()) {
            return null;
        }

        // If no extension exists, assume PDF
        String lower = publicId.toLowerCase();

        if (!lower.endsWith(".pdf") &&
                !lower.endsWith(".jpg") &&
                !lower.endsWith(".jpeg") &&
                !lower.endsWith(".png")) {

            publicId = publicId + ".pdf";
        }

        return "https://res.cloudinary.com/"
                + CLOUD_NAME
                + "/image/upload/f_jpg,w_1400,q_85/"
                + publicId;
    }

    private static String buildViewUrlFromCloudinaryUrl(
            String url) {

        int uploadIndex =
                url.indexOf("/upload/");

        // If this is not a normal Cloudinary URL,
        if (uploadIndex < 0) {
            return url;
        }

        String head =
                url.substring(
                        0,
                        uploadIndex + "/upload/".length()
                );

        String rest =
                url.substring(
                        uploadIndex + "/upload/".length()
                );

        // --------------------------------------------------------
        // Remove existing transformations
        // --------------------------------------------------------
        String[] parts = rest.split("/");

        int startIndex = 0;

        while (startIndex < parts.length - 1) {

            String part = parts[startIndex];

            // Examples:
            // f_jpg
            // w_1400
            // q_85
            // c_fill
            // pg_2
            //
            // Transformation format
            if (part.matches(
                    "^[a-zA-Z]+_[a-zA-Z0-9,.-]+$")) {

                startIndex++;

            } else {

                break;
            }
        }

        // --------------------------------------------------------
        // --------------------------------------------------------
        StringBuilder publicPath =
                new StringBuilder();

        for (int i = startIndex;
                i < parts.length;
                i++) {

            if (i > startIndex) {
                publicPath.append("/");
            }

            publicPath.append(parts[i]);
        }

        // --------------------------------------------------------
        // Add our view transformation
        // --------------------------------------------------------
        return head
                + "f_jpg,w_1400,q_85/"
                + publicPath;
    }
}
