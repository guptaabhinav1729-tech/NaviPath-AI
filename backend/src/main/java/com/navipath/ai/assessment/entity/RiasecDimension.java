package com.navipath.ai.assessment.entity;

public enum RiasecDimension {
    R("Realistic", 0),
    I("Investigative", 1),
    A("Artistic", 2),
    S("Social", 3),
    E("Enterprising", 4),
    C("Conventional", 5);

    private final String label;
    private final int canonicalOrder;

    RiasecDimension(String label, int canonicalOrder) {
        this.label = label;
        this.canonicalOrder = canonicalOrder;
    }

    public String getLabel() {
        return label;
    }

    public int getCanonicalOrder() {
        return canonicalOrder;
    }
}
