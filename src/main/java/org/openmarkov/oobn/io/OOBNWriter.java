/*
 * Copyright 2011 CISIAD, UNED, Spain Licensed under the European Union Public
 * Licence, version 1.1 (EUPL) Unless required by applicable law, this code is
 * distributed on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
 */

package org.openmarkov.oobn.io;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

import org.jdom.Attribute;
import org.jdom.CDATA;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.output.Format;
import org.jdom.output.XMLOutputter;
import org.openmarkov.core.exception.WriterException;
import org.openmarkov.core.io.format.annotation.FormatType;
import org.openmarkov.core.model.graph.Link;
import org.openmarkov.core.model.network.AdditionalProperties;
import org.openmarkov.core.model.network.EvidenceCase;
import org.openmarkov.core.model.network.Finding;
import org.openmarkov.core.model.network.NodeType;
import org.openmarkov.core.model.network.PartitionedInterval;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.ProbNode;
import org.openmarkov.core.model.network.State;
import org.openmarkov.core.model.network.StringWithProperties;
import org.openmarkov.core.model.network.Variable;
import org.openmarkov.core.model.network.VariableType;
import org.openmarkov.core.model.network.constraint.PNConstraint;
import org.openmarkov.core.model.network.modelUncertainty.UncertainValue;
import org.openmarkov.core.model.network.potential.CycleLengthShift;
import org.openmarkov.core.model.network.potential.Potential;
import org.openmarkov.core.model.network.potential.PotentialRole;
import org.openmarkov.core.model.network.potential.PotentialType;
import org.openmarkov.core.model.network.potential.ProductPotential;
import org.openmarkov.core.model.network.potential.SameAsPrevious;
import org.openmarkov.core.model.network.potential.SumPotential;
import org.openmarkov.core.model.network.potential.TablePotential;
import org.openmarkov.core.model.network.potential.UniformPotential;
import org.openmarkov.core.model.network.potential.canonical.ICIPotential;
import org.openmarkov.core.model.network.potential.canonical.MaxPotential;
import org.openmarkov.core.model.network.potential.canonical.MinPotential;
import org.openmarkov.core.model.network.potential.canonical.TuningModelPotential;
import org.openmarkov.core.model.network.potential.plugin.RelationPotentialType;
import org.openmarkov.core.model.network.potential.treeadd.TreeADDBranch;
import org.openmarkov.core.model.network.potential.treeadd.TreeADDPotential;
import org.openmarkov.core.model.network.type.BayesianNetworkType;
import org.openmarkov.core.model.network.type.DECPOMDPType;
import org.openmarkov.core.model.network.type.DecisionAnalysisNetworkType;
import org.openmarkov.core.model.network.type.InfluenceDiagramType;
import org.openmarkov.core.model.network.type.MDPType;
import org.openmarkov.core.model.network.type.NetworkType;
import org.openmarkov.core.model.network.type.POMDPType;
import org.openmarkov.core.model.network.type.SimpleMarkovModelType;
import org.openmarkov.core.model.network.type.TuningNetworkType;
import org.openmarkov.io.probmodel.PGMXWriter;
import org.openmarkov.io.probmodel.strings.XMLAttributes;
import org.openmarkov.io.probmodel.strings.XMLNetworkType;
import org.openmarkov.io.probmodel.strings.XMLTags;
import org.openmarkov.io.probmodel.strings.XMLValues;
import org.openmarkov.oobn.Instance;
import org.openmarkov.oobn.InstanceLink;
import org.openmarkov.oobn.OOBNet;
import org.openmarkov.oobn.type.OOBNType;

/**
 * @author mkpalacio
 * @author marias
 * @version 1.0
 */
@FormatType(name = "OOBNWriter", extension = "pgmx", description="OpenMarkov OOBN", role = "Writer")
public class OOBNWriter extends PGMXWriter {
	// Attributes
	/**
	 * Attribute that points to the unique instance of this object (singleton
	 * pattern)
	 */
	protected static OOBNWriter writer = null;
	/**
	 * The version format
	 */
	private static String FORMAT_VERSION_NUMBER = "0.2.0";

	// Methods
	/**
	 * Singleton pattern.
	 * 
	 * @return <code>Reader</code>
	 */
	public static OOBNWriter getUniqueInstance() {
		if (writer == null) {
			writer = new OOBNWriter();
		}
		return writer;
	}
	
