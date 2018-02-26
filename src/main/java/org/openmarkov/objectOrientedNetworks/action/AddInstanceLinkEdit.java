/*
 * Copyright (c) CISIAD, UNED, Spain,  2018. Licensed under the GPLv3 licence
 * Unless required by applicable law or agreed to in writing,
 * this code is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OF ANY KIND.
 */
package org.openmarkov.objectOrientedNetworks.action;

import javax.swing.undo.CannotUndoException;

import org.openmarkov.core.action.SimplePNEdit;
import org.openmarkov.core.exception.DoEditException;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.objectOrientedNetworks.Instance;
import org.openmarkov.objectOrientedNetworks.InstanceLink;
import org.openmarkov.objectOrientedNetworks.OOBNet;

@SuppressWarnings("serial")
public class AddInstanceLinkEdit extends SimplePNEdit{

	private InstanceLink instanceLink;
	
	public AddInstanceLinkEdit(ProbNet probNet, Instance sourceInstance, Instance destinationInstance,
			Instance destinationParameter) {
		super(probNet);
		
		instanceLink = new InstanceLink(sourceInstance, destinationInstance, destinationParameter);
	}
	
	@Override
	public void doEdit() throws DoEditException {
		((OOBNet)probNet).addInstanceLink(instanceLink);
	}	
	

	@Override
	public void undo() throws CannotUndoException {
		// TODO Auto-generated method stub
	    ((OOBNet)probNet).removeInstanceLink(instanceLink);
	}

}
