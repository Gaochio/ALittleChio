package entity;

import java.util.ArrayList;
import java.io.Serializable;
import java.util.List;



public class Video implements Serializable {
    private static final long serialVersionUID = 1L;

    private int duration;
    private int id;
    private String title;
    private String author;      // 作者用户名
    private String videoUrl;    // 视频路径（模拟）
    private int likeCount;
    private List<Comment> comments;   // 新增：评论列表
    // 原有字段...
    private int collectCount;           // 收藏数
    private String uploaderUsername;    // 上传者用户名（与 author 可能相同，但明确关联用户）
    private String description;
    private String category;
    private String privacy;


    public Video() {
        this.comments = new ArrayList<>();
        this.description = "";
        this.category = "";
        this.privacy = "public";
    }

    public Video(int id, String title, String author, String videoUrl, int likeCount) {
        this(id, title, author, videoUrl, likeCount, 0, author,0);
    }

    public Video(int id, String title, String author, String videoUrl, int likeCount, int collectCount, String uploaderUsername,int duration) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.videoUrl = videoUrl;
        this.likeCount = likeCount;
        this.collectCount = collectCount;
        this.uploaderUsername = uploaderUsername;
        this.duration = duration;
        this.comments = new ArrayList<>();
        this.description = "";
        this.category = "";
        this.privacy = "public";

    }

    // Getter & Setter
    public int getDuration() { return duration; }
    public void setDuration(int duration) { this.duration = duration; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }

    public int getLikeCount() { return likeCount; }
    public void setLikeCount(int likeCount) { this.likeCount = likeCount; }

    public int getCollectCount() { return collectCount; }
    public void setCollectCount(int collectCount) { this.collectCount = collectCount; }

    public String getUploaderUsername() { return uploaderUsername; }
    public void setUploaderUsername(String uploaderUsername) { this.uploaderUsername = uploaderUsername; }

    public List<Comment> getComments() { return comments; }
    public void setComments(List<Comment> comments) { this.comments = comments; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getPrivacy() { return privacy; }
    public void setPrivacy(String privacy) { this.privacy = privacy; }


    // 辅助方法：添加评论
    public void addComment(Comment comment) {
        comments.add(comment);
    }
}