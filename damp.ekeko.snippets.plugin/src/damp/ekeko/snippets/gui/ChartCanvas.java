package damp.ekeko.snippets.gui;

import java.util.ArrayList;
import java.util.List;

import org.eclipse.swt.SWT;
import org.eclipse.swt.events.PaintEvent;
import org.eclipse.swt.events.PaintListener;
import org.eclipse.swt.graphics.Color;
import org.eclipse.swt.graphics.GC;
import org.eclipse.swt.graphics.Point;
import org.eclipse.swt.graphics.Rectangle;
import org.eclipse.swt.widgets.Canvas;
import org.eclipse.swt.widgets.Composite;

/**
 * Line chart of the best F1 and partial score of each generation of the genetic search.
 */
public class ChartCanvas extends Canvas implements PaintListener {

	private static final int MARGIN = 12;
	private static final int MARKER_SIZE = 6;
	private static final int Y_STEPS = 5;

	private final List<Integer> generations = new ArrayList<Integer>();
	private final List<Double> f1Scores = new ArrayList<Double>();
	private final List<Double> partialScores = new ArrayList<Double>();

	public ChartCanvas(Composite parent, int style) {
		super(parent, style | SWT.DOUBLE_BUFFERED);
		addPaintListener(this);
	}

	public void addGeneration(int generation, double f1Score, double partialScore) {
		generations.add(generation);
		f1Scores.add(f1Score);
		partialScores.add(partialScore);
		redraw();
	}

	@Override
	public void paintControl(PaintEvent pe) {
		GC gc = pe.gc;
		Color black = getDisplay().getSystemColor(SWT.COLOR_BLACK);
		Color blue = getDisplay().getSystemColor(SWT.COLOR_BLUE);
		Color red = getDisplay().getSystemColor(SWT.COLOR_RED);

		Rectangle area = getClientArea();
		gc.setBackground(getDisplay().getSystemColor(SWT.COLOR_WHITE));
		gc.fillRectangle(area);
		gc.setForeground(black);
		gc.setAntialias(SWT.ON);

		int textHeight = gc.getFontMetrics().getHeight();
		int legendWidth = gc.textExtent("Partial score").x + 3 * MARKER_SIZE;
		Rectangle plot = new Rectangle(
				area.x + MARGIN + gc.textExtent("0.0").x + MARGIN / 2,
				area.y + MARGIN,
				0,
				area.height - 3 * MARGIN - 2 * textHeight);
		plot.width = area.width - plot.x - legendWidth - 3 * MARGIN;
		if(plot.width <= 0 || plot.height <= 0)
			return;

		gc.drawLine(plot.x, plot.y, plot.x, plot.y + plot.height);
		gc.drawLine(plot.x, plot.y + plot.height, plot.x + plot.width, plot.y + plot.height);
		for(int i = 0; i <= Y_STEPS; i++) {
			double score = (double) i / Y_STEPS;
			String label = String.valueOf(score);
			Point extent = gc.textExtent(label);
			int y = yOf(score, plot);
			gc.drawLine(plot.x - MARGIN / 4, y, plot.x, y);
			gc.drawText(label, plot.x - MARGIN / 2 - extent.x, y - extent.y / 2, true);
		}

		int nextFreeX = plot.x - MARGIN;
		for(int i = 0; i < generations.size(); i++) {
			String label = String.valueOf(generations.get(i));
			int x = xOf(i, plot);
			int labelWidth = gc.textExtent(label).x;
			gc.drawLine(x, plot.y + plot.height, x, plot.y + plot.height + MARGIN / 4);
			if(x - labelWidth / 2 >= nextFreeX) {
				gc.drawText(label, x - labelWidth / 2, plot.y + plot.height + MARGIN / 2, true);
				nextFreeX = x + labelWidth / 2 + MARGIN / 2;
			}
		}
		String title = "Generation";
		gc.drawText(title, plot.x + (plot.width - gc.textExtent(title).x) / 2, plot.y + plot.height + MARGIN + textHeight, true);

		drawSeries(gc, partialScores, plot, red);
		drawSeries(gc, f1Scores, plot, blue);

		int legendX = plot.x + plot.width + 2 * MARGIN;
		int legendY = plot.y + plot.height / 2 - textHeight;
		drawLegendItem(gc, "F1 score", legendX, legendY, blue, black);
		drawLegendItem(gc, "Partial score", legendX, legendY + textHeight + MARGIN / 2, red, black);
	}

	private int xOf(int index, Rectangle plot) {
		return plot.x + MARGIN + index * (plot.width - 2 * MARGIN) / Math.max(1, generations.size() - 1);
	}

	private int yOf(double score, Rectangle plot) {
		return plot.y + (int) Math.round((1 - score) * plot.height);
	}

	private void drawSeries(GC gc, List<Double> scores, Rectangle plot, Color color) {
		gc.setForeground(color);
		gc.setBackground(color);
		for(int i = 0; i < scores.size(); i++) {
			int x = xOf(i, plot);
			int y = yOf(scores.get(i), plot);
			if(i > 0)
				gc.drawLine(xOf(i - 1, plot), yOf(scores.get(i - 1), plot), x, y);
			gc.fillRectangle(x - MARKER_SIZE / 2, y - MARKER_SIZE / 2, MARKER_SIZE, MARKER_SIZE);
		}
	}

	private void drawLegendItem(GC gc, String label, int x, int y, Color color, Color textColor) {
		gc.setBackground(color);
		gc.fillRectangle(x, y + (gc.getFontMetrics().getHeight() - MARKER_SIZE) / 2, MARKER_SIZE, MARKER_SIZE);
		gc.setForeground(textColor);
		gc.drawText(label, x + 2 * MARKER_SIZE, y, true);
	}

}
