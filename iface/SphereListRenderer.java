package panoply.iface;

import javax.swing.*;
import java.awt.*;

import panoply.network.*;
import panoply.sphere.*;

public class SphereListRenderer extends JLabel implements ListCellRenderer {
    public SphereListRenderer() {
	setOpaque(true);
    }

    public Component getListCellRendererComponent (
						   JList list,
						   Object value,
						   int index,
						   boolean isSelected,
						   boolean cellHasFocus)
    {
	SphereHandle sh = (SphereHandle) value;
	Network net = sh.getNetwork();
	setText(sh.toString());
	setBackground(isSelected ? Color.black : Color.white);
	setForeground(net.answersDHCP() ? Color.red : (isSelected ? Color.white : Color.black));
	return this;
	

    }

}
