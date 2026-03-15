package Bridges;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

import bridges.base.Circle;
import bridges.base.Polyline;
import bridges.base.SymbolCollection;
import bridges.connect.Bridges;
import bridges.connect.DataSource;
import bridges.data_src_dependent.City;
import bridges.validation.RateLimitException;

//From Bridges.
// Modified by Chuck Cusack, June 2024.
public class ConvexHullDemo_Sunlin {
	private static int assignNumber = 33333; // You can keep this.

	private static String username = "caiden"; // TODO Update to your username
	private static String apiKey = "1269131279385"; // TODO Update to your API Key
	private static Random random = new Random(8675309); // Do not change this.

	public static void main(String[] args) throws RateLimitException, IOException {
		Bridges bridges = new Bridges(assignNumber, username, apiKey);
		bridges.setTitle("Convex Hull of a set of US Cities and Random Data");
		bridges.setDescription("Convex Hull Construction: Brute Force and Divide-and-Conquer");

		// -----------------------------------------------------------------------------
		// -----------------------------------------------------------------------------
		// get US city locations
		DataSource ds = bridges.getDataSource();
		List<Point> cities = getInputPoints(ds);
		
		runAlgorithms(bridges, cities);

		System.out.println("***** Wait! More algorithms need to run. *****\n");
		// -----------------------------------------------------------------------------
		// -----------------------------------------------------------------------------
		// Now try with random data.
		int numPoints = 20000;
		List<Point> points = getRandomPoints(numPoints);
		runAlgorithms(bridges, points);

		System.out.println("***** Wait! More algorithms need to run. *****\n");
		// -----------------------------------------------------------------------------
		// -----------------------------------------------------------------------------
		// Now try with random data.
		numPoints = 80000;
		points = getRandomPoints(numPoints);
		runAlgorithms(bridges, points);

		System.out.println("***** All algorithms finished. You may copy/paste the link now. *****");
		// -----------------------------------------------------------------------------
		// -----------------------------------------------------------------------------
	}

	private static void runAlgorithms(Bridges bridges, List<Point> points) throws IOException, RateLimitException {
		ConvexHull_Sunlin cv = new ConvexHull_Sunlin(points);
		// get bounding box of the city locations
		float[] bbox = cv.getBoundingBox();
		
		System.out.println("Number of points: "+points.size());

		// --------------------------------------------------------
		// run the brute force convex hull algorithm
		Date start = new Date();
		List<Line> cvLines = cv.getConvexHullBruteForce();
		Date end = new Date();
		long time = end.getTime() - start.getTime();
		System.out.println("Brute Force time (s): "+time/1000.0);

		// draw the input points and lines that make up the convex hull
		SymbolCollection cvh = drawConvexHull(cv, cvLines);
		cvh.setViewport(bbox[0], bbox[2], bbox[1], bbox[3]);
		bridges.setDataStructure(cvh);
		bridges.visualize();
		System.out.println("***** Wait! The more algorithms need to run. *****\n");

		// run the divide-and-conquer convex hull algorithm
		// --------------------------------------------------------
		start = new Date();
		List<Line> cvLines2 = cv.getConvexHullDivideAndConquer();
		end = new Date();
		time = end.getTime() - start.getTime();
		System.out.println("Divide-and-Conquer time (s): "+ time/1000.0);
		// draw the input points and lines that make up the convex hull
		SymbolCollection cvh2 = drawConvexHull(cv, cvLines2);
		cvh2.setViewport(bbox[0], bbox[2], bbox[1], bbox[3]);
		bridges.setDataStructure(cvh2);
		bridges.visualize();
		System.out.println("---------------------------------------------");
	}

	private static List<Point> getRandomPoints(int num) {
		List<Point> points = new ArrayList<>(num);
		double xfactor = 809;
		double yfactor = 500;
		for (int i = 0; i < num; i++) {
			double x = random.nextGaussian() * xfactor;
			double y = random.nextGaussian() * yfactor;
			points.add(new Point(x, y));
		}
		return points;
	}

	// gets the US cities data from the server
	static List<Point> getInputPoints(DataSource ds) throws IOException {
		List<Point> points = new ArrayList<>();
		HashMap<String, String> params = new HashMap<String, String>();
		params.put("min_pop", "50000");

		// get US city data
		List<City> cities = ds.getUSCitiesData(params);

		for (int k = 0; k < cities.size(); k++) {
			City c = cities.get(k);
			Point pt = new Point(c.getLongitude() * 10., c.getLatitude() * 10., c.getCity() + "_" + c.getState());

			// Remove Hawaii and Alaska since otherwise the result is goofy looking.
			if (!c.getState().equals("AK") && !c.getState().equals("HI")) {
				points.add(new Point(pt.x * 5, pt.y * 5, c.getCity() + "," + c.getState()));
			}
		}
		return points;
	}

	static SymbolCollection drawConvexHull(ConvexHull_Sunlin cv, List<Line> cvLines) {
		SymbolCollection cvh = new SymbolCollection();

		// draw the cities
		for (Point pt : cv.getCVPoints()) {
			Circle c = new Circle((float) pt.x, (float) pt.y, 8.0F);
			c.setFillColor("green");
			c.setStrokeColor("green");
			cvh.addSymbol(c);
		}

		for (Line line : cvLines) {
			Polyline pl = new Polyline();
			pl.addPoint((float) line.x0, (float) line.y0);
			pl.addPoint((float) line.x1, (float) line.y1);

			if (line.upper_hull) {
				pl.setStrokeColor("orange");
				pl.setStrokeWidth(5);
			} else if (line.lower_hull) {
				pl.setStrokeColor("blue");
				pl.setStrokeWidth(5);
			} else if (line.dividing) {
				pl.setStrokeColor("red");
				pl.setStrokeWidth(3);
			} else if (line.extreme && !(line.upper_hull || line.lower_hull)) {
				pl.setStrokeColor("purple");
				pl.setStrokeWidth(1);
			} else { // brute force method
				pl.setStrokeColor("blue");
				pl.setStrokeWidth(7);
			}
			cvh.addSymbol(pl);
		}
		return cvh;
	}
}