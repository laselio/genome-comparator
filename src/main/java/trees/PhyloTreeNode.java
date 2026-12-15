package trees;

import java.util.HashSet;
import java.util.Set;

class PhyloTreeNode {

    private final String label;
    private PhyloTreeNode parent;
    private final Set<PhyloTreeNode> children;
    private double distanceToParent;

    public PhyloTreeNode(String label){
        this.label = label;
        this.children = new HashSet<>();
        this.distanceToParent = Double.POSITIVE_INFINITY;
    }

    public String getLabel(){
        return this.label;
    }

    public PhyloTreeNode getParent(){
        return this.parent;
    }

    public void changeParent(PhyloTreeNode newParent, double newDistance){
        newParent.children.add(this);
        this.parent = newParent;
        this.distanceToParent = newDistance;
    }

    public Set<PhyloTreeNode> getChildren(){
        return this.children;
    }

    public double getDistanceToParent(){
        return distanceToParent;
    }

    boolean isLeaf(){
        return children.isEmpty();
    }

}
