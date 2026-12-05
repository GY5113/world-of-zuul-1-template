/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 如果想开始执行这个游戏，用户需要创建Game类的一个实例并调用“play”方法。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;

import java.util.HashMap;
import java.util.Map;

import cn.edu.whut.sept.zuul.TransportRoom;

public class Game
{
    private Parser parser;
    private Room currentRoom;
    /** 命令词到命令动作对象的注册表。 */
    private Map<String, CommandAction> actions;
    /** 玩家进入当前房间之前所在的房间，用于 back 命令。 */
    private Room previousRoom;

    public Game()
    {
        createRooms();
        parser = new Parser();
        actions = new HashMap<>();
        actions.put("help", new HelpAction());
        actions.put("go", new GoAction());
        actions.put("quit", new QuitAction());
        actions.put("look", new LookAction());
        actions.put("back", new BackAction());
    }

    /**
     * 创建所有房间对象并连接其出口用以构建迷宫.
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        // office 是传送房间，进入后随机跳到 outside/theater/pub/lab 之一
        office = new TransportRoom("in the computing admin office",
                new Room[]{outside, theater, pub, lab});
 

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);
        theater.setExit("west", outside);
        pub.setExit("east", outside);
        lab.setExit("north", outside);
        lab.setExit("east", office);
        office.setExit("west", lab);

        currentRoom = outside;  // start game outside

        // 为每个房间放置物品
        outside.addItem(new Item("map", "a folded campus map", 1));
        theater.addItem(new Item("ticket", "a lecture ticket", 1));
        pub.addItem(new Item("mug", "a coffee mug", 2));
        lab.addItem(new Item("laptop", "a heavy laptop", 6));
        office.addItem(new Item("key", "an office key", 1));
    }

    public void play()
    {
        printWelcome();
        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行用户输入的游戏指令：先识别未知命令，再从注册表查找动作并执行.
     */
    private boolean processCommand(Command command)
    {
        if(command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }
        CommandAction action = actions.get(command.getCommandWord());
        if(action == null) {
            return false;
        }
        return action.execute(this, command);
    }

    void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 执行look指令，打印当前房间信息及房间内的所有物件.
     */
    void showLook()
    {
        System.out.println(currentRoom.getLongDescription());
        System.out.println(currentRoom.getItemList());
    }

    void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Go where?");
            return;
        }
        String direction = command.getSecondWord();
        Room nextRoom = currentRoom.getExit(direction);
        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            // 移动前记录上一个房间，供 back 命令回退
            previousRoom = currentRoom;
                        // 调用 uponEntry()：普通房间返回自身，传送房间随机跳转
            currentRoom = nextRoom.uponEntry();
 
            System.out.println(currentRoom.getLongDescription());
        }
    }

    /**
     * 执行 back 命令，把玩家带回上一个房间。
     * 本版本只支持回退一步：回到上一个房间后清除记录，不能连续回退。
     */
    void goBack()
    {
        if(previousRoom == null) {
            System.out.println("You cannot go back.");
            return;
        }
        currentRoom = previousRoom;
        // 一步回退后清空记录，避免反复来回跳
        previousRoom = null;
        System.out.println(currentRoom.getLongDescription());
    }

    boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;
        }
    }
}
