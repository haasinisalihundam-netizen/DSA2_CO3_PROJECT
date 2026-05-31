import java.util.*;

/**
 * Bangalore Metro Phase‑3 Expansion
 * ---------------------------------
 * Vertices: M=0, K=1, W=2, S=3, E=4, Y=5, H=6
 * Candidate edges (weight, u, v):
 *   (8,0,1), (12,0,2), (10,0,3), (7,0,4), (9,0,5), (11,0,6),
 *   (5,1,2), (6,2,3), (4,3,4), (8,4,5), (9,5,6), (14,6,1)
 */
public class MetroPhase3 {

    // --------------------------------------------------------------
    // Part (a) – Kruskal with union‑find evolution (no optimisations)
    // --------------------------------------------------------------
    static class UnionFindSimple {
        int[] parent;
        UnionFindSimple(int n) {
            parent = new int[n];
            for (int i = 0; i < n; i++) parent[i] = i;
        }
        int find(int x) {
            while (parent[x] != x) x = parent[x];
            return x;
        }
        boolean union(int x, int y) {
            int rx = find(x), ry = find(y);
            if (rx == ry) return false;
            parent[rx] = ry;   // no union by rank
            return true;
        }
        void printParent() {
            System.out.print("    parent[] = ");
            System.out.println(Arrays.toString(parent));
        }
    }

    static void partA() {
        System.out.println("\n=== PART (a) : Kruskal's Algorithm (evolution) ===");
        int[][] edges = {
            {8,0,1}, {12,0,2}, {10,0,3}, {7,0,4}, {9,0,5}, {11,0,6},
            {5,1,2}, {6,2,3}, {4,3,4}, {8,4,5}, {9,5,6}, {14,6,1}
        };
        Arrays.sort(edges, Comparator.comparingInt(e -> e[0]));

        System.out.println("Sorted edges (weight, u, v):");
        for (int[] e : edges) {
            System.out.printf("  (%2d, %d, %d)\n", e[0], e[1], e[2]);
        }

        UnionFindSimple uf = new UnionFindSimple(7);
        List<int[]> mst = new ArrayList<>();
        int totalCost = 0;

        System.out.println("\nProcessing each edge:");
        int step = 1;
        for (int[] e : edges) {
            int w = e[0], u = e[1], v = e[2];
            boolean accepted = uf.union(u, v);
            String action = accepted ? "ACCEPT" : "REJECT";
            System.out.printf("Step %2d: edge (%2d,%d,%d) -> %s\n", step++, w, u, v, action);
            uf.printParent();
            if (accepted) {
                mst.add(e);
                totalCost += w;
            }
        }

        System.out.println("\nMinimum Spanning Tree edges (weight, u, v):");
        for (int[] e : mst) {
            System.out.printf("  (%2d, %d, %d)\n", e[0], e[1], e[2]);
        }
        System.out.println("Total construction cost = " + totalCost + " ₹-crore");
    }

    // --------------------------------------------------------------
    // Part (b) – Complexity analysis & pointer‑hop count (naive)
    // --------------------------------------------------------------
    static class UnionFindNaive {
        int[] parent;
        int hopCount;   // counts total pointer traversals in find()
        UnionFindNaive(int n) {
            parent = new int[n];
            for (int i = 0; i < n; i++) parent[i] = i;
            hopCount = 0;
        }
        int find(int x) {
            int hops = 0;
            while (parent[x] != x) {
                x = parent[x];
                hops++;
            }
            hopCount += hops;
            return x;
        }
        boolean union(int x, int y) {
            int rx = find(x), ry = find(y);
            if (rx == ry) return false;
            parent[rx] = ry;   // arbitrary linking
            return true;
        }
    }

