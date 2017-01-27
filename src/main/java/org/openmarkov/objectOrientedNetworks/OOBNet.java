/*
* Copyright 2011 CISIAD, UNED, Spain
*
* Licensed under the European Union Public Licence, version 1.1 (EUPL)
*
* Unless required by applicable law, this code is distributed
* on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
*/

package org.openmarkov.objectOrientedNetworks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.openmarkov.core.exception.ConstraintViolationException;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.Node;
import org.openmarkov.core.model.network.potential.Potential;
import org.openmarkov.core.model.network.type.BayesianNetworkType;
import org.openmarkov.objectOrientedNetworks.type.OOBNType;

public class OOBNet extends ProbNet
{
    
    private HashMap<String, Instance> instances = new HashMap<String, Instance>();
    private ArrayList<InstanceLink> instanceLinks = new ArrayList<InstanceLink>();
    
    /**
     * 
     * @param classNet
     * @param instanceName
     * @param instanceNodes 
     * @throws InstanceAlreadyExistsException
     */
    public void addInstance(Instance instance)
            throws InstanceAlreadyExistsException {
        if (instances.containsKey(instance.getName())) {
            throw new InstanceAlreadyExistsException();
        } else {
            instances.put(instance.getName(), instance);
        }
    }
    
    /**
     * 
     * @return instance list
     */
    public HashMap<String, Instance> getInstances()
    {
        return instances;
    }

    /**
     * Add an instance link
     * @param link
     */
    public void addInstanceLink(InstanceLink link) {
        instanceLinks.add(link);
        link.getDestInstance().addInputParameter(link.getDestSubInstance(), link.getSourceInstance());
    }

    /**
     * @return the instanceLinks
     */
    public ArrayList<InstanceLink> getInstanceLinks() {
        return instanceLinks;
    }

    /**
     * Removes an instance Link
     * @param instanceLink
     */
    public void removeInstanceLink(InstanceLink instanceLink) {
        instanceLinks.remove(instanceLink);
        instanceLink.getDestInstance().removeInputParameter(instanceLink.getDestSubInstance());
    }
    
    /**
     * Returns the equivalent node in <code>sourceInstance</code> to the
     * <code>probNode</code> in <code>destinationInstance</code>
     * 
     * @param sourceInstance
     * @param destInstance 
     * @param probNode
     * @return
     */
    private Node getEquivalentNode(Instance sourceInstance, Instance destInstance, Node probNode) {
        Node equivalentNode = null;
        int i= 0;
        String nodeName = probNode.getName();
        nodeName = nodeName.replace(destInstance.getName()+ ".", "");

        while(equivalentNode == null && i < sourceInstance.getNodes().size())
        {
            String equivalentNodeName = sourceInstance.getNodes().get(i).getName();
            equivalentNodeName = equivalentNodeName.replace(sourceInstance.getName()+ ".", "");
            if(equivalentNodeName.equals(nodeName))
            {
                equivalentNode = sourceInstance.getNodes().get(i);
            }
            ++i;
        }

        return equivalentNode;
    }    
    /**
     * Unrolls instances and returns a plain probabilistic network
     * @return
     */
    public ProbNet getPlainProbNet(ProbNet oobn)
    {
        ProbNet probNet = oobn;
        
        if(oobn.getNetworkType() instanceof OOBNType)
        {
            probNet = oobn.copy();
            probNet.makeLinksExplicit(false);
            
            for(InstanceLink instanceLink : ((OOBNet)oobn).getInstanceLinks())
            {
                for(Node node: instanceLink.getDestSubInstance().getNodes())
                {
                    Node paramNode = probNet.getNode(getEquivalentNode(
                    		instanceLink.getSourceInstance(), instanceLink.getDestSubInstance(), node).getVariable());

                    if(paramNode != null)
                    {
                        Node formalNode = probNet.getNode(node.getVariable());
                        // Update potentials
                        HashMap<Potential, Potential> potentialsToReplace = new HashMap<Potential, Potential>();
                        for(Potential potential :  probNet.getPotentials(node.getVariable()))
                        {
                            Potential potentialCopy;
                            try {
                                potentialCopy = potential.copy();
                                potentialCopy.replaceVariable(formalNode.getVariable(), paramNode.getVariable());
                                potentialsToReplace.put(potential, potentialCopy);
                            } catch (Exception e) {
                            	System.err.println(e.getMessage());
                            }
                        }
                        for(Node probNode :  probNet.getNodes())
                        {
                            for(Potential potentialToReplace :  potentialsToReplace.keySet())
                            {
                                if(probNode.getPotentials().contains(potentialToReplace))
                                {
                                    List<Potential> potentials = probNode.getPotentials();
                                    potentials.remove(potentialToReplace);
                                    potentials.add(potentialsToReplace.get(potentialToReplace));
                                    probNode.setPotentials(potentials);
                                }
                            }
                        }
                        // Update Links
                        //Replace links to children
                        if(formalNode == null)
                        {
                            System.out.println();
                        }
                        for(Node child : formalNode.getChildren())
                        {
                            probNet.removeLink(formalNode, child, true);
                            if(!child.isParent(paramNode))
                            {
                                probNet.addLink(paramNode, child, true);
                            }
                        }
                        //Replace links from parents
                        for(Node parent :formalNode.getParents())
                        {
                            probNet.removeLink(parent, formalNode, true);
                            if(!paramNode.isParent(parent))
                            {
                                probNet.addLink(parent, paramNode, true);
                            }
                        }
                        //Replace links between siblings
                        for(Node sibling :formalNode.getSiblings())
                        {
                            probNet.removeLink(sibling, formalNode, false);                       
                            probNet.addLink(sibling, paramNode, false);
                        }
                    }
                }
                //Remove formal parameter nodes
                for(Node node: instanceLink.getDestSubInstance().getNodes())
                {
                    probNet.removeNode(probNet.getNode(node.getVariable()));
                }
            }
            
            try {
                probNet.setNetworkType(BayesianNetworkType.getUniqueInstance());
            } catch (ConstraintViolationException e1) {
                // TODO Auto-generated catch block
                e1.printStackTrace();
            }           
            
        }
        return probNet;
    }        
}
