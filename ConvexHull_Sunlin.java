package Bridges;


import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

//From Bridges. Caiden Sunlin. 

// TODO Finish the implementation below where all of the other TODO comments are.
// You should not have to change any of the code in the first 50 or so lines.

public class ConvexHull_Sunlin {
	static int numQueriedPts = 0;
	private List<Point> cvPoints = new ArrayList<>(); // input points in 2D
	private List<Line> cvLines = new ArrayList<>(); // line segments making up the hull
	private float[] bbox = null;

	ConvexHull_Sunlin(List<Point> points) {
		bbox = new float[4];
		bbox[0] = bbox[1] = Float.MAX_VALUE;
		bbox[2] = bbox[3] = -Float.MAX_VALUE;
		for (Point p : points) {
			addPoint(p);
		}
	}

	public List<Point> getCVPoints() {
		return cvPoints;
	}

	public List<Line> getCVLineSegments() {
		return cvLines;
	}

	public void addPoint(Point p) {
		cvPoints.add(p);
		// update the bounding box
		bbox[0] = (p.x < bbox[0]) ? (float) p.x : bbox[0];
		bbox[1] = (p.y < bbox[1]) ? (float) p.y : bbox[1];
		bbox[2] = (p.x > bbox[2]) ? (float) p.x : bbox[2];
		bbox[3] = (p.y > bbox[3]) ? (float) p.y : bbox[3];
	}

	public void removeAllPoints() {
		cvPoints.clear();
	}

	public float[] getBoundingBox() {
		return bbox;
	}

	public void removeConvHull() {
		cvLines.clear();
	}

	// -----------------------------------------------------------------------------
	// The helper algorithms.

	/**
	 * Determines whether or not every point in the list points is on the same side
	 * of the line that goes through points pt1 and pt2. Will return false if
	 * pt1==pt2 or there are points on both sides of the line that goes through the
	 * 2 points.
	 * 
	 * @param pt1    The first point on the line segment
	 * @param pt2    The second point on the line segment
	 * @param points The list of points to check against
	 * @return true iff pt1!=pt2 and every point in the list points is on the same
	 *         side of the line that goes through points pt1 and pt2.
	 */
	public boolean isBoundaryLine(Point pt1, Point pt2, List<Point> points) {
		if (pt1.equals(pt2)) {
	    	return false; // Degenerate line
		}

		int side = 0; 
		final double EPSILON = 1e-9; 

		for (Point p : points) {
	    	double value = evalLine(pt1, pt2, p);

	    	if (Math.abs(value) < EPSILON) {
	        	// Point is collinear, continue checking
	        	continue;
	    	} else if (value > 0) {
	        	if (side == 0) {
	            	side = 1; // Initialize side
	        	} 
	        	else if (side != 1) {
	            	return false; 
	        	}
	    	} else { // value < 0, point is on the other side
	        	if (side == 0) {
	            	side = -1; // Initialize side
	        	} 
	        	else if (side != -1) {
	            	return false; 
	        	}
	    	}
		}


		return true; // All points are on the same side or collinear
	}



	
	private double evalLine(Point p1, Point p2, Point p3) {
		double a = p2.y-p1.y;
		double b = p1.x-p2.x;
		double c = -p1.x*p2.y+p1.y*p2.x;
		return p3.x*a +(p3.y)*b + c;
	}
	
	/**
	 * Return the subset of points that lie to the left of the vector (pt1,pt2)
	 * 
	 * @param pt1    The first point on the line segment
	 * @param pt2    The second point on the line segment
	 * @param points The list of points to check against
	 * @return A subset of points that are on the left of the vector (pt1,pt2)
	 */
	public List<Point> getPointsToLeft(Point pt1, Point pt2, List<Point> points) {
		// TODO Implement this helper method that adds to left the points to the
		// left of the line segment.
		//
		// See page 197 of Levitin's Introduction to the Design and Analysis of
		// Algorithms for a discussion of how to implement this algorithm.
		
		List<Point> left = new ArrayList<Point>();
		for (Point p: points) {
			if( !(p.equals(pt1)) && !(p.equals(pt2))) {
				double val = evalLine(pt1,pt2,p);
				if(val <0) {
					left.add(p);
				}
			}
		}
		return left;
	}

	/**
	 * Return the point that is furthest away from the line segment (pt1,pt2)
	 * 
	 * @param pt1    The first point on the line segment
	 * @param pt2    The second point on the line segment
	 * @param points The list of points to check against
	 * @return the point that is furthest away from the line segment (pt1,pt2)
	 */
	public Point getFurthestAway(Point pt1, Point pt2, List<Point> points) {

		// TODO Implement this helper method that returns the point that is furthest
		// from the line segment. Should use similar code to getPointsToLeft.
		// but don't forget to take into account that the caclulation you do might
		// be negative!
		//
		// See page 197 of Levitin's Introduction to the Design and Analysis of
		// Algorithms for a discussion of how to implement this algorithm.
		
		double maxDistance = Double.NEGATIVE_INFINITY;
		Point maxPoint = null;
		
		double a = pt2.y-pt1.y;
		double b = pt1.x-pt2.x;
		double c = -pt1.x*pt2.y+pt1.y*pt2.x;
		
		for(Point p: points) {
			double distance = Math.abs(a*p.x +b*p.y +c) / Math.sqrt(a*a+b*b);
			
			if(distance >maxDistance) {
				maxDistance = distance;
				maxPoint = p;
			}
		}
		
		return maxPoint; // So it compiles. TODO: replace with sensible code.
	}

