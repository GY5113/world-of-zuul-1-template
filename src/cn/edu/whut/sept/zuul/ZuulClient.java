package cn.edu.whut.sept.zuul;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * 网络多人版客户端。
 * 连接服务器后输入用户名登录，之后每行输入作为一条命令发给服务器，
 * 并把服务器的响应打印到控制台。
 *
 * @author 你的姓名
 * @version 1.0
 */
public class ZuulClient
{
    private static final String END = "<<END>>";

    public static void main(String[] args)
    {
        String host = args.length > 0 ? args[0] : "localhost";
        try (Socket socket = new Socket(host, ZuulServer.PORT)) {
            BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            PrintWriter out = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            BufferedReader console = new BufferedReader(new InputStreamReader(System.in));

            // 读取服务器的姓名提示
            readResponse(in);

            String input;
            while (true) {
                System.out.print("> ");
                input = console.readLine();
                if (input == null) break;
                out.println(input);
                String response = readResponse(in);
                if (response.contains("Goodbye!")) break;
            }
        }
        catch (IOException e) {
            System.err.println("Client error: " + e.getMessage());
        }
    }

    /**
     * 持续读取服务器响应直到遇到 END 标记，并逐行打印。
     *
     * @return 拼接后的完整响应文本
     */
    private static String readResponse(BufferedReader in) throws IOException
    {
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = in.readLine()) != null && !line.equals(END)) {
            System.out.println(line);
            sb.append(line).append("\n");
        }
        return sb.toString();
    }
}
