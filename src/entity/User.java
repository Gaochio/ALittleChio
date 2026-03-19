package entity;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class User implements Serializable {
    private String role;
    private int loginCount;

    private static final long serialVersionUID = 1L;
    private int userId;
    private String nickname;
    private String avatar;
    private int likeCount;
    private int followCount;
    private int fansCount;
    private int mutualCount;
    private long loginFailCount;
    private long lockUntilTimestamp;

    // 新增：添加 username 和 password 字段
    private String username;
    private String password;

    private String phone;
    private String bio;
    private String gender;

    // 点赞的视频ID列表
    private List<Integer> likedVideoIds;
    // 收藏的视频ID列表
    private List<Integer> collectedVideoIds;
    // 关注的用户名列表
    private List<String> followingUsernames;
    // 粉丝用户名列表
    private List<String> followerUsernames;
    // 收到的总点赞数（所有自己视频的点赞数之和）
    private int totalLikesReceived;

    // 无参构造：初始化所有列表，保证永远不为 null
    public User() {
        this.role = "user";
        this.loginCount = 0;
        this.likedVideoIds = new ArrayList<>();
        this.collectedVideoIds = new ArrayList<>();
        this.followingUsernames = new ArrayList<>();
        this.followerUsernames = new ArrayList<>();
        this.totalLikesReceived = 0;
        this.loginFailCount = 0;
        this.lockUntilTimestamp = 0;
    }

    // 全参构造：同样初始化所有列表，避免 null
    public User(int userId, String nickname, String avatar,
                int likeCount, int followCount, int fansCount,
                int mutualCount, String username, String password,
                String phone, String bio, String gender) {

        this.role = "user";
        this.loginCount = 0;
        this.userId = userId;
        this.nickname = nickname;
        this.avatar = avatar;
        this.likeCount = likeCount;
        this.followCount = followCount;
        this.fansCount = fansCount;
        this.mutualCount = mutualCount;
        this.username = username;
        this.password = password;
        this.phone = phone;
        this.bio = bio;
        this.gender = gender;

        // 关键：所有 List 类型字段在这里也初始化，永远不为 null
        this.likedVideoIds = new ArrayList<>();
        this.collectedVideoIds = new ArrayList<>();
        this.followingUsernames = new ArrayList<>();
        this.followerUsernames = new ArrayList<>();
        this.totalLikesReceived = 0;
        this.loginFailCount = 0;
        this.lockUntilTimestamp = 0;
    }

    public String getRole() {
        return role;
    }
    public void setRole(String role) {
        this.role = role;
    }
    public int getLoginCount() {
        return loginCount;
    }
    public void setLoginCount(int loginCount) {
        this.loginCount = loginCount;
    }
    // Getter & Setter 区域（保持你原有的全部不变）
    public long getLoginFailCount() {
        return loginFailCount;
    }

    public void setLoginFailCount(long loginFailCount) {
        this.loginFailCount = loginFailCount;
    }

    public long getLockUntilTimestamp() {
        return lockUntilTimestamp;
    }

    public void setLockUntilTimestamp(long lockUntilTimestamp) {
        this.lockUntilTimestamp = lockUntilTimestamp;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public int getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(int likeCount) {
        this.likeCount = likeCount;
    }

    public int getFollowCount() {
        return followCount;
    }

    public void setFollowCount(int followCount) {
        this.followCount = followCount;
    }

    public int getFansCount() {
        return fansCount;
    }

    public void setFansCount(int fansCount) {
        this.fansCount = fansCount;
    }

    public int getMutualCount() {
        return mutualCount;
    }

    public void setMutualCount(int mutualCount) {
        this.mutualCount = mutualCount;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getBio() {
        return bio;
    }
    public void setBio(String bio) {
        this.bio = bio;
    }
    public List<Integer> getLikedVideoIds() {
        return likedVideoIds;
    }
    public void setLikedVideoIds(List<Integer> likedVideoIds) {
        this.likedVideoIds = likedVideoIds;
    }
    public List<Integer> getCollectedVideoIds() {
        return collectedVideoIds;
    }
    public void setCollectedVideoIds(List<Integer> collectedVideoIds) {
        this.collectedVideoIds = collectedVideoIds;
    }
    public List<String> getFollowingUsernames() {
        return followingUsernames;
    }
    public void setFollowingUsernames(List<String> followingUsernames) {
        this.followingUsernames = followingUsernames;
    }
    public List<String> getFollowerUsernames() {
        return followerUsernames;
    }
    public void setFollowerUsernames(List<String> followerUsernames) {
        this.followerUsernames = followerUsernames;
    }
    public int getTotalLikesReceived() {
        return totalLikesReceived;
    }
    public void setTotalLikesReceived(int totalLikesReceived) {
        this.totalLikesReceived = totalLikesReceived;
    }
}