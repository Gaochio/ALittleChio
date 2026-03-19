package service;

import entity.Video;

import java.util.List;

public interface VideoService {
    Video getVideoById(int id);
    List<Video> getAllVideos();
    boolean likeVideo(int videoId,String username);
    boolean unlikeVideo(int videoId,String username);
    boolean collectVideo(int videoId,String username);
    boolean uncollectVideo(int videoId,String username);
}

