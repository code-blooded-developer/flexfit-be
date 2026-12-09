package com.harish.flexfit.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.harish.flexfit.entity.Exercise;

/**
 * Builds public Supabase Storage URLs for exercise media from config, slug, and object key.
 */
@Component
public class ExerciseMediaUrlBuilder {

    private final String publicBaseUrl;

    public ExerciseMediaUrlBuilder(
            @Value("${supabase.url:}") String supabaseUrl,
            @Value("${supabase.storage-bucket:exercise-media}") String bucket) {
        String trimmedUrl = supabaseUrl == null ? "" : supabaseUrl.strip().replaceAll("/+$", "");
        String trimmedBucket = bucket == null ? "" : bucket.strip().replaceAll("^/+|/+$", "");
        if (trimmedUrl.isEmpty() || trimmedBucket.isEmpty()) {
            this.publicBaseUrl = null;
        } else {
            this.publicBaseUrl = trimmedUrl + "/storage/v1/object/public/" + trimmedBucket;
        }
    }

    public String buildVideoUrl(Exercise exercise) {
        return exercise == null ? null : buildMediaUrl(exercise.getSlug(), exercise.getVideoKey());
    }

    public String buildThumbnailUrl(Exercise exercise) {
        return exercise == null ? null : buildMediaUrl(exercise.getSlug(), exercise.getThumbnailKey());
    }

    public String buildMediaUrl(String slug, String key) {
        if (publicBaseUrl == null || key == null || key.isBlank()) {
            return null;
        }
        String trimmedKey = key.strip().replaceFirst("^/+", "");
        // Allow full bucket-relative keys (e.g. exercises/<slug>/video-v2.mp4) without double-prefixing.
        if (trimmedKey.contains("/")) {
            return publicBaseUrl + "/" + trimmedKey;
        }
        if (slug == null || slug.isBlank()) {
            return null;
        }
        return publicBaseUrl + "/exercises/" + slug.strip() + "/" + trimmedKey;
    }
}
