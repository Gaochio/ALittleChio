package service;

import entity.Comment;
import entity.Video;
import entity.User;
import ui.MessagePageUI;

import java.util.Collections;
import java.util.stream.Collectors;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class VideoServices {
    private static VideoServices instance;
    private List<Video> videoList;
    private static final String VIDEO_FILE = "videos.dat";

    private VideoServices() {
        videoList = new ArrayList<>();
        loadVideos();

    }

    public static synchronized VideoServices getInstance() {
        if (instance == null) {
            instance = new VideoServices();
        }
        return instance;
    }

    // 加载视频数据
    @SuppressWarnings("unchecked")
    private void loadVideos() {
        File file = new File(VIDEO_FILE);
        if (!file.exists()) {
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            videoList = (List<Video>) ois.readObject();
        } catch (Exception e) {
            e.printStackTrace();
            videoList = new ArrayList<>();
        }
    }

    // 保存视频数据
    public synchronized void saveVideos() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(VIDEO_FILE))) {
            oos.writeObject(videoList);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    // 获取所有视频
    public List<Video> getAllVideos() {
        return Collections.unmodifiableList(videoList);
    }

    /**
     * 根据关键词和分类搜索视频
     * @param keyword  搜索关键词（用于匹配标题或作者昵称，模糊匹配，忽略大小写）
     * @param category 分类名称（精确匹配，若为 null 或 "全部" 则不限制分类）
     * @return 过滤后的视频列表
     */
    public List<Video> searchVideos(String keyword, String category) {
        List<Video> result = new ArrayList<>();
        boolean keywordEmpty = (keyword == null || keyword.trim().isEmpty());
        boolean categoryEmpty = (category == null || category.trim().isEmpty() || "全部".equals(category));

        for (Video v : videoList) {
            boolean match = true;
            // 关键词匹配（标题或作者昵称）
            if (!keywordEmpty) {
                String lowerKeyword = keyword.trim().toLowerCase();
                boolean titleMatch = v.getTitle() != null && v.getTitle().toLowerCase().contains(lowerKeyword);
                boolean authorMatch = v.getAuthor() != null && v.getAuthor().toLowerCase().contains(lowerKeyword);
                if (!titleMatch && !authorMatch) {
                    match = false;
                }
            }
            // 分类匹配
            if (match && !categoryEmpty) {
                if (v.getCategory() == null || !v.getCategory().equals(category.trim())) {
                    match = false;
                }
            }
            if (match) {
                result.add(v);
            }
        }
        return result;
    }

    // 根据ID获取视频
    public Video getVideoById(int id) {
        for (Video v : videoList) {
            if (v.getId() == id) {
                return v;
            }
        }
        return null;
    }

    // 点赞
    public synchronized boolean likeVideo(int videoId, String username) {
        Video video = getVideoById(videoId);
        if (video == null) return false;
        User user = UserService.getInstance().getUser(username);
        if (user == null) return false;
        // 检查是否已经点赞
        if (user.getLikedVideoIds().contains(videoId)) {
            return false; // 已经点赞
        }
        // 更新视频点赞数
        video.setLikeCount(video.getLikeCount() + 1);
        // 更新用户的点赞列表
        user.getLikedVideoIds().add(videoId);
        // 更新视频作者的获赞数
        User author = UserService.getInstance().getUser(video.getUploaderUsername());
        if (author != null) {
            author.setLikeCount(author.getLikeCount() + 1);
            // 新增：发送点赞消息给视频作者
            System.out.println("视频作者用户名: " + video.getUploaderUsername());
            System.out.println("找到的作者对象: " + author);
            MessagePageUI.sendMessage(author.getUsername(), "like", username + " 点赞了你的视频《" + video.getTitle() + "》");
        }
        // 保存数据
        saveVideos();
        UserService.getInstance().saveUsers();
        return true;
    }

    // 取消点赞
    public synchronized boolean unlikeVideo(int videoId, String username) {
        Video video = getVideoById(videoId);
        if (video == null) return false;
        User user = UserService.getInstance().getUser(username);
        if (user == null) return false;
        if (!user.getLikedVideoIds().contains(videoId)) {
            return false; // 未点赞
        }
        // 更新视频点赞数
        video.setLikeCount(video.getLikeCount() - 1);
        // 更新用户的点赞列表
        user.getLikedVideoIds().remove((Integer) videoId);
        // 更新视频作者的获赞数
        User author = UserService.getInstance().getUser(video.getUploaderUsername());
        if (author != null) {
            author.setLikeCount(author.getLikeCount() - 1);
        }
        saveVideos();
        UserService.getInstance().saveUsers();
        return true;
    }

    // 收藏
    public synchronized boolean collectVideo(int videoId, String username) {
        Video video = getVideoById(videoId);
        if (video == null) return false;
        User user = UserService.getInstance().getUser(username);
        if (user == null) return false;

        if (user.getCollectedVideoIds().contains(videoId)) {
            return false; // 已收藏
        }

        video.setCollectCount(video.getCollectCount() + 1);
        user.getCollectedVideoIds().add(videoId);

        saveVideos();
        UserService.getInstance().saveUsers();
        return true;
    }

    // 取消收藏
    public synchronized boolean uncollectVideo(int videoId, String username) {
        Video video = getVideoById(videoId);
        if (video == null) return false;
        User user = UserService.getInstance().getUser(username);
        if (user == null) return false;

        if (!user.getCollectedVideoIds().contains(videoId)) {
            return false; // 已收藏
        }

        video.setCollectCount(video.getCollectCount() - 1);
        user.getCollectedVideoIds().remove((Integer) videoId);

        saveVideos();
        UserService.getInstance().saveUsers();
        return true;
    }

    public synchronized void addVideo(Video video) {
        videoList.add(video);
        saveVideos();
    }


    // 递归删除子评论的辅助方法
    private void deleteCommentAndChildren(Video video, int parentId) {
        List<Comment> children = video.getComments().stream()
                .filter(c -> c.getParentId() == parentId)
                .collect(Collectors.toList());
        for (Comment child : children) {
            deleteCommentAndChildren(video, child.getId()); // 递归删除孙评论
            video.getComments().removeIf(c -> c.getId() == child.getId());
        }
    }

    public synchronized boolean deleteVideo(int videoId, String requesterUsername) {
        Video video = getVideoById(videoId);
        if (video == null) return false;

        User requester = UserService.getInstance().getUser(requesterUsername);
        if (requester == null) return false;

        // 允许删除的条件：自己是上传者 或 自己是管理员
        boolean canDelete = video.getUploaderUsername().equals(requesterUsername)
                || "admin".equals(requester.getRole());
        if (!canDelete) return false;

        boolean removed = videoList.removeIf(v -> v.getId() == videoId);
        if (!removed) return false;

        // 从所有用户的点赞/收藏列表中移除
        UserService.getInstance().removeVideoFromAllUsers(videoId,
                video.getUploaderUsername(), video.getLikeCount());

        saveVideos();
        return true;
    }

    public synchronized boolean deleteComment(int videoId, int commentId, String requesterUsername) {
        Video video = getVideoById(videoId);
        if (video == null) return false;

        User requester = UserService.getInstance().getUser(requesterUsername);
        if (requester == null) return false;

        // 查找要删除的评论
        Comment targetComment = video.getComments().stream()
                .filter(c -> c.getId() == commentId)
                .findFirst().orElse(null);
        if (targetComment == null) return false;

        // 权限判断：评论作者、视频作者、管理员
        boolean canDelete = targetComment.getAuthor().equals(requester.getNickname())  // 评论作者
                || video.getUploaderUsername().equals(requesterUsername)               // 视频作者
                || "admin".equals(requester.getRole());                                // 管理员
        if (!canDelete) return false;

        // 递归删除所有子评论（在 CommentFrame 中有类似逻辑，这里复用）
        deleteCommentAndChildren(video, commentId);

        // 从视频评论列表中移除该评论
        video.getComments().removeIf(c -> c.getId() == commentId);

        saveVideos();
        return true;
    }
}