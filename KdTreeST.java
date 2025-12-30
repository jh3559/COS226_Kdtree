import edu.princeton.cs.algs4.Point2D;
import edu.princeton.cs.algs4.Queue;
import edu.princeton.cs.algs4.RectHV;
import edu.princeton.cs.algs4.StdOut;

public class KdTreeST<Value> {
    // number of point-value pairs
    private int size;
    // starting point
    private Node root;

    // construct an empty symbol table of points
    public KdTreeST() {
    }

    private class Node {
        private Point2D p;     // the point
        private Value val;     // the symbol table maps the point to this value
        private RectHV rect;   // the axis-aligned rectangle corresponding to this node
        private Node left;     // the left/bottom subtree
        private Node right;    // the right/top subtree
    }

    // helper method that checks if argument is null
    private static void argumentcheck(Object input) {
        if (input == null) throw new IllegalArgumentException("argument is null");
    }

    // is the symbol table empty?
    public boolean isEmpty() {
        return size == 0;
    }

    // number of points
    public int size() {
        return size;
    }

    // associate the value val with point p
    public void put(Point2D p, Value val) {
        argumentcheck(p);
        argumentcheck(val);

        // create new node based on given parameters
        Node addition = new Node();
        addition.p = p;
        addition.val = val;
        addition.rect =
                new RectHV(Double.NEGATIVE_INFINITY, Double.NEGATIVE_INFINITY,
                           Double.POSITIVE_INFINITY, Double.POSITIVE_INFINITY);

        // corner case, initialize root if empty
        if (isEmpty()) {
            size = 1;
            root = addition;
        }
        else {
            put(root, addition, false);
        }
    }

    // helper method that achieves insertion by recursion through the BST
    private Node put(Node n, Node addition, boolean vertical) {

        // two base cases
        if (n == null) {
            size++;         // if reaching the end, add and increment size
            return addition;
        }

        // if already present, shadow old node with new value
        if (addition.p.equals(n.p)) {
            n.val = addition.val;
            return n;
        }

        double comp;    // declaring local variables for referential purpose
        RectHV r = addition.rect;

        if (vertical) {   // for odd levels, compare y-coordinates
            comp = addition.p.y() - n.p.y();
            if (comp < 0) {
                // update upper bound
                addition.rect = new RectHV(r.xmin(), r.ymin(), r.xmax(), n.p.y());
                n.left = put(n.left, addition, false); // cover old node with new
            }
            else {
                // update lower bound
                addition.rect = new RectHV(r.xmin(), n.p.y(), r.xmax(), r.ymax());
                n.right = put(n.right, addition, false); // cover old node with new
            }
        }
        else {  // for even levels, compare x-coordinates
            comp = addition.p.x() - n.p.x();
            if (comp < 0) {
                // update right bound
                addition.rect = new RectHV(r.xmin(), r.ymin(), n.p.x(), r.ymax());
                n.left = put(n.left, addition, true); // cover old node with new
            }
            else {
                // update left bound
                addition.rect = new RectHV(n.p.x(), r.ymin(), r.xmax(), r.ymax());
                n.right = put(n.right, addition, true); // cover old node with new
            }
        }

        // for present nodes, return itself to "replace" itself
        return n;
    }

    // value associated with point p
    public Value get(Point2D p) {
        argumentcheck(p);
        Node current = root;
        int depth = 0;  // keep track of whether x or y
        while (current != null) { // proceed until reaching end
            if (current.p.equals(p)) return current.val; // successful search

            double comp;
            if (depth % 2 == 1) comp = p.y() - current.p.y();
            else comp = p.x() - current.p.x();

            if (comp < 0) current = current.left;
            else current = current.right; // go to the right if coordinates equal
            depth++;
        }
        return null; // search miss returns null
    }

    // does the symbol table contain point p?
    public boolean contains(Point2D p) {
        argumentcheck(p);
        return get(p) != null;
    }

    // all points in the symbol table
    public Iterable<Point2D> points() {
        Queue<Node> queue = new Queue<>();  // processing
        Queue<Point2D> result = new Queue<>();  // final result
        queue.enqueue(root);
        while (!queue.isEmpty()) {
            // report first in line if not null
            Node x = queue.dequeue();
            if (x == null) continue;
            result.enqueue(x.p);

            // add its children to processing queue to ensure level order
            queue.enqueue(x.left);
            queue.enqueue(x.right);
        }
        return result;
    }

