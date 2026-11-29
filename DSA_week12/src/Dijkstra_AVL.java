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

class Result1 {

    /*
     * Complete the 'shortestReach' function below.
     *
     * The function is expected to return an INTEGER_ARRAY.
     * The function accepts following parameters:
     *  1. INTEGER n
     *  2. 2D_INTEGER_ARRAY edges
     *  3. INTEGER s
     */
    static class AVLTree {
        static class Node {
            int u, dist, height;
            Node left, right;

            Node(int u, int dist) {
                this.u = u;
                this.dist = dist;
                this.height = 1;
            }
        }

        private Node root;

        public boolean isEmpty() {
            return root == null;
        }

        private int height(Node n) {
            return (n == null) ? 0 : n.height;
        }

        private int getBalance(Node n) {
            return (n == null) ? 0 : height(n.left) - height(n.right);
        }

        // So sanh theo khoang cach truoc, neu bang nhau thi so sanh theo chi so dinh
        private int compare(int u1, int d1, int u2, int d2) {
            if (d1 != d2) {
                return Integer.compare(d1, d2);
            }
            return Integer.compare(u1, u2);
        }

        private Node rightRotate(Node y) {
            Node x = y.left;
            Node T2 = x.right;

            x.right = y;
            y.left = T2;

            y.height = Math.max(height(y.left), height(y.right)) + 1;
            x.height = Math.max(height(x.left), height(x.right)) + 1;

            return x;
        }

        private Node leftRotate(Node x) {
            Node y = x.right;
            Node T2 = y.left;

            y.left = x;
            x.right = T2;

            x.height = Math.max(height(x.left), height(x.right)) + 1;
            y.height = Math.max(height(y.left), height(y.right)) + 1;

            return y;
        }

        public void insert(int u, int dist) {
            root = insertRec(root, u, dist);
        }

        private Node insertRec(Node node, int u, int dist) {
            if (node == null) {
                return new Node(u, dist);
            }

            int cmp = compare(u, dist, node.u, node.dist);
            if (cmp < 0) {
                node.left = insertRec(node.left, u, dist);
            } else if (cmp > 0) {
                node.right = insertRec(node.right, u, dist);
            } else {
                return node;
            }

            node.height = 1 + Math.max(height(node.left), height(node.right));
            int balance = getBalance(node);

            if (balance > 1 && compare(u, dist, node.left.u, node.left.dist) < 0) {
                return rightRotate(node);
            }
            if (balance < -1 && compare(u, dist, node.right.u, node.right.dist) > 0) {
                return leftRotate(node);
            }
            if (balance > 1 && compare(u, dist, node.left.u, node.left.dist) > 0) {
                node.left = leftRotate(node.left);
                return rightRotate(node);
            }
            if (balance < -1 && compare(u, dist, node.right.u, node.right.dist) < 0) {
                node.right = rightRotate(node.right);
                return leftRotate(node);
            }

            return node;
        }

        public void delete(int u, int dist) {
            root = deleteRec(root, u, dist);
        }

        private Node minValueNode(Node node) {
            Node current = node;
            while (current.left != null) {
                current = current.left;
            }
            return current;
        }

        private Node deleteRec(Node node, int u, int dist) {
            if (node == null) {
                return null;
            }

            int cmp = compare(u, dist, node.u, node.dist);
            if (cmp < 0) {
                node.left = deleteRec(node.left, u, dist);
            } else if (cmp > 0) {
                node.right = deleteRec(node.right, u, dist);
            } else {

                if (node.left == null || node.right == null) {
                    node = (node.left != null) ? node.left : node.right;
                } else {
                    Node temp = minValueNode(node.right);
                    node.u = temp.u;
                    node.dist = temp.dist;
                    node.right = deleteRec(node.right, temp.u, temp.dist);
                }
            }

            if (node == null) {
                return null;
            }

            node.height = 1 + Math.max(height(node.left), height(node.right));
            int balance = getBalance(node);

            if (balance > 1 && getBalance(node.left) >= 0) {
                return rightRotate(node);
            }

            if (balance > 1 && getBalance(node.left) < 0) {
                node.left = leftRotate(node.left);
                return rightRotate(node);
            }

            if (balance < -1 && getBalance(node.right) <= 0) {
                return leftRotate(node);
            }

            if (balance < -1 && getBalance(node.right) > 0) {
                node.right = rightRotate(node.right);
                return leftRotate(node);
            }

            return node;
        }


        public int[] pollMin() {
            if (root == null) return null;
            Node minNode = minValueNode(root);
            int[] res = new int[]{minNode.u, minNode.dist};
            delete(minNode.u, minNode.dist);
            return res;
        }
    }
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
        AVLTree avl = new AVLTree();
        avl.insert(s, 0);
        while (!avl.isEmpty()){
            int[] current = avl.pollMin();
            int u = current[0];
            visited[u] = true;
            for (int[] near : adj.get(u)) {
                int v = near[0];
                int weight = near[1];
                if (!visited[v] && dist[u] + weight < dist[v]) {

                    if (dist[v] != Integer.MAX_VALUE) {
                        avl.delete(v, dist[v]);
                    }
                    dist[v] = dist[u] + weight;
                    avl.insert(v, dist[v]);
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



class Solution1 {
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
