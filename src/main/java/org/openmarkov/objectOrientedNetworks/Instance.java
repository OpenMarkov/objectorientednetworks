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
import java.util.Map;

import org.openmarkov.core.model.network.Node;

public class Instance {
	
	private String name;
	private OOBNet classNet;
	private boolean isInput;
	private List<Node> instanceNodes;
	private Map<String, Instance> subInstances;
	private Map<Instance, Instance> inputParameters;
	
	/**
	 * Constructor
	 * @param name
	 * @param classNet
	 * @param instanceNodes
	 * @param isInput
	 */
	public Instance(String name, OOBNet classNet, List<Node> instanceNodes, boolean isInput) {
		super();
		this.name = name;
		this.classNet = classNet;
		this.instanceNodes = instanceNodes;
		this.subInstances = new HashMap<String, Instance>();
		this.inputParameters = new HashMap<Instance, Instance>();
		this.isInput = isInput;
		
		for(String subInstanceName : classNet.getInstances().keySet())
		{
			Instance originalSubinstance = classNet.getInstances().get(subInstanceName);

			ArrayList<Node> subInstanceNodes = new ArrayList<Node>();
			for(Node originalSubinstanceNode : originalSubinstance.getNodes())
			{
				String subinstanceNodeName = name + "." + originalSubinstanceNode.getName();
				int i = 0;
				boolean found = false;
				while(!found && i < instanceNodes.size())
				{
					found = instanceNodes.get(i).getName().equals(subinstanceNodeName);
					if(!found)
					{
						++i;
					}
				}
				subInstanceNodes.add(instanceNodes.get(i));
			}
			this.subInstances.put(name + "." + subInstanceName, new Instance(name + "." + subInstanceName,
					originalSubinstance.getClassNet(), subInstanceNodes,
					originalSubinstance.isInput));
		}
	}
	
	/**
	 * Constructor
	 * @param name
	 * @param classNet
	 * @param instanceNodes
	 */
	public Instance(String name, OOBNet classNet, List<Node> instanceNodes) {
		this(name, classNet, instanceNodes, false);
	}	

	/**
	 * @return the isInput
	 */
	public boolean isInput() {
		return isInput;
	}

	/**
	 * @param isInput the isInput to set
	 */
	public void setInput(boolean isInput) {
		this.isInput = isInput;
	}

	/**
	 * @return the name
	 */
	public String getName() {
		return name;
	}

	/**
	 * @return the classNet
	 */
	public OOBNet getClassNet() {
		return classNet;
	}

	/**
	 * @return the instanceNodes
	 */
	public List<Node> getNodes() {
		return instanceNodes;
	}

	/**
	 * 
	 * @return sub instances
	 */
	public Map<String, Instance> getSubInstances() {
		return subInstances;
	}

	/**
	 * Adds reference to input parameter 
	 * @param destSubInstance
	 * @param sourceInstance
	 */
	public void addInputParameter(Instance destSubInstance, Instance sourceInstance) {
		inputParameters.put(destSubInstance, sourceInstance);
	}
	
	/**
	 * Removes reference of input parameter 
	 * @param destSubInstance
	 */
	public void removeInputParameter(Instance destSubInstance) {
		inputParameters.remove(destSubInstance);
	}	

	
}
