import java.io.*;
import java.math.*;
import java.security.*;
import java.text.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;
import java.util.regex.*;
import java.util.stream.*;
import static java.util.stream.Collectors.joining;
import static java.util.stream.Collectors.toList;

class Result {

    /*
     * Complete the 'shortestReach' function below.
     *
     * The function is expected to return an INTEGER_ARRAY.
     * The function accepts following parameters:
     *  1. INTEGER n
     *  2. 2D_INTEGER_ARRAY edges
     *  3. INTEGER s
     */

    public static List<Integer> shortestReach(int n, List<List<Integer>> edges, int s) {
        // Write your code here


        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i <= n; i++) {
            adj.add(new ArrayList<>());
        }
        for (List<Integer> edge : edges) {
            int u = edge.get(0);
            int v = edge.get(1);
            int w = edge.get(2);
            adj.get(u).add(new int[]{v,w});
            adj.get(v).add(new int[]{u,w});
        }


        int[] dist = new int[n+1 ];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[s] = 0;
        boolean[] visited = new boolean[n+1 ];
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> Integer.compare(a[1], b[1]));
        pq.add(new int[]{s, 0});
        while(!pq.isEmpty()){
            int[] current=pq.poll();
            int u = current[0];
            int d=current[1];
            if (visited[u]==true) {
                continue;
            }
            else{
                visited[u]=true;
            }
            for(int[] near:adj.get(u)){
                int v = near[0];
                int weight=near[1];
                if (!visited[v] && dist[u] + weight < dist[v]){
                    dist[v] = dist[u] + weight;
                    pq.add(new int[]{v, dist[v]});
                }
            }

        }

        List<Integer> res=new ArrayList<>();
        for(int i=1;i<n+1;i++){
            if(i==s){
                continue;
            }

            else if(i!=s){
                if(dist[i]==Integer.MAX_VALUE){res.add(-1);}
                else{res.add(dist[i]);}
            }
        }
        return res;
    }

}

class Solution {
    static class FastReader {
        private final InputStream in = System.in;
        private final byte[] buffer = new byte[1 << 16];
        private int ptr = 0, buflen = 0;

        private int readByte() throws IOException {
            if (ptr >= buflen) {
                buflen = in.read(buffer);
                ptr = 0;
                if (buflen <= 0) return -1;
            }
            return buffer[ptr++];
        }

        public int nextInt() throws IOException {
            int c = readByte();
            while (c >= 0 && c <= 32) {
                c = readByte();
            }
            if (c == -1) return -1;
            int res = 0;
            while (c > 32) {
                res = res * 10 + (c - '0');
                c = readByte();
            }
            return res;
        }
    }

    public static void main(String[] args) throws IOException {
        FastReader reader = new FastReader();
        String outputPath = System.getenv("OUTPUT_PATH");
        BufferedWriter bufferedWriter = (outputPath != null)
                ? new BufferedWriter(new FileWriter(outputPath))
                : new BufferedWriter(new OutputStreamWriter(System.out));

        int t = reader.nextInt();

        for (int tItr = 0; tItr < t; tItr++) {
            int n = reader.nextInt();
            int m = reader.nextInt();

            int[][] minEdge = new int[n + 1][n + 1];
            for (int i = 1; i <= n; i++) {
                Arrays.fill(minEdge[i], Integer.MAX_VALUE);
            }

            for (int i = 0; i < m; i++) {
                int u = reader.nextInt();
                int v = reader.nextInt();
                int w = reader.nextInt();
                if (w < minEdge[u][v]) {
                    minEdge[u][v] = w;
                    minEdge[v][u] = w;
                }
            }

            List<List<Integer>> edges = new ArrayList<>();
            for (int u = 1; u <= n; u++) {
                for (int v = u + 1; v <= n; v++) {
                    if (minEdge[u][v] != Integer.MAX_VALUE) {
                        edges.add(Arrays.asList(u, v, minEdge[u][v]));
                    }
                }
            }

            int s = reader.nextInt();

            List<Integer> result = Result.shortestReach(n, edges, s);

            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < result.size(); i++) {
                if (i > 0) sb.append(" ");
                sb.append(result.get(i));
            }
            sb.append("\n");
            bufferedWriter.write(sb.toString());
        }

        bufferedWriter.flush();
        bufferedWriter.close();
    }
}