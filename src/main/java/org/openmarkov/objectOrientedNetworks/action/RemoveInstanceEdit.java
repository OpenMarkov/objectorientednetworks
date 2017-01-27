/*
* Copyright 2011 CISIAD, UNED, Spain
*
* Licensed under the European Union Public Licence, version 1.1 (EUPL)
*
* Unless required by applicable law, this code is distributed
* on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
*/

package org.openmarkov.objectOrientedNetworks.action;

import java.util.HashSet;
import java.util.Set;

import javax.swing.undo.CannotUndoException;

import org.openmarkov.core.action.CRemoveNodeEdit;
import org.openmarkov.core.action.CompoundPNEdit;
import org.openmarkov.core.action.RemoveLinkEdit;
import org.openmarkov.core.exception.DoEditException;
import org.openmarkov.core.exception.NonProjectablePotentialException;
import org.openmarkov.core.exception.WrongCriterionException;
import org.openmarkov.core.model.graph.Link;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.Node;
import org.openmarkov.objectOrientedNetworks.Instance;
import org.openmarkov.objectOrientedNetworks.InstanceAlreadyExistsException;
import org.openmarkov.objectOrientedNetworks.InstanceLink;
import org.openmarkov.objectOrientedNetworks.OOBNet;

/**
 * @author ibermejo
 *
 */
@SuppressWarnings("serial")
public class RemoveInstanceEdit extends CompoundPNEdit {
	
	private Instance instance;
	private Set<Node> nodesToRemove;
	private Set<Link<Node>> linksToRemove;
	private Set<InstanceLink> instanceLinksToRemove;

	/**
	 * @param probNet
	 */
	public RemoveInstanceEdit(ProbNet probNet, String instanceName) {
		super(probNet);
		this.instance = ((OOBNet)probNet).getInstances().get(instanceName);
		
		nodesToRemove = new HashSet<Node>();
		linksToRemove = new HashSet<Link<Node>>();
		instanceLinksToRemove = new HashSet<InstanceLink>();
		for(Node probNode : instance.getNodes())
		{
			nodesToRemove.add(probNode);
			linksToRemove.addAll(probNode.getLinks());
		}
		for(InstanceLink instanceLink : ((OOBNet)probNet).getInstanceLinks())
		{
			if (instanceLink.getSourceInstance().equals(this.instance)
					|| instanceLink.getDestInstance().equals(this.instance)) {
				instanceLinksToRemove.add(instanceLink);
			}
		}
	}

	@Override
	public void generateEdits() throws NonProjectablePotentialException, WrongCriterionException {
		
		for (Link<Node> link : linksToRemove)
		{
			edits.add(new RemoveLinkEdit(
					probNet, link.getNode1().getVariable(), link.getNode2().getVariable(), link.isDirected()));
		}

		for (Node probNode : nodesToRemove)
		{
			edits.add ( new CRemoveNodeEdit( probNet, probNode));
		}		
	}


	@Override
	public void doEdit() throws DoEditException, NonProjectablePotentialException, WrongCriterionException {
		super.doEdit();
		((OOBNet)probNet).getInstances().remove(instance.getName());
		for(InstanceLink instanceLink: instanceLinksToRemove)
		{
		    ((OOBNet)probNet).getInstanceLinks().remove(instanceLink);
		}
	}

	@Override
	public void undo() throws CannotUndoException {
		// TODO Auto-generated method stub
		super.undo();
		try {
		    ((OOBNet)probNet).addInstance(instance);
		} catch (InstanceAlreadyExistsException e) {
			//Impossible to get here
		}
		for(InstanceLink instanceLink: instanceLinksToRemove)
		{
		    ((OOBNet)probNet).getInstanceLinks().add(instanceLink);
		}		
	}

}
