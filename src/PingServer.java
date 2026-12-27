
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.Random;

public class PingServer {
    private static final int MAX_PACKET_SIZE = 1024; // 最大数据包大小
    private static final int DEFAULT_PORT = 8888; // 默认服务器端口号

    public static void main(String[] args) {
        int port = DEFAULT_PORT; // 默认端口号

        try (DatagramSocket socket = new DatagramSocket(port)) { // 创建UDP套接字，绑定默认端口
            System.out.println("PingServer started on port " + port + "...");

            while (true) {
                byte[] receiveBuffer = new byte[MAX_PACKET_SIZE]; // 创建接收缓冲区
                DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length); // 创建接收数据包
                socket.receive(receivePacket); // 接收客户端发送的数据包

                // 为每个客户端请求启动一个新线程处理
                new Thread(new RequestHandler(socket, receivePacket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static class RequestHandler implements Runnable {
        private DatagramSocket socket;
        private DatagramPacket receivePacket;
        private Random random;

        public RequestHandler(DatagramSocket socket, DatagramPacket receivePacket) {
            this.socket = socket;
            this.receivePacket = receivePacket;
            this.random = new Random();
        }

        @Override
        public void run() {
            InetAddress clientAddress = receivePacket.getAddress(); // 获取客户端地址
            int clientPort = receivePacket.getPort(); // 获取客户端端口号

            String request = new String(receivePacket.getData(), 0, receivePacket.getLength()); // 解析请求消息
            System.out.println("Received from " + clientAddress + ":" + clientPort + " - " + request);

            if (shouldSimulatePacketLoss(random)) { // 模拟数据包丢失
                System.out.println("Packet loss, request dropped.");
                return;
            }

            try {
                Thread.sleep(getRandomDelay(random)); // 随机延迟一段时间
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            String response = "Reply: " + request; // 构造响应消息
            byte[] sendBuffer = response.getBytes(); // 将响应消息转换为字节数组
            DatagramPacket sendPacket = new DatagramPacket(sendBuffer, sendBuffer.length, clientAddress, clientPort); // 创建发送数据包
            try {
                socket.send(sendPacket); // 发送响应数据包给客户端
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        private boolean shouldSimulatePacketLoss(Random random) {
            return random.nextInt(10) < 2; // 20%的概率模拟数据包丢失
        }

        private int getRandomDelay(Random random) {
            return random.nextInt(1000); // 随机延迟0-1000毫秒
        }
    }
}
