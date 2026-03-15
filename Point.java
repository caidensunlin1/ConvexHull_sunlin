package Bridges;

//From Bridges. 
// Modified by Chuck Cusack in June 2024 (Added the compareTo method).
public class Point implements Comparable<Point> {
	double x, y;
	String name;

	Point(double xx, double yy) {
		this.x = xx;
		this.y = yy;
		name = "";
	}

	Point(double xx, double yy, String l) {
		this.x = xx;
		this.y = yy;
		this.name = l;
	}

	public Point() {

	}
	String getName() {
		return name;
	}

	double getX() {
		return x;
	}

	double getY() {
		return y;
	}

	@Override
	public int compareTo(Point other) {
		if (x != other.x)
			return (other.x-x)<0?1:-1;
		else {
			double diff = other.y-y;
			if (Math.abs(diff)<=Double.MIN_VALUE) {
				return 0;
			} else {
				return (other.y-y)<0?1:-1;
			}
		}
	}
	
	@Override 
	public String toString() {
		return x+","+y;
	}
}
