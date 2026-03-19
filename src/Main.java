import controller.VideoController;

public class Main {
    public static void main(String[] args) {
        // 先打开登录窗口
         VideoController.getInstance().start();
        // 登录成功后会自动打开“我的”页面
    }
}
