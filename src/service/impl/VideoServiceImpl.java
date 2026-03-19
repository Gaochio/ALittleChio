package service.impl;

import entity.Video;
import entity.User;
import service.UserService;
import service.VideoService;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class VideoServiceImpl implements VideoService {
    private  static VideoServiceImpl instance ;
    private List<Video> videoList  ;
    private static final String VIDEO_FILE = "video.txt";

    private VideoServiceImpl() {
        videoList = new ArrayList<>();
        loadVideos();
        if(videoList.isEmpty()) {
            initSampleVideos();
        }
    }

    public static synchronized VideoServiceImpl getInstance() {
        if(instance == null) {
            instance = new VideoServiceImpl();
        }
        return instance;
    }
    @SuppressWarnings("unchecked")
    private void loadVideos() {
        File file = new File(VIDEO_FILE);
        if(!file.exists()) return;
        try(ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))){
            videoList = (List<Video>) ois.readObject();
        }catch(Exception e) {
            e.printStackTrace();
        }
    }
    private synchronized void saveVideos() {
        try(ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(VIDEO_FILE))){
            oos.writeObject(videoList);
        }catch (IOException e){
            e.printStackTrace();
        }
    }
    private void initSampleVideos() {
        videoList.add(new Video(1,"搞笑视频","张三","url1",
                1200,45,"zhangsan",0));
        videoList.add(new Video(1,"美食制作","李四","url2",
                18480,456,"lisi",0));
        videoList.add(new Video(1,"游戏视频","王五","url3",
                1955,15,"wangwu",0));
        saveVideos();
    }
    @Override
    public Video getVideoById(int id) {
        return videoList.stream().filter(video -> video.getId() == id).findFirst().orElse(null);
    }

    @Override
    public List<Video> getAllVideos() {
        return videoList;
    }

    @Override
    public synchronized boolean likeVideo(int videoId,String username){
        Video video = getVideoById(videoId);
        if(video == null) return false;
        UserService userService = UserService.getInstance();
        User user = userService.getUser(username);
        if(user == null) return false;

        if(!user.getLikedVideoIds().contains(videoId)){
            return false;
        }
        video.setLikeCount(video.getLikeCount()+1);
        user.getLikedVideoIds().add(videoId);

        User author = userService.getUser(video.getUploaderUsername());
        if(author != null && !author.getUsername().equals(username)) {
            author.setLikeCount(author.getLikeCount()+1);
        }
        saveVideos();
        userService.saveUsers();
        return true;
    }

    @Override
    public synchronized boolean unlikeVideo(int videoId,String username){
        Video video = getVideoById(videoId);
        if(video == null) return false;
        UserService userService = UserService.getInstance();
        User user = userService.getUser(username);
        if(user == null) return false;

        if(user.getLikedVideoIds().contains(videoId)){
            return false;
        }
        video.setLikeCount(video.getLikeCount()-1);
        user.getLikedVideoIds().remove((Integer) videoId);

        User author = userService.getUser(video.getUploaderUsername());
        if(author != null && !author.getUsername().equals(username)) {
            author.setLikeCount(author.getLikeCount()-1);
        }
        saveVideos();
        userService.saveUsers();
        return true;
    }


    @Override
    public synchronized boolean collectVideo(int videoId, String username) {
        Video video = getVideoById(videoId);
        if(video == null) return false;
        UserService userService = UserService.getInstance();
        User user = UserService.getUser(username);
        if(user == null) return false;
        if(user.getCollectedVideoIds().contains(videoId)){
            return false;
        }
        video.setCollectCount(video.getCollectCount()+1);
        user.getCollectedVideoIds().add(videoId);
        saveVideos();
        userService.saveUsers();
        return true;
    }

    @Override
    public boolean uncollectVideo(int videoId, String uesrname) {Video video = getVideoById(videoId);
        if(video == null) return false;
        UserService userService = UserService.getInstance();
        User user = UserService.getUser(uesrname);
        if(user == null) return false;
        if(!user.getCollectedVideoIds().contains(videoId)){
            return false;
        }
        video.setCollectCount(video.getCollectCount()-1);
        user.getCollectedVideoIds().remove((Integer) videoId);
        saveVideos();
        userService.saveUsers();
        return true;
    }
}
