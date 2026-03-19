package service;

import entity.User;
import ui.MessagePageUI;
import util.MD5Util;
import util.ValidationUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.io.*;

public class UserService {
    private static UserService instance;
    private static Map<String, User> userMap; // 键为用户名

    private  static final String DATA_FILE = "users.dat";
    private long failCount;

    private UserService() {
            userMap = new HashMap<>();
            loadUsers();
            // 初始化管理员
            User admin = new User(100001, "管理员", "default_avatar.png",
                    999, 888, 777, 666,
                    "admin", MD5Util.encrypt("123456"),
                    "13800138000", "系统管理员", "男");
            admin.setRole("admin");
            userMap.put("admin", admin);

            saveUsers();
        }


    public static UserService getInstance() {
        if (instance == null) {
            instance = new UserService();
        }
        return instance;
    }
    // ==================== 文件持久化 ====================
    @SuppressWarnings("unchecked")
    private synchronized void loadUsers() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            return; // 文件不存在，使用空map
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            userMap = (Map<String, User>) ois.readObject();
            for(User user : userMap.values()) {
                if(user.getRole() ==null) {
                    user.setRole("admin");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            // 加载失败时重新初始化
            userMap = new HashMap<>();
        }
    }

     public synchronized void saveUsers() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(userMap);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static User getUser(String username) {
        return userMap.get(username);
    }

    public synchronized void removeVideoFromAllUsers(int videoId, String uploaderUsername, int videoLikeCount) {
        for (User user : userMap.values()) {
            user.getLikedVideoIds().remove((Integer) videoId);
            user.getCollectedVideoIds().remove((Integer) videoId);
        }
        User author = userMap.get(uploaderUsername);
        if (author != null) {
            author.setLikeCount(author.getLikeCount() - videoLikeCount);
            if (author.getLikeCount() < 0) author.setLikeCount(0);
        }
        saveUsers();
    }

    public synchronized boolean follow(String followerUsername, String followeeUsername) {
        if(followerUsername.equals(followeeUsername)) return false;
        User follower = userMap.get(followerUsername);
        User followee = userMap.get(followeeUsername);
        if(follower == null || followee == null) return false;
        if(follower.getFollowingUsernames().contains(followeeUsername)) return false;

        follower.getFollowingUsernames().add(followeeUsername);
        followee.getFollowerUsernames().add(followerUsername);

        follower.setFollowCount(follower.getFollowingUsernames().size());
        followee.setFansCount(followee.getFollowerUsernames().size());

        updateMutualCount(follower);
        updateMutualCount(followee);
        saveUsers();
        // 新增：发送关注消息给被关注人
        MessagePageUI.sendMessage(followeeUsername, "follow", followerUsername + " 关注了你，快去回关吧～");
        return true;

    }

    public synchronized boolean unfollow(String followerUsername, String followeeUsername) {
        User follower = userMap.get(followerUsername);
        User followee = userMap.get(followeeUsername);
        if(follower == null || followee == null) return false;
        if(!follower.getFollowingUsernames().contains(followeeUsername)) return false;

        follower.getFollowingUsernames().remove(followeeUsername);
        followee.getFollowerUsernames().remove(followerUsername);

        follower.setFollowCount(follower.getFollowingUsernames().size());
        followee.setFansCount(followee.getFollowerUsernames().size());

        updateMutualCount(follower);
        updateMutualCount(followee);

        saveUsers();
        return true;
    }
    private void updateMutualCount(User user) {
        int mutual = 0;
        for(String f: user.getFollowingUsernames()) {
            User u = userMap.get(f);
            if(u != null&&u.getFollowingUsernames().contains(user.getUsername())){
                mutual++;
            }
        }
        user.setMutualCount(mutual);
    }
    /**
     * 注册新用户
     * @param user 用户对象（密码为明文）
     * @return 注册结果，包含成功/失败及提示信息
     */
    public synchronized RegisterResult register(User user) {
        RegisterResult result = new RegisterResult();

        // 1. 校验用户名唯一性
        if (userMap.containsKey(user.getUsername())) {
            result.setSuccess(false);
            result.setMessage("用户名已存在");
            return result;
        }

        // 2. 校验手机号格式
        if (!ValidationUtil.isValidPhone(user.getPhone())) {
            result.setSuccess(false);
            result.setMessage("手机号格式不正确");
            return result;
        }

        // 3. 密码MD5加密
        String encryptedPassword = MD5Util.encrypt(user.getPassword());
        user.setPassword(encryptedPassword);

        // 4. 保存用户（此时密码已加密）
        userMap.put(user.getUsername(), user);
        saveUsers();

        result.setSuccess(true);
        result.setMessage("注册成功");
        return result;
    }

