
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class PingClient {
    private static final int MAX_PACKET_SIZE = 1024; // 最大数据包大小
    private static final int NUM_REQUESTS = 10; // 发送请求的次数
    private static final String DEFAULT_HOST = "localhost"; // 默认服务器主机地址
    private static final int DEFAULT_PORT = 8888; // 默认服务器端口号

    public static void main(String[] args) {
        try (DatagramSocket socket = new DatagramSocket()) { // 创建UDP套接字
            InetAddress serverAddress = InetAddress.getByName(DEFAULT_HOST); // 转换默认主机地址为InetAddress对象
            int port = DEFAULT_PORT; // 默认服务器端口号

            System.out.println("PingClient started. Sending requests to " + DEFAULT_HOST + ":" + port);

            int sequenceNumber = 0;
            int numReceived = 0;
            long totalRTT = 0;
            long minRTT = Long.MAX_VALUE;
            long maxRTT = Long.MIN_VALUE;

            for (int i = 0; i < NUM_REQUESTS; i++) {
                sequenceNumber++; // 递增序列号
                String request = "PingUDP " + sequenceNumber + " " + System.currentTimeMillis() + "\r\n"; // 构造请求消息
                byte[] sendBuffer = request.getBytes(); // 将请求消息转换为字节数组
                DatagramPacket sendPacket = new DatagramPacket(sendBuffer, sendBuffer.length, serverAddress, port); // 创建发送数据包
                socket.send(sendPacket); // 发送数据包到服务器
                System.out.println("Sent request - " + request);

                try {
                    socket.setSoTimeout(1000); // 设置接收超时时间为1秒
                    byte[] receiveBuffer = new byte[MAX_PACKET_SIZE]; // 创建接收缓冲区
                    DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length); // 创建接收数据包
                    socket.receive(receivePacket); // 接收服务器的响应数据包
                    // 解析时间戳并计算往返时间
                    String timestampStr = request.split(" ")[2].replaceAll("\r\n", "");
                    long rtt = System.currentTimeMillis() - Long.parseLong(timestampStr);
                    System.out.println("Received reply - " + new String(receivePacket.getData(), 0, receivePacket.getLength()));
                    System.out.println("RTT: " + rtt + "ms");
                    numReceived++; // 增加接收到的响应数量
                    totalRTT += rtt; // 累计往返时间
                    minRTT = Math.min(minRTT, rtt); // 更新最小往返时间
                    maxRTT = Math.max(maxRTT, rtt); // 更新最大往返时间
                } catch (IOException e) {
                    System.out.println("Request " + sequenceNumber + " timed out.");
                }
            }

            // 打印统计信息
            System.out.println("\n--- Ping Statistics ---");
            System.out.println("Sent: " + NUM_REQUESTS);
            System.out.println("Received: " + numReceived);
            System.out.println("Lost: " + (NUM_REQUESTS - numReceived));
            System.out.println("Packet Loss: " + ((NUM_REQUESTS - numReceived) * 100 / NUM_REQUESTS) + "%");
            System.out.println("Min RTT: " + minRTT + "ms");
            System.out.println("Max RTT: " + maxRTT + "ms");
            System.out.println("Average RTT: " + (totalRTT / numReceived) + "ms");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
