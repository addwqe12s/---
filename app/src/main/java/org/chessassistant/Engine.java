package org.chessassistant;
import java.io.*;
final class Engine implements Closeable {
 private Process process; private BufferedReader in; private BufferedWriter out;
 Engine(String executable) throws IOException {process=new ProcessBuilder(executable).redirectErrorStream(true).start();in=new BufferedReader(new InputStreamReader(process.getInputStream()));out=new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));send("uci");await("uciok");send("isready");await("readyok");}
 private void send(String s)throws IOException{out.write(s);out.newLine();out.flush();}
 private String await(String prefix)throws IOException{String line;while((line=in.readLine())!=null){if(line.startsWith(prefix))return line;}throw new IOException("Stockfish stopped");}
 synchronized String bestMove(String fen)throws IOException{if(!fen.matches("[prnbqkPRNBQK1-8/]+ [wb] [KQkq-]+ [a-h36-]+ [0-9]+ [0-9]+"))throw new IOException("Invalid FEN");send("position fen "+fen);send("go movetime 500");String[] parts=await("bestmove ").split(" ");return parts.length>1&&parts[1].matches("[a-h][1-8][a-h][1-8][qrbn]?")?parts[1]:null;}
 public void close(){if(process!=null)process.destroy();}
}