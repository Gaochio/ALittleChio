package ui;

import entity.Comment;
import entity.User;
import entity.Video;
import controller.VideoController;
import service.UserService;
import service.VideoServices;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class CommentFrame extends JFrame {
    private Video video;
    private VideoController controller;
    private JPanel commentPanel;
    private JScrollPane scrollPane;
    private JTextField commentField; // 用于发表顶级评论的输入框

    public CommentFrame(Video video, VideoController controller) {
        this.video = video;
        this.controller = controller;
        setTitle("评论 - " + video.getTitle());
        setSize(500, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        initUI();
        refreshComments();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // 评论列表区域（滚动）
        commentPanel = new JPanel();
        commentPanel.setLayout(new BoxLayout(commentPanel, BoxLayout.Y_AXIS));
        scrollPane = new JScrollPane(commentPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(30);
        add(scrollPane, BorderLayout.CENTER);

        // 底部发表评论面板（发表顶级评论）
        JPanel bottomPanel = new JPanel(new BorderLayout());
        commentField = new JTextField(); // 赋值给成员变量
        JButton publishBtn = new JButton("发表评论");
        publishBtn.addActionListener(e -> publishTopLevelComment());
        bottomPanel.add(commentField, BorderLayout.CENTER);
        bottomPanel.add(publishBtn, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    /** 刷新整个评论列表 */
    private void refreshComments() {
        commentPanel.removeAll();

        // 获取所有顶级评论（parentId == 0），按时间倒序（这里简单按ID倒序）
        List<Comment> topComments = video.getComments().stream()
                .filter(c -> c.getParentId() == 0)
                .sorted((a, b) -> Integer.compare(b.getId(), a.getId()))
                .collect(Collectors.toList());

        for (Comment top : topComments) {
            addCommentWithReplies(top, 0);
        }

        commentPanel.revalidate();
        commentPanel.repaint();
    }

    /** 递归添加一条评论及其回复，indentLevel 表示缩进层级（0为顶级） */
    private void addCommentWithReplies(Comment comment, int indentLevel) {
        JPanel itemPanel = createCommentPanel(comment, indentLevel);
        commentPanel.add(itemPanel);

        // 查找并添加子评论
        List<Comment> replies = video.getComments().stream()
                .filter(c -> c.getParentId() == comment.getId())
                .sorted((a, b) -> Integer.compare(a.getId(), b.getId())) // 按时间正序
                .collect(Collectors.toList());
        for (Comment reply : replies) {
            addCommentWithReplies(reply, indentLevel + 1);
        }
    }

    /** 创建单个评论的显示面板（包含点赞、回复、删除按钮） */
    /** 创建单个评论的显示面板（包含点赞、回复、删除按钮） */
    private JPanel createCommentPanel(Comment comment, int indentLevel) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(5, 10 + indentLevel * 20, 5, 5));
        panel.setBackground(new Color(245, 245, 245));

        // 上方：作者 + 时间
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topRow.setOpaque(false);
        JLabel authorLabel = new JLabel(comment.getAuthor());
        authorLabel.setFont(new Font("微软雅黑", Font.BOLD, 12));
        JLabel timeLabel = new JLabel(comment.getTime());
        timeLabel.setFont(new Font("微软雅黑", Font.PLAIN, 10));
        timeLabel.setForeground(Color.GRAY);
        topRow.add(authorLabel);
        topRow.add(timeLabel);
        panel.add(topRow, BorderLayout.NORTH);

        // 中间：评论内容 - 自动调整高度
        JTextArea contentArea = new JTextArea(comment.getContent());
        contentArea.setEditable(false);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setFont(new Font("微软雅黑", Font.PLAIN, 13));
        contentArea.setBackground(new Color(250, 250, 250));

        // 估算行数：每行大约可容纳的字符数（根据窗口宽度和缩进调整）
        int charsPerLine = 50 - indentLevel * 2;
        if (charsPerLine < 10) charsPerLine = 10;
        int textLength = comment.getContent().length();
        int estimatedLines = (int) Math.ceil((double) textLength / charsPerLine);
        estimatedLines = Math.max(1, estimatedLines);
        contentArea.setRows(estimatedLines);

        panel.add(contentArea, BorderLayout.CENTER);

        // 底部：点赞数 + 点赞按钮 + 回复按钮 + 删除按钮（如果权限满足）
        JPanel bottomRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomRow.setOpaque(false);

        JLabel likeCountLabel = new JLabel(String.valueOf(comment.getLikeCount()));
        likeCountLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));

        JButton likeBtn = new JButton("点赞");
        likeBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        User currentUser = controller.getCurrentUser();
        String currentNickname = currentUser !=null? currentUser.getNickname():null;
        String currentUsername = currentUser != null ? currentUser.getUsername() : null;
        if (currentUsername != null && comment.getLikedByUsernames().contains(currentUsername)) {
            likeBtn.setText("取消点赞");
        }
        likeBtn.addActionListener(e -> handleLike(comment, likeBtn, likeCountLabel));

        JButton replyBtn = new JButton("回复");
        replyBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        replyBtn.addActionListener(e -> showReplyDialog(comment));

        bottomRow.add(likeCountLabel);
        bottomRow.add(likeBtn);
        bottomRow.add(replyBtn);

        // 删除按钮：只有评论作者或视频作者可见
        boolean canDelete = (currentUsername != null) &&
                ((currentNickname !=null&&currentNickname.equals(comment.getAuthor()))||
                        (currentUsername!=null&& currentUsername.equals(video.getUploaderUsername())));
        if (canDelete) {
            JButton deleteBtn = new JButton("删除");
            deleteBtn.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            deleteBtn.setForeground(Color.RED);
            deleteBtn.addActionListener(e -> deleteComment(comment));
            bottomRow.add(deleteBtn);
        }

        panel.add(bottomRow, BorderLayout.SOUTH);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height));
        return panel;
    }

    /** 处理点赞/取消点赞 */
    private void handleLike(Comment comment, JButton likeBtn, JLabel likeCountLabel) {
        if (controller.getCurrentUser() == null) {
            JOptionPane.showMessageDialog(this, "请先登录");
            return;
        }
        String username = controller.getCurrentUser().getUsername();
        List<String> likedBy = comment.getLikedByUsernames();

        if (likedBy.contains(username)) {
            // 取消点赞
            likedBy.remove(username);
            comment.setLikeCount(comment.getLikeCount() - 1);
            likeBtn.setText("点赞");
        } else {
            // 点赞
            likedBy.add(username);
            comment.setLikeCount(comment.getLikeCount() + 1);
            likeBtn.setText("取消点赞");
        }
        likeCountLabel.setText(String.valueOf(comment.getLikeCount()));

        // 保存视频数据
        VideoServices.getInstance().saveVideos();
    }

    /** 显示回复输入对话框 */
    private void showReplyDialog(Comment parentComment) {
        if (controller.getCurrentUser() == null) {
            JOptionPane.showMessageDialog(this, "请先登录");
            return;
        }
        String replyContent = JOptionPane.showInputDialog(this, "输入回复内容：");
        if (replyContent == null || replyContent.trim().isEmpty()) return;

        // 创建新评论（作为回复）
        int newId = generateNewCommentId();
        Comment reply = new Comment(newId, video.getId(),
                controller.getCurrentUser().getNickname(),
                replyContent.trim(),
                parentComment.getId()); // parentId 设为被回复评论的ID
        video.addComment(reply);
        VideoServices.getInstance().saveVideos();
        // 新增：发送回复消息给被回复人
        User replyUser = UserService.getInstance().getUser(parentComment.getAuthor());
        if(replyUser != null){
            MessagePageUI.sendMessage(replyUser.getUsername(), "comment", controller.getCurrentUser().getUsername() + " 回复了你的评论：" + replyContent.trim());
        }

        refreshComments(); // 刷新列表
    }

    /** 发表顶级评论（从底部输入框） */
    private void publishTopLevelComment() {
        if (controller.getCurrentUser() == null) {
            JOptionPane.showMessageDialog(this, "请先登录");
            return;
        }
        String content = commentField.getText().trim(); // 直接使用成员变量
        if (content.isEmpty()) {
            JOptionPane.showMessageDialog(this, "评论内容不能为空");
            return;
        }
        int newId = generateNewCommentId();
        Comment comment = new Comment(newId, video.getId(),
                controller.getCurrentUser().getNickname(),
                content,
                0); // 顶级评论
        video.addComment(comment);
        VideoServices.getInstance().saveVideos();
        // 新增：发送评论消息给视频作者
        MessagePageUI.sendMessage(video.getUploaderUsername(), "comment", controller.getCurrentUser().getUsername() + " 评论了你的视频《" + video.getTitle() + "》：" + content);
        commentField.setText(""); // 清空输入框
        refreshComments();
    }

    /** 删除评论及其所有子评论 */
    private void deleteComment(Comment comment) {
        User currentUser = controller.getCurrentUser();
        if (currentUser == null) {
            JOptionPane.showMessageDialog(this, "请先登录");
            return;
        }

        // 权限判断：评论作者、视频作者、管理员
        boolean canDelete = currentUser.getNickname().equals(comment.getAuthor())          // 评论作者
                || currentUser.getUsername().equals(video.getUploaderUsername())          // 视频作者
                || "admin".equals(currentUser.getRole());                                 // 管理员
        if (!canDelete) {
            JOptionPane.showMessageDialog(this, "您无权删除此评论");
            return;
        }

        // 原有删除逻辑...
    }

    /** 递归删除指定 parentId 的所有子评论 */
    private void deleteCommentAndChildren(int parentId) {
        List<Comment> children = video.getComments().stream()
                .filter(c -> c.getParentId() == parentId)
                .collect(Collectors.toList());
        for (Comment child : children) {
            deleteCommentAndChildren(child.getId()); // 先删孙评论
            video.getComments().removeIf(c -> c.getId() == child.getId());
        }
    }

    /** 生成新的评论ID（简单策略：当前最大ID+1） */
    private int generateNewCommentId() {
        return video.getComments().stream().mapToInt(Comment::getId).max().orElse(0) + 1;
    }
}
