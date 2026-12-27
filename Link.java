package cn.star.pair;
import java.net.*;
import java.io.*;
import java.util.*;
class Link extends Thread {
 interface Sink {void event(String s);}
 final Sink sink; final String code;
 volatile ServerSocket server; volatile Socket socket; volatile boolean closed;
 volatile PrintWriter writer;
 Link(String c,Sink s){code=c;sink=s;}
 void closeLink(){closed=true;try{if(server!=null)server.close();}catch(Exception ignored){}try{if(socket!=null)socket.close();}catch(Exception ignored){}}
 static boolean local(InetAddress a){return a instanceof Inet4Address && a.isSiteLocalAddress();}
 static String line(Socket s)throws Exception{
 StringBuilder b=new StringBuilder();InputStream i=s.getInputStream();
 while(b.length()<40){int v=i.read();if(v<0)throw new EOFException();if(v==10)return b.toString();b.append((char)v);}throw new IOException();}
 void send(String m){if(writer!=null)writer.print(m+"\n");if(writer!=null)writer.flush();}
 public void run(){try{
 if(code.isEmpty()){
 InetAddress ip=null;
 for(NetworkInterface n:Collections.list(NetworkInterface.getNetworkInterfaces()))for(InetAddress a:Collections.list(n.getInetAddresses()))if(local(a)&&(ip==null||n.getName().startsWith("wlan")))ip=a;
 if(ip==null)throw new IOException();
 server=new ServerSocket(39761,2,ip);if(closed)return;
 String pin=""+(1000+new java.security.SecureRandom().nextInt(9000));
 sink.event("room "+ip.getHostAddress()+"."+pin);
 for(int k=0;k<10;k++){
 socket=server.accept();socket.setSoTimeout(4000);
 try{if(pin.equals(line(socket)))break;}catch(IOException ignored){}
 socket.close();if(k==9)throw new IOException();
 }
 server.close();
 }else{
 if(!code.matches("([0-9]{1,3}\\.){4}[0-9]{4}"))throw new IOException();
 int p=code.lastIndexOf('.');
 InetAddress a=InetAddress.getByName(code.substring(0,p));if(!local(a))throw new IOException();
 socket=new Socket();if(closed)return;socket.connect(new InetSocketAddress(a,39761),5000);
 socket.setSoTimeout(6000);socket.getOutputStream().write((code.substring(p+1)+"\n").getBytes("UTF-8"));
 if(!line(socket).equals("ok"))throw new IOException();}
 socket.setSoTimeout(600000);writer=new PrintWriter(socket.getOutputStream());
 if(code.isEmpty())send("ok");sink.event("ready");
 while(!closed){String m=line(socket);if(!m.matches("go [012]|score [0-9]{1,3} [0-9]{1,2}"))break;sink.event(m);}
 }catch(Exception ignored){}finally{if(!closed)sink.event("lost");closeLink();}}
}
