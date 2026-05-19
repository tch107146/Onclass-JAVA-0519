import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;

public class Onclass_JAVA_0519 extends JFrame {

    public Onclass_JAVA_0519() {
        setTitle("Java OOP Challenge - 傳統卡通風格濾鏡");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new FlowLayout(FlowLayout.CENTER, 20, 20));

        try {
            // 1. 讀取影像 (支援 png 或 jpg)
            File inputFile = new File("imginput.png");
            if (!inputFile.exists()) {
                inputFile = new File("imginput.jpg");
            }
            
            if (!inputFile.exists()) {
                JOptionPane.showMessageDialog(this, "找不到 imginput.png 或 imginput.jpg，請確認檔案是否存在！");
                System.exit(0);
            }

            BufferedImage originalImage = ImageIO.read(inputFile);

            // 2. 進行卡通濾鏡處理
            BufferedImage cartoonImage = applyCartoonFilter(originalImage);

            // 3. 匯出處理後的圖片 (選用)
            File outputFile = new File("cartoon_output.png");
            ImageIO.write(cartoonImage, "png", outputFile);

            // 4. 設定 Swing 介面顯示
            JLabel lblOriginal = new JLabel(new ImageIcon(scaleImage(originalImage, 400)));
            lblOriginal.setText("Original Image");
            lblOriginal.setHorizontalTextPosition(JLabel.CENTER);
            lblOriginal.setVerticalTextPosition(JLabel.BOTTOM);

            JLabel lblCartoon = new JLabel(new ImageIcon(scaleImage(cartoonImage, 400)));
            lblCartoon.setText("Cartoon Filter");
            lblCartoon.setHorizontalTextPosition(JLabel.CENTER);
            lblCartoon.setVerticalTextPosition(JLabel.BOTTOM);

            add(lblOriginal);
            add(lblCartoon);

            pack();
            setLocationRelativeTo(null); // 置中顯示

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 核心演算法：套用卡通濾鏡
     */
    private BufferedImage applyCartoonFilter(BufferedImage original) {
        int width = original.getWidth();
        int height = original.getHeight();

        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        BufferedImage gray = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);
        
        // 取得灰階影像以供邊緣偵測使用
        Graphics g = gray.getGraphics();
        g.drawImage(original, 0, 0, null);
        g.dispose();

        // Sobel 算子 (用於偵測 X 軸與 Y 軸的邊緣)
        int[][] sobelX = {{-1, 0, 1}, {-2, 0, 2}, {-1, 0, 1}};
        int[][] sobelY = {{-1, -2, -1}, {0, 0, 0}, {1, 2, 1}};
        
        // 邊緣偵測的門檻值 (可根據影像動態調整，值越小線條越多)
        int edgeThreshold = 120; 
        
        // 色彩量化的階層 (值越大色塊感越重)
        int quantizeStep = 32; 

        // 進行卷積運算與色彩處理 (略過最外層 1 pixel 邊界避免超出陣列)
        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                
                // --- 步驟 A: 色彩量化 (Color Quantization) ---
                int rgb = original.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int gr = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;

                r = (r / quantizeStep) * quantizeStep;
                gr = (gr / quantizeStep) * quantizeStep;
                b = (b / quantizeStep) * quantizeStep;
                int quantizedColor = (r << 16) | (gr << 8) | b;

                // --- 步驟 B: Sobel 邊緣偵測 (Edge Detection) ---
                int pixelX = 0;
                int pixelY = 0;
                
                // 3x3 矩陣卷積運算
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        int grayVal = gray.getRGB(x + j, y + i) & 0xFF;
                        pixelX += grayVal * sobelX[i + 1][j + 1];
                        pixelY += grayVal * sobelY[i + 1][j + 1];
                    }
                }
                
                // 計算梯度強度
                int magnitude = (int) Math.sqrt(pixelX * pixelX + pixelY * pixelY);

                // --- 步驟 C: 影像合併 ---
                // 如果強度大於門檻，畫上黑色邊緣；否則填入量化後的色塊
                if (magnitude > edgeThreshold) {
                    result.setRGB(x, y, 0x000000); // 黑色邊線
                } else {
                    result.setRGB(x, y, quantizedColor);
                }
            }
        }
        return result;
    }

    /**
     * 輔助工具：縮放影像以適應螢幕預覽
     */
    private Image scaleImage(BufferedImage img, int targetWidth) {
        int targetHeight = (int) (img.getHeight() * ((double) targetWidth / img.getWidth()));
        return img.getScaledInstance(targetWidth, targetHeight, Image.SCALE_SMOOTH);
    }

    public static void main(String[] args) {
        // 在 Event Dispatch Thread 中啟動 Swing
        SwingUtilities.invokeLater(() -> {
            new Onclass_JAVA_0519().setVisible(true);
        });
    }
}