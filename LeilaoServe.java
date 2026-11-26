import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class LeilaoServe{
    private static final int PORT = 12345;
    private static final long DURACAO_LEILAO = 5;

    private  final AtomicInteger Contador_Leilao_ID = new AtomicInteger(1);
    private  final Map<Integer, ItemLeilao> itens_leilao = new LinkedHashMap<>();
    private  final List<ClientHandler> clientes_conectados = new ArrayList<>();
    private  final ScheduledExecutorService scheduler = Executors.new ScheduledThreadPool(1);
    private  final Object lock = new Object();
    
    //organizado para refatorar o código
    public static void main(String[] args){
        new LeilaoServe().startServer();
    }



    private void startServer(){
        System.out.println("[LEILÃO] Servidor Iniciado na porta" + PORT + "...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)){
            System.out.println("[LEILÃO] Aguardando Clientes...");
            while (true){
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket);
                synchronized (lock){
                    clientes_conectados.add(handler);
                    
                }
            }
        }

    }

}