    static void partB() {
        System.out.println("\n=== PART (b) : Complexity Analysis ===");
        System.out.println("Naive union‑find (no union‑by‑rank, no path compression):");
        System.out.println("  - Each find() can take O(n) time in worst case.");
        System.out.println("  - Kruskal performs 2m find operations (m = number of edges).");
        System.out.println("  - Therefore worst‑case time complexity = O(m * n).");
        System.out.println("  - For n = 7, m = 12, worst‑case finds: 2*12 = 24, each up to 6 hops.");
        System.out.println("  - Upper bound on pointer‑hops = 24 * 6 = 144.");

        // Simulate exact pointer hops for this specific graph
        int[][] edges = {
            {4,3,4}, {5,1,2}, {6,2,3}, {7,0,4},
            {8,0,1}, {8,4,5}, {9,0,5}, {9,5,6},
            {10,0,3}, {11,0,6}, {12,0,2}, {14,6,1}
        }; // already sorted correctly

        UnionFindNaive uf = new UnionFindNaive(7);
        for (int[] e : edges) {
            uf.union(e[1], e[2]);
        }
        System.out.println("\nActual total pointer‑hops for the naive version on this graph: " + uf.hopCount);

        System.out.println("\nOptimised union‑find (union‑by‑rank + path compression):");
        System.out.println("  - find() becomes nearly O(α(n)), where α(n) is the inverse Ackermann function.");
        System.out.println("  - Total complexity for Kruskal = O(m α(n)), practically linear.");
        System.out.println("  - For n = 7, α(7) ≤ 4, so at most ~ 24*4 = 96 pointer moves, but usually far fewer.");
        System.out.println("  - The optimised version avoids tall trees and repeated traversals.");
    }

    // --------------------------------------------------------------
    // Part (c) – Redundancy mandate: two edge‑disjoint M↔W paths
    // --------------------------------------------------------------
    static class Edge {
        int u, v, w;
        Edge(int u, int v, int w) { this.u = u; this.v = v; this.w = w; }
    }

    // Build adjacency list from MST edges (list of int[] {w,u,v})
    static List<Integer>[] buildTree(List<int[]> mstEdges, int n) {
        List<Integer>[] tree = new ArrayList[n];
        for (int i = 0; i < n; i++) tree[i] = new ArrayList<>();
        for (int[] e : mstEdges) {
            int u = e[1], v = e[2];
            tree[u].add(v);
            tree[v].add(u);
        }
        return tree;
    }

    // Find the unique simple path from u to v in a tree (BFS)
    static List<Integer> getPath(List<Integer>[] tree, int u, int v) {
        int n = tree.length;
        int[] parent = new int[n];
        Arrays.fill(parent, -1);
        Queue<Integer> q = new LinkedList<>();
        q.add(u);
        parent[u] = u;
        while (!q.isEmpty()) {
            int cur = q.poll();
            if (cur == v) break;
            for (int nb : tree[cur]) {
                if (parent[nb] == -1) {
                    parent[nb] = cur;
                    q.add(nb);
                }
            }
        }
        LinkedList<Integer> path = new LinkedList<>();
        for (int x = v; x != u; x = parent[x]) {
            path.addFirst(x);
        }
        path.addFirst(u);
        return path;
    }

    // Check whether the tree path between u and v contains both M(0) and W(2)
    static boolean pathContainsMAndW(List<Integer> path) {
        return path.contains(0) && path.contains(2);
    }

    // Given a tree and an extra edge (x,y), print the two edge‑disjoint M‑W paths
    static void printTwoDisjointPaths(List<Integer>[] tree, int x, int y, int extraCost) {
        // The unique tree path between x and y
        List<Integer> treePathXY = getPath(tree, x, y);
        // The cycle: treePathXY + the extra edge (y,x)
        // We need the two arcs of this cycle that connect M and W.
        // Build the full cycle order starting at x, following treePathXY, then back to x.
        List<Integer> cycle = new ArrayList<>(treePathXY);
        // cycle now goes x -> ... -> y. To close, add x at the end (but we'll treat it as cyclic)
        // Actually we can just work with the two segments between M and W.
        // Locate M and W in the cycle.
        int idxM = cycle.indexOf(0);
        int idxW = cycle.indexOf(2);
        // Ensure M appears before W for clarity
        boolean swapped = false;
        if (idxM > idxW) {
            int tmp = idxM; idxM = idxW; idxW = tmp;
            swapped = true;
        }
        // Arc1: from M to W following the cycle order (forward)
        List<Integer> arc1 = new ArrayList<>(cycle.subList(idxM, idxW+1));
        // Arc2: the other way around: from M backwards (or from W forward wrapping around)
        List<Integer> arc2 = new ArrayList<>();
        // Walk backwards from M to the start, then from the end to W
        for (int i = idxM; i >= 0; i--) arc2.add(cycle.get(i));
        for (int i = cycle.size()-1; i > idxW; i--) arc2.add(cycle.get(i));
        // Now arc2 goes M -> ... -> W via the other side.
        // If we swapped M and W earlier, arc1 and arc2 are correct but need to ensure order.
        if (swapped) {
            // Swap arc1 and arc2 so that both start with M and end with W? No, they already do.
            // Actually if idxM > idxW, the cycle list has M after W, so our arc1 (subList) becomes
            // from W to M (wrong direction). We handled by swapping indices. So it's fine.
        }
        // Ensure arc2 also starts with M and ends with W
        if (arc2.get(0) != 0) Collections.reverse(arc2);
        if (arc2.get(arc2.size()-1) != 2) Collections.reverse(arc2);

        System.out.println("\nAfter adding edge (" + x + "," + y + ") with cost " + extraCost + " ₹-crore,");
        System.out.println("the two edge‑disjoint paths between M(0) and W(2) are:");
        System.out.println("  Path 1 (original tree path): " + arc1);
        System.out.println("  Path 2 (through new edge):   " + arc2);
        System.out.println("(These two paths share no edges because they are the two arcs of the unique cycle.)");
    }

