package com.gempukku.swccgo.game.save;

import java.io.IOException;
import java.util.ArrayList;
import java.util.TreeSet;

/** The running build with every class that is on the classpath now, also one newer than the class list the last build wrote. */
public final class ClasspathSaveBuild {
    private ClasspathSaveBuild() {
    }

    public static SaveBuild get() throws IOException {
        SaveBuild built = SaveBuild.current();
        TreeSet<String> names = new TreeSet<>(built.getClassNames());
        names.addAll(KryoClassListGenerator.gempClassFiles().keySet());
        return new SaveBuild(new ArrayList<>(names), built.getClassFingerprint(), built.getBuildCommit());
    }
}
