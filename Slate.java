import com.sun.net.httpserver.*;
import java.net.*;
import java.awt.Desktop;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;
import static java.nio.charset.StandardCharsets.UTF_8;

public final class Slate {
    private static final String HOST="127.0.0.1:18763";
    private static final URI HOME=URI.create("http://"+HOST+"/");

    // Replay each tab's history separately, so undo and saved games need no server sessions.
    static String replies(String history){
        Board b=new Board();
        List<Move> moves=b.legalMoves();
        if(!history.isEmpty()){
            for(String code:history.split(",")){
                Move chosen=moves.stream().filter(m->m.toString().equals(code))
                    .findFirst().orElseThrow(IllegalArgumentException::new);
                b=new Board(b,chosen);
                moves=b.legalMoves();
            }
        }
        return moves.stream().map(Move::toString).collect(Collectors.joining(","));
    }

    static void respond(HttpExchange x,int status,String type,byte[] data) throws IOException {
        x.getResponseHeaders().set("Content-Type",type+"; charset=utf-8");
        x.getResponseHeaders().set("Cache-Control","no-store");
        x.sendResponseHeaders(status,data.length);
        x.getResponseBody().write(data);
    }

    public static void main(String[] args) throws Exception {
        byte[] page;
        try(InputStream in=Slate.class.getResourceAsStream("/index.html")){
            page=new String(in.readAllBytes(),UTF_8).replace("const javaEngine=false;", "const javaEngine=true;").getBytes(UTF_8);
        }
        HttpServer server=HttpServer.create(new InetSocketAddress("127.0.0.1",HOME.getPort()),0);
        server.createContext("/",x->{
            try(x){
                String path=x.getRequestURI().getPath();
                if(!HOST.equals(x.getRequestHeaders().getFirst("Host"))){
                    respond(x,403,"text/plain",new byte[0]);
                } else if(path.equals("/") && x.getRequestMethod().equals("GET")){
                    respond(x,200,"text/html",page);
                } else if(path.equals("/moves") && x.getRequestMethod().equals("POST")
                        && "1".equals(x.getRequestHeaders().getFirst("X-Slate"))){
                    byte[] body=x.getRequestBody().readNBytes(32769);
                    try{
                        if(body.length>32768) throw new IllegalArgumentException();
                        respond(x,200,"text/plain",replies(new String(body,UTF_8)).getBytes(UTF_8));
                    }catch(IllegalArgumentException badMove){
                        respond(x,400,"text/plain",new byte[0]);
                    }
                } else respond(x,404,"text/plain",new byte[0]);
            }
        });
        server.start();
        System.out.println("Slate Chess - "+HOME+"\nKeep this window open while playing. Close it to stop.");
        if(args.length==0 && Desktop.isDesktopSupported()) Desktop.getDesktop().browse(HOME);
    }
}
