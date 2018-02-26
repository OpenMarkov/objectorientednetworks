/*
 * Copyright (c) CISIAD, UNED, Spain,  2018. Licensed under the GPLv3 licence
 * Unless required by applicable law or agreed to in writing,
 * this code is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OF ANY KIND.
 */

package org.openmarkov.objectOrientedNetworks.gui;

import java.util.ArrayList;

import org.openmarkov.gui.graphic.VisualLink;
import org.openmarkov.gui.graphic.VisualNode;

/**
 * This interface is implemented by classes interested in objects selected in 
 * a VisualOONetwork
 * 
 * @author ibermejo
 * @version 1.0
 *             
 */
public interface VisualOOSelectionListener {

    /**
     * This method indicates the selected elements
     * 
     * @param selectedNodes
     *            array of nodes that are currently selected
     * @param selectedLinks
     *            array of links that are currently selected
     * @param selectedInstances
     *            array of instances that are currently selected
     */
    void objectsSelected(ArrayList<VisualNode> selectedNodes,
            ArrayList<VisualLink> selectedLinks,
            ArrayList<VisualInstance> selectedInstances);
    
}


