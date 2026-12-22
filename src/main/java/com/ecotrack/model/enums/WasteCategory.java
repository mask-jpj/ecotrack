package com.ecotrack.model.enums;

public enum WasteCategory {
    ORGANIC("Organic", "Green bin", "Food scraps, garden waste, peels. No plastic bags; keep liquids drained."),
    PLASTIC("Plastic", "Blue bin", "Rinse bottles and containers, remove caps, flatten. No soiled or oily plastic."),
    PAPER("Paper", "Yellow bin", "Newspaper, cardboard, office paper. Keep dry; no greasy or waxed paper."),
    METAL("Metal", "Grey bin", "Cans, foil trays, scrap metal. Rinse food cans; no aerosol cans with contents."),
    GLASS("Glass", "White bin", "Bottles and jars, rinsed. No mirrors, ceramics or light bulbs. Handle with care."),
    HAZARDOUS("Hazardous", "Red bin / special pickup", "Batteries, paint, chemicals, medical waste. Never mix with other waste; request a special pickup."),
    E_WASTE("E-waste", "Special drop-off", "Phones, cables, appliances, electronics. Do not dismantle; hand over complete.");

    private final String label;
    private final String binColour;
    private final String guidance;

    WasteCategory(String label, String binColour, String guidance) {
        this.label = label;
        this.binColour = binColour;
        this.guidance = guidance;
    }

    public String getLabel() { return label; }
    public String getBinColour() { return binColour; }
    public String getGuidance() { return guidance; }
}