    // all points that are inside the rectangle (or on the boundary)
    public Iterable<Point2D> range(RectHV rect) {
        argumentcheck(rect);
        Queue<Point2D> result = new Queue<>();
        range(root, rect, result);
        return result;
    }

    // helper method that handles recursion for range
    private void range(Node n, RectHV rect, Queue<Point2D> storage) {
        if (n == null) return;  //  base case
        if (rect.intersects(n.rect)) {  // if no possible point is contained, skip
            Point2D currentp = n.p;
            if (rect.contains(currentp)) storage.enqueue(currentp); // check if add
            range(n.left, rect, storage);
            range(n.right, rect, storage);
        }
    }

    // a nearest neighbor of point p; null if the symbol table is empty
    public Point2D nearest(Point2D p) {
        argumentcheck(p);
        if (isEmpty()) return null; // corner case when empty
        return recursion(root, p, root.p, false);
    }

    // helper method that finds the nearest neighbor using recursion
    private Point2D recursion(Node n, Point2D p, Point2D champ, boolean vertical) {
        if (n == null) return champ; // base case, nothing changes if null

        double champdistsq = champ.distanceSquaredTo(p); // current mean distance

        // if the rectangle doesn't contain any closer point, prune and do not recurse
        if (champdistsq <= n.rect.distanceSquaredTo(p)) return champ;

        // update champion if current node is closer
        if (n.p.distanceSquaredTo(p) < champdistsq) champ = n.p;

        // recursively call its children
        if (vertical) {
            if (p.y() < n.p.y()) {
                champ = recursion(n.left, p, champ, false);
                champ = recursion(n.right, p, champ, false);
            }
            else {
                champ = recursion(n.right, p, champ, false);
                champ = recursion(n.left, p, champ, false);
            }
        }
        else {
            if (p.x() < n.p.x()) {
                champ = recursion(n.left, p, champ, true);
                champ = recursion(n.right, p, champ, true);
            }
            else {
                champ = recursion(n.right, p, champ, true);
                champ = recursion(n.left, p, champ, true);
            }
        }

        // after going through everything, return the champion back
        return champ;
    }

    // unit testing (required)
    public static void main(String[] args) {
        KdTreeST<Integer> test = new KdTreeST<>();

        Point2D p3 = new Point2D(3, 3);
        test.put(p3, 3);

        Point2D p1 = new Point2D(1, 1);
        test.put(p1, 1);

        Point2D p5 = new Point2D(5, 5);
        test.put(p5, 5);

        Point2D p4 = new Point2D(4, 4);
        test.put(p4, 4);

        Point2D p2 = new Point2D(2, 2);
        test.put(p2, 2);

        StdOut.println("Test 1: get()---should print 5");
        StdOut.println("Test 1: get()---      prints " + test.get(p5));
        StdOut.println("Test 2: contains()---should print true");
        StdOut.println("Test 2: contains()---      prints " + test.contains(p3));
        StdOut.println("Test 3: size()---should print 5");
        StdOut.println("Test 3: size()---      prints " + test.size());
        StdOut.println("Test 4: isEmpty()---should print false");
        StdOut.println("Test 4: isEmpty()---      prints " + test.isEmpty());
        StdOut.println("Test 5: points()---should print 3, 1, 5, 2, 4");
        StdOut.println("Test 5: points()---      prints");
        for (Point2D pt : test.points()) {
            StdOut.println(pt);
        }
        Point2D test6 = new Point2D(0, 0);
        StdOut.println("Test 6: nearest()---should return (1.0, 1.0)");
        StdOut.println("Test 6: nearest()---      returns " + test.nearest(test6));
        RectHV test7 = new RectHV(0, 0, 2, 2);
        StdOut.println("Test 7: range()---should return (1.0, 1.0), (2.0, 2.0)");
        StdOut.println("Test 7: range()---      returns ");
        for (Point2D pt : test.range(test7)) {
            StdOut.println(pt);
        }
    }
}
