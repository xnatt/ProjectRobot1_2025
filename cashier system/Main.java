import ui.POSConsole;

/**
 * POS系统启动入口
 */
public class Main {
    public static void main(String[] args) {
        // 启动控制台界面
        POSConsole posConsole = new POSConsole();
        posConsole.start();
    }
}