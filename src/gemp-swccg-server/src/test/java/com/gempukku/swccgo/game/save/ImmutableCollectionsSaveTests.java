package com.gempukku.swccgo.game.save;

import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.logic.timing.DefaultSwccgGame;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** What List.of, Set.of and Map.of make must still be the same after a game is loaded, also in another JVM. */
public class ImmutableCollectionsSaveTests {
    private static GameSaveCodec codec() throws Exception {
        return new GameSaveCodec(VirtualTableScenario._cardLibrary, VirtualTableScenario._formatLibrary, ClasspathSaveBuild.get());
    }

    @Test
    public void ALocationWithOneModifierWorksAfterTheGameIsLoaded() throws Exception {
        // Its always-on modifiers are List.of(one), and every question about it looks through them
        var scn = new VirtualTableScenario(new HashMap<>(Map.of("site", "1117_4")), new HashMap<>(Map.of("trooper", "1_194")), 10, 10,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation, StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
        scn.StartGame();
        var site = scn.GetLSCard("site");
        scn.MoveLocationToTable(site);
        boolean battleground = scn.game().getModifiersQuerying().isBattleground(scn.gameState(), site, null);

        GameSaveCodec codec = codec();
        DefaultSwccgGame loaded = codec.read(codec.write(new SaveRoot((DefaultSwccgGame) scn.game(), scn.userFeedback(), Map.of()))).game();
        PhysicalCard loadedSite = loaded.getGameState().findCardByPermanentId(site.getPermanentCardId());
        assertEquals(battleground, loaded.getModifiersQuerying().isBattleground(loaded.getGameState(), loadedSite, null));
    }

    @Test
    public void ListsSetsAndMapsAreEqualAfterLoading() throws Exception {
        for (Object made : List.of(List.of("a"), List.of("a", "b"), List.of("a", "b", "c"), Set.of("a"), Set.of("a", "b"), Set.of("a", "b", "c", "d"),
                Map.of("a", 1), Map.of("a", 1, "b", 2, "c", 3))) {
            Object loaded = codec().decode(codec().encode(made));
            assertEquals(made, loaded);
            assertEquals(loaded, made);
        }
    }

    /** Another JVM has other places for the elements: here they are put in wrong ones before saving. */
    @Test
    public void SetsAndMapsOfAnotherJvmFindTheirElements() throws Exception {
        List<String> names = new ArrayList<>(List.of("a", "b", "c", "d", "e", "f", "g", "h"));
        Set<String> set = Set.copyOf(names);
        rotate(set, "elements", 1);
        assertFalse("the set is of another JVM", set.containsAll(names));
        @SuppressWarnings("unchecked")
        Set<String> loaded = (Set<String>) codec().decode(codec().encode(set));
        assertTrue(loaded.containsAll(names));
        assertEquals(names.size(), loaded.size());

        Map<String, Integer> map = Map.of("a", 1, "b", 2, "c", 3, "d", 4, "e", 5, "f", 6);
        rotate(map, "table", 2);
        Map<?, ?> loadedMap = (Map<?, ?>) codec().decode(codec().encode(map));
        assertEquals(Map.of("a", 1, "b", 2, "c", 3, "d", 4, "e", 5, "f", 6), new HashMap<>(loadedMap));
        for (int i = 0; i < 6; i++)
            assertEquals(i + 1, loadedMap.get(names.get(i)));
    }

    private static void rotate(Object collection, String fieldName, int by) throws Exception {
        Field field = collection.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        Collections.rotate(java.util.Arrays.asList((Object[]) field.get(collection)), by);
    }
}
