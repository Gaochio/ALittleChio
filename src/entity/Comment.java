package entity;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Comment implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int videoId;
    private String author;          // 评论作者（用户名）
    private String content;
    private String time;
    private int parentId;            // 0 表示顶级评论，否则为被回复评论的ID
    private int likeCount;
    private List<String> likedByUsernames; // 点赞的用户名列表

    public Comment(int id, int videoId, String author, String content) {
        this(id, videoId, author, content, 0);
    }

    public Comment(int id, int videoId, String author, String content, int parentId) {
        this.id = id;
        this.videoId = videoId;
        this.author = author;
        this.content = content;
        this.parentId = parentId;
        this.likeCount = 0;
        this.likedByUsernames = new ArrayList<>();
        this.time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getVideoId() { return videoId; }
    public void setVideoId(int videoId) { this.videoId = videoId; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public int getParentId() { return parentId; }
    public void setParentId(int parentId) { this.parentId = parentId; }

    public int getLikeCount() { return likeCount; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }

    public List<String> getLikedByUsernames() { return likedByUsernames; }
    public void setLikedByUsernames(List<String> likedByUsernames) { this.likedByUsernames = likedByUsernames; }
}