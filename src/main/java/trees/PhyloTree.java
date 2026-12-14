package trees;

import distances.DistanceMatrix;
import utils.NameService;

import java.util.*;

import static utils.NameService.generateLabel;

public class PhyloTree {

    private final PhyloTreeNode root;
    private final Set<String> sample_ids;

    public PhyloTree(DistanceMatrix distances){
        sample_ids = new HashSet<>(
                distances.getIdentifiers().stream()
                        .map(NameService::makeSampleLabelValid)
                        .toList()
        );
        if(sample_ids.size() != distances.getIdentifiers().size()){
            throw new IllegalArgumentException("The labels in the given distance matrix are not unique");
        }
        this.root = new PhyloTreeNode("root");
        for(String label : distances.getIdentifiers()){
            PhyloTreeNode newNode = new PhyloTreeNode(label);
            newNode.changeParent(root, Double.POSITIVE_INFINITY);
        }
    }

    //labels must be unique, this is ensured by input labels being unique and unique combinations of those being
    //contained in label names
    //Standard BFS
    private PhyloTreeNode find(String label){
        Queue<PhyloTreeNode> queue = new LinkedList<>();
        queue.add(root);
        while(!queue.isEmpty()){
            PhyloTreeNode current = queue.poll();
            if(current.getLabel().equals(label)){
                return current;
            }
            queue.addAll(current.getChildren());
        }
        return null;
    }

    //returns the label of the new internal node
    String merge(String label1, String label2, double node1ToNewInternalDistance, double node2ToNewInternalDistance) {
        PhyloTreeNode node1 = find(label1);
        PhyloTreeNode node2 = find(label2);
        if(node1==null){
            throw new IllegalArgumentException("Node with label " + label1 + " does not exist");
        }
        if(node2==null){
            throw new IllegalArgumentException("Node with label " + label2 + " does not exist");
        }
        String internalNodeLabel = generateLabel(label1, label2);
        PhyloTreeNode newInternal = new PhyloTreeNode(internalNodeLabel);
        //remove nodes from tree
        root.getChildren().remove(node1);
        root.getChildren().remove(node2);
        //insert nodes under newInternal
        node1.changeParent(newInternal, node1ToNewInternalDistance);
        node2.changeParent(newInternal, node2ToNewInternalDistance);
        //insert subtree into tree
        newInternal.changeParent(root, Double.POSITIVE_INFINITY);
        return internalNodeLabel;
    }

    public String toString(){
        return toString(root) + ";";
    }

    //Newick String of the subtree under node
    private String toString(PhyloTreeNode node){
        StringBuilder builder = new StringBuilder();
        if(node.getChildren().isEmpty()){
            builder.append(node.getLabel());
        } else {
            builder.append("(");
            for(var child : node.getChildren()){
                builder
                        .append(toString(child))
                        .append(":")
                        .append(String.format("%.5f", child.getDistanceToParent()))
                        .append(",");
            }
            if(builder.length() > 1){ //an empty tree does not have the ',' that should be removed here
                builder.deleteCharAt(builder.length()-1);
            }
            builder.append(")");
        }

        return builder.toString();
    }


}