    static void partC() {
        System.out.println("\n=== PART (c) : Redundancy Mandate ===");
        // Re‑run Kruskal to get MST edges (using optimised union‑find for clarity)
        int[][] edges = {
            {8,0,1}, {12,0,2}, {10,0,3}, {7,0,4}, {9,0,5}, {11,0,6},
            {5,1,2}, {6,2,3}, {4,3,4}, {8,4,5}, {9,5,6}, {14,6,1}
        };
        Arrays.sort(edges, Comparator.comparingInt(e -> e[0]));
        int n = 7;
        int[] parent = new int[n];
        int[] rank = new int[n];
        for (int i = 0; i < n; i++) parent[i] = i;
        // find with path compression
        java.util.function.IntUnaryOperator find = new java.util.function.IntUnaryOperator() {
            @Override
            public int applyAsInt(int x) {
                if (parent[x] != x) parent[x] = this.applyAsInt(parent[x]);
                return parent[x];
            }
        };
        List<int[]> mstEdges = new ArrayList<>();
        for (int[] e : edges) {
            int u = e[1], v = e[2];
            int ru = find.applyAsInt(u);
            int rv = find.applyAsInt(v);
            if (ru != rv) {
                mstEdges.add(e);
                if (rank[ru] < rank[rv]) parent[ru] = rv;
                else if (rank[ru] > rank[rv]) parent[rv] = ru;
                else { parent[rv] = ru; rank[ru]++; }
            }
        }

        // Build tree from MST
        List<Integer>[] tree = buildTree(mstEdges, n);

        // Check uniqueness of M‑W path
        List<Integer> mwPath = getPath(tree, 0, 2);
        System.out.println("MST contains only one path between M(0) and W(2): " + mwPath);
        System.out.println("Thus it does NOT satisfy the 2 edge‑disjoint paths mandate.");

        // Find all candidate edges not in MST
        Set<String> mstSet = new HashSet<>();
        for (int[] e : mstEdges) {
            int u = e[1], v = e[2];
            mstSet.add(u + "," + v);
            mstSet.add(v + "," + u);
        }

        List<Edge> candidates = Arrays.asList(
            new Edge(0,1,8), new Edge(0,2,12), new Edge(0,3,10), new Edge(0,4,7), new Edge(0,5,9), new Edge(0,6,11),
            new Edge(1,2,5), new Edge(2,3,6), new Edge(3,4,4), new Edge(4,5,8), new Edge(5,6,9), new Edge(6,1,14)
        );

        List<Edge> feasible = new ArrayList<>();
        for (Edge e : candidates) {
            String key = e.u + "," + e.v;
            if (mstSet.contains(key)) continue; // skip edges already in MST
            // Check if the tree path between e.u and e.v contains both M and W
            List<Integer> path = getPath(tree, e.u, e.v);
            if (pathContainsMAndW(path)) {
                feasible.add(e);
            }
        }

        if (feasible.isEmpty()) {
            System.out.println("No single edge can create two edge‑disjoint M‑W paths.");
            return;
        }

        // Choose cheapest feasible edge
        feasible.sort(Comparator.comparingInt(e -> e.w));
        Edge best = feasible.get(0);
        System.out.println("\nMinimum cost augmentation: add edge (" + best.u + "," + best.v + ") with cost " + best.w + " ₹-crore.");
        System.out.println("Alternative candidate edges that also satisfy the mandate (with their costs):");
        for (Edge e : feasible) {
            if (e == best) continue;
            System.out.println("  (" + e.u + "," + e.v + ") cost = " + e.w);
        }
        System.out.println("The chosen edge is minimal because all other feasible edges have equal or higher cost.");

        // Show the two edge‑disjoint paths after adding this edge
        printTwoDisjointPaths(tree, best.u, best.v, best.w);
    }

    public static void main(String[] args) {
        partA();
        partB();
        partC();
    }
}