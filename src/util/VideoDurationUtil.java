package util;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class VideoDurationUtil {

    /**
     * 获取视频时长（秒）
     * @param videoFile 视频文件
     * @return 时长（秒），失败返回 -1
     */
    public static int getDuration(File videoFile) {
        if (!videoFile.exists()) return -1;

        File ffprobeExecutable = null;
        try {
            // 1. 从项目资源中提取 ffprobe 到临时文件
            ffprobeExecutable = extractFFprobe();

            // 2. 构建命令
            ProcessBuilder pb = new ProcessBuilder(
                    ffprobeExecutable.getAbsolutePath(),
                    "-v", "error",
                    "-show_entries", "format=duration",
                    "-of", "default=noprint_wrappers=1:nokey=1",
                    videoFile.getAbsolutePath()
            );
            pb.redirectErrorStream(true);

            // 3. 执行命令
            Process process = pb.start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line = reader.readLine();
            int exitCode = process.waitFor();

            if (exitCode == 0 && line != null && !line.isEmpty()) {
                double seconds = Double.parseDouble(line.trim());
                return (int) Math.round(seconds);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            // 4. 删除临时文件（可选）
            if (ffprobeExecutable != null) {
                ffprobeExecutable.delete();
            }
        }
        return -1;
    }

    /**
     * 将 resources/bin/ffprobe(.exe) 提取到临时目录，并设置为可执行
     */
    private static File extractFFprobe() throws IOException {
        String os = System.getProperty("os.name").toLowerCase();
        String resourcePath = "/bin/ffprobe" + (os.contains("win") ? ".exe" : "");
        InputStream in = VideoDurationUtil.class.getResourceAsStream(resourcePath);
        if (in == null) {
            throw new FileNotFoundException("Resource not found: " + resourcePath);
        }

        File tempFile = File.createTempFile("ffprobe", os.contains("win") ? ".exe" : "");
        tempFile.deleteOnExit();
        Files.copy(in, tempFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        tempFile.setExecutable(true);
        return tempFile;
    }
}