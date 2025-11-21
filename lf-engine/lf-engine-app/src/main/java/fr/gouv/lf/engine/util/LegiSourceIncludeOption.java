package fr.gouv.lf.engine.util;

public enum LegiSourceIncludeOption {

    ALL(true, true, false),

    ONLY_EXCLUDES( false, true, false),

    ONLY_INCLUDES( true, false, false),

    REDUCE_INCLUDES(true, true, true),

    NONE(false, false, false);

    private final boolean withIncludes;

    private final boolean withExcludes;

    private final boolean minimalInclusion;

    LegiSourceIncludeOption(boolean withIncludes, boolean withExcludes, boolean minimalInclusion) {
        this.withIncludes = withIncludes;
        this.withExcludes = withExcludes;
        this.minimalInclusion = minimalInclusion;
    }

    public boolean isWithIncludes() {
        return withIncludes;
    }

    public boolean isWithExcludes() {
        return withExcludes;
    }

    public boolean isMinimalInclusion() {
        return minimalInclusion;
    }
}
