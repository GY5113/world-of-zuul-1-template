/**
 * World of Zuul 文本冒险游戏的核心包。
 * <p>
 * 本包包含游戏的入口类、主控类、命令解析相关类以及房间类：
 * {@link Main} 负责启动程序，{@link Game} 装配迷宫并驱动主循环，
 * {@link Parser} 将用户输入解析为 {@link Command}，
 * {@link CommandWords} 维护合法命令列表，{@link Room} 表示迷宫中的房间。
 * </p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;
