package cn.edu.whut.sept.zuul;

/**
 * 游戏入口类，负责启动 World of Zuul 程序。
 * <p>
 * {@link #main(String[])} 创建一个 {@link Game} 实例并调用其 play() 方法，
 * 之后程序的运行完全由 Game 主循环控制。
 * </p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Main {

     /**
     * 程序入口：创建游戏实例并启动游戏主循环。
     *
     * @param args 命令行参数，当前版本未使用
     */
    public static void main(String[] args) {
        // 创建游戏对象，构造函数内部会创建房间和解析器
        Game game = new Game();
        // 进入主循环，直到用户输入 quit 才返回
        game.play();
    }
}
