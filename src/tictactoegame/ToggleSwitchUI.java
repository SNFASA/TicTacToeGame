package tictactoegame;
import javax.swing.*;
import javax.swing.plaf.basic.BasicToggleButtonUI;
import java.awt.*;
public class ToggleSwitchUI extends BasicToggleButtonUI{
	
	 private static final Color COLOR_ON = new Color(135,206,235); // coral blue
	    private static final Color COLOR_OFF = Color.GRAY;
	    private static final int WIDTH = 65;  // Changed from 50
	    private static final int HEIGHT = 30; // Changed from 25
	    private static final int KNOB_SIZE = 25; // Changed from 20

	    @Override
	    public Dimension getPreferredSize(JComponent c) {
	        return new Dimension(WIDTH, HEIGHT);
	    }
	    @Override
	    public void paint(Graphics g, JComponent c) {
	        AbstractButton button = (AbstractButton) c;
	        Graphics2D g2 = (Graphics2D) g.create();

	        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

	        // Draw background
	        if (button.isSelected()) {
	            g2.setColor(COLOR_ON);
	        } else {
	            g2.setColor(COLOR_OFF);
	        }
	        g2.fillRoundRect(0, 0, WIDTH, HEIGHT, HEIGHT, HEIGHT);

	        // Draw knob
	        g2.setColor(Color.WHITE);
	        int knobX = button.isSelected() ? WIDTH - KNOB_SIZE - 2 : 2;
	        g2.fillOval(knobX, 2, KNOB_SIZE, KNOB_SIZE);

	        g2.dispose();
	    }

}