    private void getProbNetChilds(ProbNet probNet, Element probNetElement) {
        getAdditionalConstraints(probNet, probNetElement, new Element(
                XMLTags.ADDITIONAL_CONSTRAINTS.toString()));
        getProbNetComment(probNet, probNetElement,
                new Element(XMLTags.COMMENT.toString()));
        getLanguage(probNet, probNetElement,
                new Element(XMLTags.LANGUAGE.toString()));
        getVariables(probNet, probNetElement,
                new Element(XMLTags.VARIABLES.toString()));
        getLinks(probNet, probNetElement, new Element(XMLTags.LINKS.toString()));
        getPotentials(probNet, probNetElement,
                new Element(XMLTags.POTENTIALS.toString()));
        getPRM(probNet, probNetElement,
                new Element(XMLTags.PRM.toString()));
        getAgents(probNet, probNetElement, new Element(XMLTags.AGENTS.toString()));
        getDecisionCriteria(probNet, probNetElement, 
                new Element(XMLTags.DECISION_CRITERIA.toString()));
    }
    
	private void getPRM(ProbNet probNet, Element probNetElement,
			Element prmElement) {
		
		if (((OOBNet)probNet).getInstances().size() > 0) {
			Element instancesElement = new Element(XMLTags.INSTANCES.toString());
			for (Instance instance : ((OOBNet)probNet).getInstances().values()) {
				Element instanceElement = new Element(XMLTags.INSTANCE.toString());
				instanceElement.setAttribute(new Attribute("name", instance.getName()));
				instanceElement.setAttribute(new Attribute("class", instance.getClassNet().getName()));
				instanceElement.setAttribute(new Attribute("isInput", Boolean.toString(instance.isInput())));
				instancesElement.addContent(instanceElement);
			}
			prmElement.addContent(instancesElement);

			if (((OOBNet)probNet).getInstanceLinks().size() > 0) {
				Element instanceLinksElement = new Element(XMLTags.INSTANCE_LINKS.toString());
				for (InstanceLink instanceLink : ((OOBNet)probNet).getInstanceLinks()) {
					Element instanceLinkElement = new Element(XMLTags.INSTANCE_LINK.toString());
					instanceLinkElement.setAttribute(new Attribute("source", instanceLink.getSourceInstance().getName()));
					instanceLinkElement.setAttribute(new Attribute("destination", instanceLink.getDestInstance().getName()));
					instanceLinkElement.setAttribute(new Attribute("parameter", instanceLink.getDestSubInstance().getName()));
					instanceLinksElement.addContent(instanceLinkElement);
				}
				prmElement.addContent(instanceLinksElement);
			}
			probNetElement.addContent(prmElement);
		}		
	}	
	
    /**
     * @param probNet
     *            . <code>ProbNet</code>
     * @return <code>XMLNetworkType</code>
     */
    private XMLNetworkType getXMLNetworkTypeConstraint(ProbNet probNet) {
        XMLNetworkType xMLNetworkConstraint = null;
        NetworkType networkType = probNet.getNetworkType();
        if (networkType != null) {
            @SuppressWarnings("rawtypes")
            Class networkTypeClass = networkType.getClass();
            if (networkTypeClass == BayesianNetworkType.class) {
                xMLNetworkConstraint = XMLNetworkType.BAYESIAN_NETWORK;
            } else if (networkTypeClass == InfluenceDiagramType.class) {
                xMLNetworkConstraint = XMLNetworkType.INFLUENCE_DIAGRAM;
            } else if (networkTypeClass == SimpleMarkovModelType.class) {
                xMLNetworkConstraint = XMLNetworkType.SMM;
            } else if (networkTypeClass == MDPType.class) {
                xMLNetworkConstraint = XMLNetworkType.MDP;
            } else if (networkTypeClass == POMDPType.class) {
                xMLNetworkConstraint = XMLNetworkType.POMDP;
            } else if (networkTypeClass == DecisionAnalysisNetworkType.class) {
                xMLNetworkConstraint = XMLNetworkType.DECISION_ANALYSIS_NETWORK;
            }else if (networkTypeClass == DECPOMDPType.class) {
                xMLNetworkConstraint = XMLNetworkType.DEC_POMDP;
            }else if (networkTypeClass == OOBNType.class) {
                xMLNetworkConstraint = XMLNetworkType.OOBN;
            }else if (networkTypeClass == TuningNetworkType.class) {
                xMLNetworkConstraint = XMLNetworkType.TUNING_NETWORK;
            }
        }
        return xMLNetworkConstraint;
    }
    
  
}