    // 登录方法（之前已修改，注意密码比对时也要用MD5）
    public synchronized LoginResult login(String username, String password) {
        LoginResult result = new LoginResult();
        User user = userMap.get(username);

        // 1. 用户不存在
        if (user == null) {
            result.setSuccess(false);
            result.setMessage("用户不存在");
            return result;
        }

        // 2. 检查账户是否锁定
        long now = System.currentTimeMillis();
        if (user.getLockUntilTimestamp() > now) {
            long remaining = (user.getLockUntilTimestamp() - now) / 1000 / 60;
            result.setSuccess(false);
            result.setMessage("账户已锁定，剩余 " + remaining + " 分钟");
            result.setRemainingLockTime(user.getLockUntilTimestamp() - now);
            return result;
        }

        // 3. 对输入的密码进行MD5加密后与存储的密文比对
        String encryptedInput = MD5Util.encrypt(password);
        if (user.getPassword().equals(encryptedInput)) {
            // 登录成功：重置失败计数、解锁、增加登录次数
            user.setLoginFailCount(0);
            user.setLockUntilTimestamp(0);
            user.setLoginCount(user.getLoginCount() + 1);
            saveUsers();

            result.setSuccess(true);
            result.setMessage("登录成功");
            result.setUser(user);
            return result;
        } else {
            // 密码错误：增加失败计数，可能锁定账户
            long failCount = user.getLoginFailCount() + 1;
            user.setLoginFailCount(failCount);
            if (failCount >= 3) {
                long lockTime = now + 5 * 60 * 1000; // 锁定5分钟
                user.setLockUntilTimestamp(lockTime);
                result.setMessage("密码错误已达3次，账户已锁定5分钟");
            } else {
                result.setMessage("密码错误，您还有 " + (3 - failCount) + " 次机会");
            }
            saveUsers(); // 保存锁定状态
            result.setSuccess(false);
            return result;
        }
    }

    public List<User> getAllUsers(){
        return new ArrayList<>(userMap.values());
    }

    public List<User> getUsersSortedByLoginCount() {
        List<User> users = new ArrayList<>(userMap.values());
        users.sort((u1, u2) -> Integer.compare(u2.getLoginCount(), u1.getLoginCount()));
        return users;
    }
    public List<User> getUsersSortedByVideoCount() {
        List<User> users = new ArrayList<>(userMap.values());
        // 需要 VideoServices 来获取每个用户的作品数
        VideoServices videoServices = VideoServices.getInstance();
        users.sort((u1, u2) -> {
            int count1 = (int) videoServices.getAllVideos().stream()
                    .filter(v -> v.getUploaderUsername().equals(u1.getUsername())).count();
            int count2 = (int) videoServices.getAllVideos().stream()
                    .filter(v -> v.getUploaderUsername().equals(u2.getUsername())).count();
            return Integer.compare(count2, count1); // 降序
        });
        return users;
    }
    /**
     * 封禁用户（设置锁定时间）
     * @param username 要封禁的用户名
     * @param lockMinutes 锁定分钟数（0表示解封）
     * @return 是否成功
     */
    public synchronized boolean banUser(String username, int lockMinutes) {
        User user = userMap.get(username);
        if (user == null) return false;
        if (lockMinutes > 0) {
            user.setLockUntilTimestamp(System.currentTimeMillis() + lockMinutes * 60 * 1000);
        } else {
            user.setLockUntilTimestamp(0); // 解封
            user.setLoginFailCount(0);     // 同时重置失败次数
        }
        saveUsers();
        return true;
    }
    // 内部类：注册结果
    public static class RegisterResult {
        private boolean success;
        private String message;

        // getter/setter
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }

    /**
     * 修改用户密码
     * @param username 用户名
     * @param oldPassword 旧密码（明文）
     * @param newPassword 新密码（明文）
     * @return true 修改成功，false 失败（用户不存在或旧密码错误）
     */
    public synchronized boolean changePassword(String username, String oldPassword, String newPassword) {
        User user = userMap.get(username);
        if (user == null) {
            return false;
        }
        // 对旧密码加密后比对
        String encryptedOld = MD5Util.encrypt(oldPassword);
        if (!user.getPassword().equals(encryptedOld)) {
            return false; // 旧密码错误
        }
        // 设置新密码（加密后保存）
        user.setPassword(MD5Util.encrypt(newPassword));
        saveUsers();
        return true;
    }

    // 内部类：登录结果（如果之前没定义，需要定义）
    public static class LoginResult {
        private boolean success;
        private String message;
        private long remainingLockTime;
        private User user;

        // getter/setter
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public long getRemainingLockTime() { return remainingLockTime; }
        public void setRemainingLockTime(long remainingLockTime) { this.remainingLockTime = remainingLockTime; }
        public synchronized User getUser(String username) { return userMap.get(username); }
        public void setUser(User user) { this.user = user; }
    }
}