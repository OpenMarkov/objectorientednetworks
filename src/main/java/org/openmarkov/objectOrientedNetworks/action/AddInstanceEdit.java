/*
* Copyright 2011 CISIAD, UNED, Spain
*
* Licensed under the European Union Public Licence, version 1.1 (EUPL)
*
* Unless required by applicable law, this code is distributed
* on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
*/
package org.openmarkov.objectOrientedNetworks.action;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.swing.undo.CompoundEdit;
import javax.swing.undo.UndoableEdit;

import org.openmarkov.core.action.AddLinkEdit;
import org.openmarkov.core.action.PNEdit;
import org.openmarkov.core.exception.DoEditException;
import org.openmarkov.core.exception.NonProjectablePotentialException;
import org.openmarkov.core.exception.NodeNotFoundException;
import org.openmarkov.core.exception.WrongCriterionException;
import org.openmarkov.core.model.graph.Link;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.Node;
import org.openmarkov.core.model.network.Variable;
import org.openmarkov.core.model.network.potential.Potential;
import org.openmarkov.objectOrientedNetworks.Instance;
import org.openmarkov.objectOrientedNetworks.InstanceAlreadyExistsException;
import org.openmarkov.objectOrientedNetworks.OOBNet;

@SuppressWarnings("serial")
public class AddInstanceEdit  extends CompoundEdit implements PNEdit
{
	private String instanceName;
	private OOBNet oobNet;
	private ProbNet classNet;
	private java.awt.geom.Point2D.Double cursorPositon;

	public AddInstanceEdit(ProbNet probNet, ProbNet classNet,
			String instanceName, java.awt.geom.Point2D.Double cursorPosition) {
		this.oobNet = (OOBNet)probNet;
		this.classNet = classNet;
		this.instanceName = instanceName;
		this.cursorPositon = cursorPosition;
	}

	@SuppressWarnings("unchecked")
	@Override
	public void doEdit() throws DoEditException, NonProjectablePotentialException, WrongCriterionException {
		
		if (oobNet.getInstances().containsKey(instanceName)) {
			throw new DoEditException("An instance with name " + instanceName + " alreadyExists");
		}
		// Calculate top left corner of net
		double topCorner = Double.POSITIVE_INFINITY;
		double leftCorner = Double.POSITIVE_INFINITY;
		for(Node probNode : classNet.getNodes())
		{
			if (probNode.getCoordinateX () < leftCorner)
			{
				leftCorner = probNode.getCoordinateX ();
			}
			if (probNode.getCoordinateY () < topCorner)
			{
				topCorner = probNode.getCoordinateY ();
			}
			
		}
		
		// Add nodes to the probNet class
		for (Node probNode : classNet.getNodes())
		{
			Variable variable = new Variable (probNode.getVariable ());
	        variable.setName (instanceName + "." + variable.getName());	
	        Point2D.Double position = new Point2D.Double (probNode.getCoordinateX () - leftCorner + cursorPositon.getX(),
	                probNode.getCoordinateY () - topCorner + cursorPositon.getY());
	        
	        edits.add (new AddInstanceNodeEdit (oobNet, variable, probNode.getNodeType (), position, classNet, instanceName));			
		}
	    // Apply node generation edits
        for (UndoableEdit edit : edits)
        {
            ((PNEdit) edit).doEdit ();
        }
		
		// Add links to the probNet class
        // Gather link creation edits
        for (Link<Node> link : classNet.getLinks())
        {
            try
            {
                String originalSourceNodeName = link.getNode1().getName ();
                String originalDestinationNodeName = link.getNode2().getName ();

                edits.add(new AddLinkEdit (oobNet,
                        oobNet.getVariable(instanceName + "." + originalSourceNodeName),
                        oobNet.getVariable(instanceName + "." + originalDestinationNodeName),
                        link.isDirected ()));
            }
            catch (NodeNotFoundException e)
            {// Unreachable code
            }
        }
        
        //Apply link creation edits
        List<Link> pastedLinks = new ArrayList<Link> ();
        for (UndoableEdit edit : edits)
        {
            if (edit instanceof AddLinkEdit)
            {
                AddLinkEdit linkEdit = ((AddLinkEdit) edit);
                linkEdit.doEdit ();
                pastedLinks.add (linkEdit.getLink ());
            }
        }
        super.end ();
        
        List<Node> instanceNodes = new ArrayList<Node>(); 
        //Replace potentials to already created nodes with copies of copied nodes
        for (Node originalNode : classNet.getNodes())
        {
            List<Potential> newPotentials = new ArrayList<Potential>();
            try
            {
                Node newNode = oobNet.getNode (instanceName + "." + originalNode.getName ());
                for(Potential originalPotential: originalNode.getPotentials ())
                {
                    Potential potential = originalPotential.copy ();
                    for (int i = 0; i < potential.getNumVariables (); ++i)
                    {
                        String variableName = potential.getVariable (i).getName ();
                        Variable variable = oobNet.getVariable (instanceName + "."  + variableName);
                        potential.replaceVariable (i, variable);
                    }
                    newPotentials.add (potential);
                }
                newNode.setPotentials (newPotentials);
                // Copy comment too!
                newNode.setComment (originalNode.getComment ());
                newNode.setRelevance (originalNode.getRelevance ());
                newNode.setPurpose (originalNode.getPurpose ());
                newNode.additionalProperties = (Map<String, String>) ((HashMap<String, String>) 
                		originalNode.additionalProperties).clone ();
                instanceNodes.add(newNode);
            }
            catch (Exception e)
            {
                e.printStackTrace ();
            }
        }
        
		try {
			Instance instance = new Instance(instanceName, (OOBNet)classNet, instanceNodes); 
			oobNet.addInstance(instance);
		} catch (InstanceAlreadyExistsException e) {
			throw new DoEditException("An instance with name " + instanceName
					+ "alreadyExists");
		}        

	}
	@Override
	public void setSignificant(boolean significant) {
	}
	
	@Override
	public ProbNet getProbNet() {
		return this.oobNet;
	}
	
	
}
