import java.util.*;
import java.io.*;

class Main {
    static final int INF = 1000000000;
    static int N, M;
    static int[] eu, ev;
    static int[][] segT, segW;

    static int f(int e, int a) {
        int[] T = segT[e], W = segW[e];
        int best = INF;
        for (int i = 0; i < T.length; i++) {
            if (W[i] == -1) continue;
            int end = (i + 1 < T.length) ? T[i + 1] - 1 : INF;
            int t = Math.max(a, T[i]);
            if (t <= end) best = Math.min(best, t + W[i]);
        }
        return best;
    }

    static int latest(int e, int X) {
        int[] T = segT[e], W = segW[e];
        int res = -1;
        for (int i = 0; i < T.length; i++) {
            if (W[i] == -1) continue;
            int end = (i + 1 < T.length) ? T[i + 1] - 1 : INF;
            int hi = Math.min(end, X - W[i]);
            if (hi >= T[i]) res = Math.max(res, hi);
        }
        return res;
    }

    public static void main(String[] args) throws IOException {
        StreamTokenizer st = new StreamTokenizer(new BufferedReader(new InputStreamReader(System.in)));
        st.nextToken(); N = (int) st.nval;
        st.nextToken(); M = (int) st.nval;
        eu = new int[M];
        ev = new int[M];
        segT = new int[M][];
        segW = new int[M][];
        ArrayList<ArrayList<Integer>> adj = new ArrayList<ArrayList<Integer>>();
        for (int i = 0; i <= N; i++) adj.add(new ArrayList<Integer>());
        for (int i = 0; i < M; i++) {
            st.nextToken(); eu[i] = (int) st.nval;
            st.nextToken(); ev[i] = (int) st.nval;
            st.nextToken(); int init = (int) st.nval;
            st.nextToken(); int K = (int) st.nval;
            segT[i] = new int[K + 1];
            segW[i] = new int[K + 1];
            segT[i][0] = 0;
            segW[i][0] = init;
            for (int j = 1; j <= K; j++) {
                st.nextToken(); segT[i][j] = (int) st.nval;
                st.nextToken(); segW[i][j] = (int) st.nval;
            }
            adj.get(eu[i]).add(i);
            adj.get(ev[i]).add(i);
        }
        st.nextToken(); int S = (int) st.nval;
        st.nextToken(); int D = (int) st.nval;

        if (S == D) {
            System.out.println(0);
            System.out.println(S);
            System.out.println(1);
            return;
        }

        int[] dist = new int[N + 1];
        Arrays.fill(dist, INF);
        boolean[] done = new boolean[N + 1];
        dist[S] = 0;
        for (int it = 0; it < N; it++) {
            int v = -1;
            for (int i = 1; i <= N; i++)
                if (!done[i] && dist[i] < INF && (v == -1 || dist[i] < dist[v])) v = i;
            if (v == -1) break;
            done[v] = true;
            for (int e : adj.get(v)) {
                int u = eu[e] == v ? ev[e] : eu[e];
                int na = f(e, dist[v]);
                if (na < dist[u]) dist[u] = na;
            }
        }
        if (dist[D] >= INF) {
            System.out.println("NO ROUTE");
            return;
        }
        int best = dist[D];

        int[][] L = new int[N + 1][N + 1];
        for (int i = 0; i <= N; i++) Arrays.fill(L[i], -1);
        L[0][D] = best;
        int k = -1;
        for (int rr = 1; rr <= N; rr++) {
            for (int v = 1; v <= N; v++) {
                int val = L[rr - 1][v];
                for (int e : adj.get(v)) {
                    int u = eu[e] == v ? ev[e] : eu[e];
                    int X = L[rr - 1][u];
                    if (X < 0) continue;
                    val = Math.max(val, latest(e, X));
                }
                L[rr][v] = val;
            }
            if (L[rr][S] >= 0) { k = rr; break; }
        }

        ArrayList<Integer> path = new ArrayList<Integer>();
        int cur = S, a = 0, r = k;
        path.add(cur);
        while (cur != D) {
            int bestU = -1, bestNa = INF;
            for (int e : adj.get(cur)) {
                int u = eu[e] == cur ? ev[e] : eu[e];
                int na = f(e, a);
                if (na >= INF) continue;
                if (L[r - 1][u] >= 0 && na <= L[r - 1][u]) {
                    if (bestU == -1 || u < bestU || (u == bestU && na < bestNa)) {
                        bestU = u;
                        bestNa = na;
                    }
                }
            }
            cur = bestU;
            a = bestNa;
            r--;
            path.add(cur);
        }

        StringBuilder sb = new StringBuilder();
        sb.append(best).append("\n");
        for (int i = 0; i < path.size(); i++) {
            if (i > 0) sb.append(" ");
            sb.append(path.get(i));
        }
        sb.append("\n").append(path.size());
        System.out.println(sb);
    }
}