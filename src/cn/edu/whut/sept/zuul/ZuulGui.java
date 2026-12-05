package cn.edu.whut.sept.zuul;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 网络版的图形化用户界面客户端。
 * <p>
 * 用户通过图形界面输入用户名登录，之后既可以输入文字命令，
 * 也可以点击按钮执行 go / look / items / take / back / who 等操作。
 * 底层复用功能六定义的网络协议（以 &lt;&lt;END&gt;&gt; 标记一次响应的结束），
 * 因而无需修改任何已有的单机版或网络版代码。
 * </p>
 *
 * @author 你的姓名
 * @version 1.0
 */
public class ZuulGui extends JFrame
{
    /** 一次响应的结束标记，必须与服务器保持一致。 */
    private static final String END = "<<END>>";

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    /** 网络收发线程是否继续运行。 */
    private volatile boolean running = false;

    private final JTextArea output = new JTextArea();
    private final JTextField input = new JTextField();
    private final JButton sendButton = new JButton("发送");
    private final List<JButton> commandButtons = new ArrayList<>();

    public ZuulGui()
    {
        super("World of Zuul - 图形界面客户端");
        setSize(760, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // 输出区：只读、自动换行、带滚动条
        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.setFont(new Font("Monospaced", Font.PLAIN, 14));
        JScrollPane scrollPane = new JScrollPane(output);

        // 输入区：回车或点击按钮均可发送
        input.setEnabled(false);
        input.addActionListener((ActionEvent e) -> {
            sendCommand(input.getText());
            input.setText("");
        });
        sendButton.setEnabled(false);
        sendButton.addActionListener(e -> {
            sendCommand(input.getText());
            input.setText("");
        });
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.add(input, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        // 快捷命令按钮
        JPanel buttonPanel = new JPanel(new GridLayout(3, 4, 5, 5));
        String[] commands = {
                "go north", "go east", "go south", "go west",
                "look", "items", "take map", "drop",
                "back", "who", "help", "quit"
        };
        for (String cmd : commands) {
            JButton button = new JButton(cmd);
            button.setEnabled(false);
            button.addActionListener(e -> sendCommand(cmd));
            commandButtons.add(button);
            buttonPanel.add(button);
        }

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));
        bottomPanel.add(inputPanel, BorderLayout.NORTH);
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);

        setLayout(new BorderLayout(5, 5));
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    /**
     * 连接服务器并完成登录，随后启动后台线程持续接收响应。
     *
     * @param host 服务器地址
     * @param name 玩家姓名
     */
    public void connect(String host, String name)
    {
        new Thread(() -> {
            try {
                socket = new Socket(host, ZuulServer.PORT);
                in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);

                // 服务器首先发送姓名提示，先读掉以保证协议对齐
                readResponse();
                // 发送用户名完成登录
                send(name);
                // 读取欢迎信息和初始房间描述
                append(readResponse());
                append("已连接服务器，可以开始游戏。\n");

                running = true;
                setConnected(true);
                readLoop();
            }
            catch (IOException e) {
                append("连接失败：" + e.getMessage() + "\n");
            }
        }, "zuul-gui-network").start();
    }

    /** 后台循环：持续读取服务器响应并显示在输出区。 */
    private void readLoop()
    {
        try {
            while (running) {
                String response = readResponse();
                if (response == null) break;
                append(response);
                // 服务器对 quit 的响应为 Goodbye!，收到后结束会话
                if (response.contains("Goodbye!")) {
                    running = false;
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(this, "游戏结束，感谢游玩！");
                        dispose();
                    });
                    break;
                }
            }
        }
        catch (IOException e) {
            if (running) {
                append("连接已断开：" + e.getMessage() + "\n");
            }
        }
    }

    /**
     * 读取一次完整响应，直到遇到 END 标记。
     *
     * @return 响应文本；连接关闭时返回 null
     */
    private String readResponse() throws IOException
    {
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null && !line.equals(END)) {
            sb.append(line).append("\n");
        }
        return line == null ? null : sb.toString();
    }

    /** 向服务器发送一行文本。 */
    private void send(String text)
    {
        out.println(text);
    }

    /**
     * 发送一条游戏命令，并把命令回显到输出区。
     *
     * @param command 用户输入的命令
     */
    private void sendCommand(String command)
    {
        if (!running || command == null || command.trim().isEmpty()) return;
        String cmd = command.trim();
        append("> " + cmd + "\n");
        send(cmd);
    }

    /** 在输出区追加文本（线程安全地切换到 EDT 执行）。 */
    private void append(String text)
    {
        if (text == null) return;
        SwingUtilities.invokeLater(() -> {
            output.append(text);
            output.setCaretPosition(output.getDocument().getLength());
        });
    }

    /** 连接成功后启用输入控件。 */
    private void setConnected(boolean connected)
    {
        SwingUtilities.invokeLater(() -> {
            input.setEnabled(connected);
            sendButton.setEnabled(connected);
            for (JButton button : commandButtons) {
                button.setEnabled(connected);
            }
            input.requestFocus();
        });
    }

    public static void main(String[] args)
    {
        String host = args.length > 0 ? args[0] : "localhost";
        SwingUtilities.invokeLater(() -> {
            String name = JOptionPane.showInputDialog(
                    null, "请输入你的名字：", "World of Zuul", JOptionPane.QUESTION_MESSAGE);
            if (name == null || name.trim().isEmpty()) {
                name = "Player";
            }
            ZuulGui gui = new ZuulGui();
            gui.setVisible(true);
            gui.connect(host, name.trim());
        });
    }
}
