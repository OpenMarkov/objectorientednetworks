/*
 * Copyright (c) CISIAD, UNED, Spain,  2018. Licensed under the GPLv3 licence
 * Unless required by applicable law or agreed to in writing,
 * this code is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OF ANY KIND.
 */

package org.openmarkov.objectOrientedNetworks.gui;

import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.geom.Point2D;
import java.awt.geom.Point2D.Double;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import org.openmarkov.gui.graphic.VisualNetwork;
import org.openmarkov.gui.util.Utilities;
import org.openmarkov.gui.window.MainPanel;
import org.openmarkov.gui.window.edition.EditorPanel;
import org.openmarkov.gui.window.edition.NetworkPanel;
import org.openmarkov.gui.window.edition.mode.EditionMode;
import org.openmarkov.gui.window.edition.mode.EditionState;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.objectOrientedNetworks.action.AddInstanceEdit;

@EditionState(name="instanceCreation", icon="instance.gif", cursor="instance.gif")
public class InstanceCreationEditionMode extends EditionMode
{

    public InstanceCreationEditionMode (EditorPanel editorPanel,
                                        ProbNet probNet)
    {
        super (editorPanel, probNet);
    }

    @Override
    public void mousePressed (MouseEvent e, Point2D.Double position, Graphics2D g)
    {
        if (SwingUtilities.isLeftMouseButton(e)
                && Utilities.noMouseModifiers(e)) {
            if (visualNetwork.getElementInPosition(position, g) == null) {
                probNet.getPNESupport().setWithUndo(true);
                String activeClassName = "cocoloco"; // MainPanel.getUniqueInstance().getEditionToolBar().getClassComboBox().getSelectedItem().toString();
                ProbNet classNet = ((NetworkPanel) MainPanel
                        .getUniqueInstance().getMdi()
                        .getFrameByTitle(activeClassName)).getProbNet();
                String instanceName = JOptionPane.showInputDialog(null,
                        "Instance Name:");

                if (instanceName != null) {
                    AddInstanceEdit addInstanceEdit = new AddInstanceEdit(
                            probNet, classNet, instanceName, position);
                    try {
                        probNet.doEdit(addInstanceEdit);
                    } catch (Exception e1) {
                        // TODO Localize
                        JOptionPane
                                .showMessageDialog(
                                        null,
                                        "Error while generating instance node.\n"
                                                + "Look in the message window for more details",
                                        "Error", JOptionPane.ERROR_MESSAGE);
                        e1.printStackTrace();
                    }
                    editorPanel.adjustPanelDimension();
                    editorPanel.repaint();
                }
            } 
        }
    }

    @Override
    public void mouseReleased (MouseEvent e, Double position, Graphics2D g)
    {
        // TODO Auto-generated method stub
        
    }

    @Override
    public void mouseDragged (MouseEvent e,
                              Double position,
                              double diffX,
                              double diffY,
                              Graphics2D g)
    {
        // TODO Auto-generated method stub
        
    }
    
}