	// -----------------------------------------------------------------------------
	// The main algorithms.

	/**
	 * Given the set of points in cvPoints, determine the convex hull of the points
	 * using a brute force algorithm.
	 * 
	 * @return The line segments in the convex hull.
	 */
	public List<Line> getConvexHullBruteForce() {
		cvLines.clear(); // Start fresh.

		// Iterate over all pairs of points.
		for (int i = 0; i < cvPoints.size(); i++) {
	    	for (int j = i + 1; j < cvPoints.size(); j++) {
	        	Point pt1 = cvPoints.get(i);
	        	Point pt2 = cvPoints.get(j);


	        	// Check if the line is a boundary line.
	        	if (isBoundaryLine(pt1, pt2, cvPoints)) {
	            	Line line = new Line(pt1, pt2);


	            	// Add the line if it's not already in the list.
	            	if (!cvLines.contains(line)) {
	                	cvLines.add(line);
	            	}
	        	}
	    	}
		}

		return cvLines;
	}


	/**
	 * Given the set of points in cvPoints, determine the convex hull of the points
	 * using a divide-and-conquer algorithm.
	 * 
	 * 
	 * @return The line segments in the convex hull.
	 */
	public List<Line> getConvexHullDivideAndConquer() {
		cvLines.clear(); // start fresh.

		// TODO Implement the divide and conquer algorithm
		// This part needs to:
		// 1) Sort the points according to the description in the book
		// (Hint: The Point class implements compareTo so a call to
		// Collections.sort should get the job done).
		Collections.sort(cvPoints);
		
		// 2) Determine the extreme left and right points p1 and pn.
		Point pl = cvPoints.get(0);
		Point pn = cvPoints.get(cvPoints.size()-1);
		
		// 3) Determine the points in the upper and lower parts based on the dividing
		// line (p1,pn)
		List<Point> upper = getPointsToLeft(pl,pn,cvPoints);
		List<Point> lower = getPointsToLeft(pn,pl,cvPoints);
		
		
		// 4) Call quickHull on the two halves. Note that the order of the two points
		// passed to quickHull matters!
		
		List<Point> upperHull = quickHull(pl,pn,upper);
		List<Point> lowerHull = quickHull(pn,pl,lower);
		
		// 5) Assemble the lines based on the points returned by the two calls to
		// quickHull and place them in cvLines.
		for(int i = 0; i <upperHull.size()-1; i++) {
			Line currentLine = new Line(upperHull.get(i),upperHull.get(i+1));
			cvLines.add(currentLine);
		}
		
		for(int i = 0; i <lowerHull.size()-1; i++) {
			Line currentLine = new Line(lowerHull.get(i),lowerHull.get(i+1));
			cvLines.add(currentLine);
		}
		
		return cvLines;
	}

	/**
	 * Compute the points of the convex hull of this half (or part) of the convex
	 * hull. It is assumed points are all to the left of the line segment (pt1,pt2).
	 * The convex hull of this then will clearly include the line segment (pt2,pt1).
	 * The rest of the hull will be (pt1,pta), (pta,ptb), ...(pty,ptz),(ptz,pt2). In
	 * this case, the method should return (pt1,pta,ptb,...pty,ptz,pt2), in that
	 * order.
	 * 
	 * If you find it makes more sense, you can change this method and calls to it
	 * so it returns the line segments instead.
	 * 
	 * @param pt1    The first point on the line segment
	 * @param pt2    The second point on the line segment
	 * @param points The list of points to the left of the segment
	 * @return The points in the convex hull from pt1 to pt2 in order.
	 */
	public List<Point> quickHull(Point pt1, Point pt2, List<Point> points) {

		// TODO: Implement the recursive part of the quickHull algorithm.
		// See pages 195-197 of Levitin's Introduction to the Design and Analysis
		// of Algorithms for a discussion of how to implement this algorithm.
		// Don't forget the base case!
		// This method is surprisingly straightforward to implement. Don't
		// over think it.
		if(points.isEmpty()) {
			List<Point> hull = new ArrayList<>();
			hull.add(pt1);
			hull.add(pt2);
			return hull;
		}

		Point maxPoint = getFurthestAway(pt1,pt2,points);
		
		List<Point> leftOfPt1 = getPointsToLeft(pt1,maxPoint,points);
		List<Point> leftofPt2 = getPointsToLeft(maxPoint,pt2,points);
		
		List<Point> hull1 = quickHull(pt1,maxPoint,leftOfPt1);
		List<Point> hull2 = quickHull(maxPoint,pt2,leftofPt2);
		
		hull1.remove(hull1.size()-1);
		hull1.addAll(hull2);
		
		return hull1; 
	}
};