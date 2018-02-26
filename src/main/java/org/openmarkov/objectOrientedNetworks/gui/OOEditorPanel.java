/*
 * Copyright (c) CISIAD, UNED, Spain,  2018. Licensed under the GPLv3 licence
 * Unless required by applicable law or agreed to in writing,
 * this code is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OF ANY KIND.
 */
package org.openmarkov.objectOrientedNetworks.gui;

import org.openmarkov.gui.window.edition.EditorPanel;
import org.openmarkov.gui.window.edition.NetworkPanel;

@SuppressWarnings("serial")
public class OOEditorPanel extends EditorPanel
{

    public OOEditorPanel (NetworkPanel networkPanel)
    {
        super (networkPanel);
        visualNetwork = new VisualOONetwork (probNet, this);
    }
}
