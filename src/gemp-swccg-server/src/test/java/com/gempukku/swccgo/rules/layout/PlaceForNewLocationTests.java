package com.gempukku.swccgo.rules.layout;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCard;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.layout.LocationPlacement;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.Assert.assertEquals;

/**
 * With a related location on table, every place offered for a new location must be next to a card. A site that belonged to two
 * groups of its planet's layout was also offered a place next to nothing, and deploying it ended the game.
 */
public class PlaceForNewLocationTests {

    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>(),
                new HashMap<>(),
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    private List<String> allCardIds() throws IOException {
        Path cards = Path.of("..", "gemp-swccg-cards", "src", "main", "java", "com", "gempukku", "swccgo", "cards");
        Pattern name = Pattern.compile("Card(\\d+)_(\\d+)\\.java");
        List<String> ids = new ArrayList<>();
        try (Stream<Path> files = Files.walk(cards)) {
            files.forEach(file -> {
                Matcher card = name.matcher(file.getFileName().toString());
                if (card.matches())
                    ids.add(Integer.parseInt(card.group(1)) + "_" + Integer.parseInt(card.group(2)));
            });
        }
        return ids;
    }

    /** One card id for each different title of each planet: its sites and the system itself. */
    private Map<String, Map<String, String>> locationsByPlanet() throws Exception {
        Map<String, Map<String, String>> planets = new TreeMap<>();
        for (String id : allCardIds()) {
            SwccgCardBlueprint blueprint = VirtualTableScenario._cardLibrary.getSwccgoCardBlueprint(id);
            // Systems that orbit another system need that one on table first
            if (blueprint == null || blueprint.getCardCategory() != CardCategory.LOCATION
                    || (blueprint.getCardSubtype() == CardSubtype.SYSTEM && blueprint.getDeploysOrbitingSystem() != null))
                continue;
            boolean system = blueprint.getCardSubtype() == CardSubtype.SYSTEM;
            if (!system && blueprint.getCardSubtype() != CardSubtype.SITE)
                continue;
            String planet = system ? blueprint.getTitle() : blueprint.getSystemName();
            if (planet != null)
                planets.computeIfAbsent(planet, name -> new TreeMap<>()).putIfAbsent(blueprint.getTitle(), id);
        }
        return planets;
    }

    @Test
    public void EveryPlaceOfferedForALocationIsNextToARelatedLocationOnTable() throws Exception {
        List<String> nextToNothing = new ArrayList<>();
        for (Map<String, String> planet : locationsByPlanet().values()) {
            for (String first : planet.values()) {
                var scn = GetScenario();
                scn.StartGame();
                var onTable = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.LS, VirtualTableScenario._cardLibrary, first);
                // Some sites need another card on table first
                if (scn.gameState().getLocationPlacement(scn.game(), onTable, null, null).isEmpty())
                    continue;
                scn.MoveLocationToTable(onTable);
                for (String second : planet.values()) {
                    PhysicalCard site = scn.gameState().createPhysicalCard(scn.LS, VirtualTableScenario._cardLibrary, second);
                    for (LocationPlacement place : scn.gameState().getLocationPlacement(scn.game(), site, null, null))
                        if (place.getOtherCard() == null)
                            nextToNothing.add(second + " with " + first + " on table");
                }
            }
        }
        assertEquals(new ArrayList<String>(), nextToNothing);
    }
}
