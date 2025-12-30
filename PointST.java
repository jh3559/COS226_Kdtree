import edu.princeton.cs.algs4.Point2D;
import edu.princeton.cs.algs4.Queue;
import edu.princeton.cs.algs4.RectHV;
import edu.princeton.cs.algs4.RedBlackBST;
import edu.princeton.cs.algs4.StdOut;

public class PointST<Value> {

    // RedBlackBST that stores all points
    private RedBlackBST<Point2D, Value> table;

    // construct an empty symbol table of points
    public PointST() {
        table = new RedBlackBST<Point2D, Value>();
    }

    // check if argument is null
    private void argumentcheck(Object input) {
        if (input == null) throw new IllegalArgumentException("argument is null");
    }

    // is the symbol table empty?
    public boolean isEmpty() {
        return size() == 0;
    }

    // number of points
    public int size() {
        return table.size();
    }

    // associate the value val with point p
    public void put(Point2D p, Value val) {
        argumentcheck(p);
        argumentcheck(val);
        table.put(p, val);
    }

    // value associated with point p
    public Value get(Point2D p) {
        argumentcheck(p);
        return table.get(p);
    }

    // does the symbol table contain point p?
    public boolean contains(Point2D p) {
        argumentcheck(p);
        return table.contains(p);
    }

    // all points in the symbol table
    public Iterable<Point2D> points() {
        return table.keys();
    }

    // all points that are inside the rectangle (or on the boundary)
    public Iterable<Point2D> range(RectHV rect) {
        argumentcheck(rect);
        Queue<Point2D> result = new Queue<>();
        for (Point2D pt : table.keys()) {   // iterate through the table
            if (rect.contains(pt)) result.enqueue(pt);
        }
        return result;
    }

    // a nearest neighbor of point p; null if the symbol table is empty
    public Point2D nearest(Point2D p) {
        argumentcheck(p);
        Point2D result = null;
        double mindistsq = Double.POSITIVE_INFINITY;
        for (Point2D pt : table.keys()) {   // iterate through the table
            double dist = pt.distanceSquaredTo(p);
            if (dist < mindistsq) {
                mindistsq = dist;
                result = pt;
            }
        }
        return result;
    }

    // unit testing (required)
    public static void main(String[] args) {
        PointST<Integer> test = new PointST<>();
        for (int i = 0; i < 10; i++) {
            Point2D testp = new Point2D(i, i);
            test.put(testp, 0);
        }
        Point2D test1 = new Point2D(10, 10);
        test.put(test1, 10);
        StdOut.println("Test 1: contains()---should print true");
        StdOut.println("Test 1: contains()---      prints " + test.contains(test1));
        StdOut.println("Test 2: get()---should print 10");
        StdOut.println("Test 2: get()---      prints " + test.get(test1));
        StdOut.println("Test 3: isEmpty()---should print false");
        StdOut.println("Test 3: isEmpty()---      prints " + test.isEmpty());
        StdOut.println("Test 4: size()---should print 11");
        StdOut.println("Test 4: size()---      prints " + test.size());
        Point2D test5 = new Point2D(-1, -1);
        StdOut.println("Test 5: nearest()---should print (0.0, 0.0)");
        StdOut.println("Test 5: nearest()---      prints " + test.nearest(test5));
        StdOut.println("Test 6: points()---should print 11 points");
        StdOut.println("Test 6: prints");
        for (Point2D pt : test.points()) {
            StdOut.println(pt);
        }
        StdOut.println("Test 7: range()---should print first 6 points");
        StdOut.println("Test 7: prints");
        RectHV test7 = new RectHV(-1, -1, 5.5, 5.5);
        for (Point2D pt : test.range(test7)) {
            StdOut.println(pt);
        }
    }

}
