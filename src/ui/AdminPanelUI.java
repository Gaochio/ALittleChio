package ui;

import controller.VideoController;
import entity.Comment;
import entity.User;
import entity.Video;
import service.UserService;
import service.VideoServices;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class AdminPanelUI extends JPanel {
    private VideoController controller;

    // 主标签页
    private JTabbedPane tabbedPane;

    // 用户管理组件
    private JTable userTable;
    private DefaultTableModel userTableModel;

    // 视频管理组件
    private JTable videoTable;
    private DefaultTableModel videoTableModel;

    // 评论管理组件
    private JTable commentTable;
    private DefaultTableModel commentTableModel;

    public AdminPanelUI(VideoController controller) {
        this.controller = controller;
        setLayout(new BorderLayout());
        initUI();
    }

    private void initUI() {
        // 顶部标题和返回按钮
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(0, 153, 255));
        topPanel.setPreferredSize(new Dimension(getWidth(), 50));

        JLabel title = new JLabel("管理后台", SwingConstants.CENTER);
        title.setFont(new Font("微软雅黑", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        topPanel.add(title, BorderLayout.CENTER);

        JButton backBtn = new JButton("返回我的");
        backBtn.addActionListener(e -> controller.switchToMine());
        topPanel.add(backBtn, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        // 创建标签页
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("用户管理", createUserManagementPanel());
        tabbedPane.addTab("视频管理", createVideoManagementPanel());
        tabbedPane.addTab("评论管理", createCommentManagementPanel());

        add(tabbedPane, BorderLayout.CENTER);
    }

    // ==================== 用户管理 ====================
    private JPanel createUserManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // 用户表格
        String[] columns = {"用户名", "昵称", "角色", "状态", "登录次数", "作品数"};
        userTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(userTableModel);
        userTable.setRowHeight(30);
        userTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(userTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // 底部操作按钮
        JPanel bottomPanel = new JPanel(new FlowLayout());

        JComboBox<String> sortCombo = new JComboBox<>(new String[]{"默认排序", "按作品数降序", "按登录次数降序"});
        sortCombo.addActionListener(e -> sortUsers((String) sortCombo.getSelectedItem()));

        JButton banBtn = new JButton("封禁选中用户");
        JButton unbanBtn = new JButton("解封选中用户");

        banBtn.addActionListener(e -> banSelectedUser(5)); // 封禁5分钟
        unbanBtn.addActionListener(e -> banSelectedUser(0)); // 0表示解封

        bottomPanel.add(new JLabel("排序:"));
        bottomPanel.add(sortCombo);
        bottomPanel.add(banBtn);
        bottomPanel.add(unbanBtn);

        panel.add(bottomPanel, BorderLayout.SOUTH);

        loadUserData(); // 加载用户数据
        return panel;
    }

    private void loadUserData() {
        userTableModel.setRowCount(0);
        UserService userService = UserService.getInstance();
        List<User> users = userService.getAllUsers();
        VideoServices videoServices = VideoServices.getInstance();

        for (User user : users) {
            String status = user.getLockUntilTimestamp() > System.currentTimeMillis() ? "已封禁" : "正常";
            long videoCount = videoServices.getAllVideos().stream()
                    .filter(v -> v.getUploaderUsername().equals(user.getUsername()))
                    .count();
            userTableModel.addRow(new Object[]{
                    user.getUsername(),
                    user.getNickname(),
                    user.getRole(),
                    status,
                    user.getLoginCount(),
                    videoCount
            });
        }
    }

    private void sortUsers(String sortType) {
        List<User> sorted;
        UserService userService = UserService.getInstance();
        if ("按作品数降序".equals(sortType)) {
            sorted = userService.getUsersSortedByVideoCount();
        } else if ("按登录次数降序".equals(sortType)) {
            sorted = userService.getUsersSortedByLoginCount();
        } else {
            sorted = userService.getAllUsers(); // 默认排序
        }
        userTableModel.setRowCount(0);
        VideoServices videoServices = VideoServices.getInstance();
        for (User user : sorted) {
            String status = user.getLockUntilTimestamp() > System.currentTimeMillis() ? "已封禁" : "正常";
            long videoCount = videoServices.getAllVideos().stream()
                    .filter(v -> v.getUploaderUsername().equals(user.getUsername()))
                    .count();
            userTableModel.addRow(new Object[]{
                    user.getUsername(),
                    user.getNickname(),
                    user.getRole(),
                    status,
                    user.getLoginCount(),
                    videoCount
            });
        }
    }

    private void banSelectedUser(int minutes) {
        int row = userTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "请先选中一个用户");
            return;
        }
        String username = (String) userTableModel.getValueAt(row, 0);
        String role = (String) userTableModel.getValueAt(row, 2);
        if ("admin".equals(role)) {
            JOptionPane.showMessageDialog(this, "不能封禁管理员");
            return;
        }
        boolean success = UserService.getInstance().banUser(username, minutes);
        if (success) {
            JOptionPane.showMessageDialog(this, minutes > 0 ? "已封禁" : "已解封");
            loadUserData();
        } else {
            JOptionPane.showMessageDialog(this, "操作失败");
        }
    }

    // ==================== 视频管理 ====================
    private JPanel createVideoManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // 视频表格列
        String[] columns = {"视频ID", "标题", "作者", "点赞数", "收藏数", "操作"};
        videoTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5; // 操作列可编辑（用于按钮）
            }
        };
        videoTable = new JTable(videoTableModel);
        videoTable.setRowHeight(35);

        // 为操作列设置按钮渲染器和编辑器
        videoTable.getColumnModel().getColumn(5).setCellRenderer(new ButtonRenderer());
        videoTable.getColumnModel().getColumn(5).setCellEditor(new ButtonEditor(new JCheckBox(), "video"));

        JScrollPane scrollPane = new JScrollPane(videoTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // 刷新按钮
        JButton refreshBtn = new JButton("刷新视频列表");
        refreshBtn.addActionListener(e -> loadVideoData());
        panel.add(refreshBtn, BorderLayout.SOUTH);

        loadVideoData();
        return panel;
    }

    private void loadVideoData() {
        videoTableModel.setRowCount(0);
        List<Video> videos = VideoServices.getInstance().getAllVideos();
        for (Video v : videos) {
            videoTableModel.addRow(new Object[]{
                    v.getId(),
                    v.getTitle(),
                    v.getAuthor(),
                    v.getLikeCount(),
                    v.getCollectCount(),
                    "删除"
            });
        }
    }

    // ==================== 评论管理 ====================
    private JPanel createCommentManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // 评论表格列（包含评论ID用于精确删除）
        String[] columns = {"视频ID", "视频标题", "评论ID", "评论作者", "内容", "时间", "操作"};
        commentTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6; // 操作列
            }
        };
        commentTable = new JTable(commentTableModel);
        commentTable.setRowHeight(35);

        commentTable.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        commentTable.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox(), "comment"));

        // 隐藏评论ID列（可选，但不隐藏也可以）
        // commentTable.getColumnModel().getColumn(2).setMinWidth(0);
        // commentTable.getColumnModel().getColumn(2).setMaxWidth(0);

        JScrollPane scrollPane = new JScrollPane(commentTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        JButton refreshBtn = new JButton("刷新评论列表");
        refreshBtn.addActionListener(e -> loadCommentData());
        panel.add(refreshBtn, BorderLayout.SOUTH);

        loadCommentData();
        return panel;
    }

    private void loadCommentData() {
        commentTableModel.setRowCount(0);
        List<Video> videos = VideoServices.getInstance().getAllVideos();
        for (Video v : videos) {
            for (Comment c : v.getComments()) {
                commentTableModel.addRow(new Object[]{
                        v.getId(),
                        v.getTitle(),
                        c.getId(),
                        c.getAuthor(),
                        c.getContent(),
                        c.getTime(),
                        "删除"
                });
            }
        }
    }

    // ==================== 按钮渲染器与编辑器 ====================
    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            setText(value == null ? "" : value.toString());
            return this;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean isPushed;
        private int currentRow;
        private String type; // "video" 或 "comment"

        public ButtonEditor(JCheckBox checkBox, String type) {
            super(checkBox);
            this.type = type;
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> {
                fireEditingStopped();
                // 根据类型执行删除操作
                if ("video".equals(type)) {
                    int videoId = (int) videoTable.getValueAt(currentRow, 0);
                    deleteVideo(videoId);
                } else if ("comment".equals(type)) {
                    int videoId = (int) commentTable.getValueAt(currentRow, 0);
                    int commentId = (int) commentTable.getValueAt(currentRow, 2);
                    deleteComment(videoId, commentId);
                }
            });
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            currentRow = row;
            label = value == null ? "" : value.toString();
            button.setText(label);
            isPushed = true;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            isPushed = false;
            return label;
        }

        @Override
        public boolean stopCellEditing() {
            isPushed = false;
            return super.stopCellEditing();
        }

        private void deleteVideo(int videoId) {
            String adminUsername = controller.getCurrentUser().getUsername();
            boolean success = VideoServices.getInstance().deleteVideo(videoId, adminUsername);
            if (success) {
                JOptionPane.showMessageDialog(AdminPanelUI.this, "视频删除成功");
                loadVideoData(); // 刷新视频表格
                loadCommentData(); // 评论也刷新，因为视频删除会影响评论
            } else {
                JOptionPane.showMessageDialog(AdminPanelUI.this, "删除失败，可能无权限");
            }
        }

        private void deleteComment(int videoId, int commentId) {
            String adminUsername = controller.getCurrentUser().getUsername();
            boolean success = VideoServices.getInstance().deleteComment(videoId, commentId, adminUsername);
            if (success) {
                JOptionPane.showMessageDialog(AdminPanelUI.this, "评论删除成功");
                loadCommentData(); // 刷新评论表格
            } else {
                JOptionPane.showMessageDialog(AdminPanelUI.this, "删除失败，可能无权限");
            }
        }
    }
}
