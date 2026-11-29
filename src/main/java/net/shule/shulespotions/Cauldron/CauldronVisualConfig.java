package net.shule.shulespotions.Cauldron;

public record CauldronVisualConfig(
        float liquidMinY,
        float liquidMaxY,
        float liquidDropOffset,
        float liquidWidthMin,
        float liquidWidthMax,
        float itemRotationRadius,
        float beamWidth,
        float beamLength,
        float bubbleChance,
        float bubbleSpread,
        float bubbleY
) {
    public static final CauldronVisualConfig DEFAULT = builder().build();

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private float liquidMinY = 0.2f;
        private float liquidMaxY = 0.9f;
        private float liquidDropOffset = 0.35f;
        private float liquidWidthMin = 0.1f;
        private float liquidWidthMax = 0.9f;
        private float itemRotationRadius = 0.25f;
        private float beamWidth = 0.35f;
        private float beamLength = 4.5f;
        private float bubbleChance = 0.4f;
        private float bubbleSpread = 0.5f;
        private float bubbleY = 1.0f;

        public Builder liquidMinY(float liquidMinY) { this.liquidMinY = liquidMinY; return this; }
        public Builder liquidMaxY(float liquidMaxY) { this.liquidMaxY = liquidMaxY; return this; }
        public Builder liquidDropOffset(float liquidDropOffset) { this.liquidDropOffset = liquidDropOffset; return this; }
        public Builder liquidWidthMin(float liquidWidthMin) { this.liquidWidthMin = liquidWidthMin; return this; }
        public Builder liquidWidthMax(float liquidWidthMax) { this.liquidWidthMax = liquidWidthMax; return this; }
        public Builder itemRotationRadius(float itemRotationRadius) { this.itemRotationRadius = itemRotationRadius; return this; }
        public Builder beamWidth(float beamWidth) { this.beamWidth = beamWidth; return this; }
        public Builder beamLength(float beamLength) { this.beamLength = beamLength; return this; }
        public Builder bubbleChance(float bubbleChance) { this.bubbleChance = bubbleChance; return this; }
        public Builder bubbleSpread(float bubbleSpread) { this.bubbleSpread = bubbleSpread; return this; }
        public Builder bubbleY(float bubbleY) { this.bubbleY = bubbleY; return this; }

        public CauldronVisualConfig build() {
            return new CauldronVisualConfig(
                    liquidMinY, liquidMaxY, liquidDropOffset,
                    liquidWidthMin, liquidWidthMax,
                    itemRotationRadius,
                    beamWidth, beamLength,
                    bubbleChance, bubbleSpread, bubbleY
            );
        }
    }
}