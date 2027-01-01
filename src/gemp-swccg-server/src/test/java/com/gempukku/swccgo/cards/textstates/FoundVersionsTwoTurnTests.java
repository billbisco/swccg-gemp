package com.gempukku.swccgo.cards.textstates;

import com.gempukku.swccgo.common.CardCategory;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TextState;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import com.gempukku.swccgo.game.SwccgCardBlueprint;
import com.gempukku.swccgo.game.SwccgCardBlueprintLibrary;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.gempukku.swccgo.cards.textstates.FoundVersionsGameplayTests.scenario;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Puts every version of FoundVersionsTable on table (Interrupts: in hand) and plays a turn of each player up to the weapons segment
 * of a battle at its location, so that each modifier, trigger and action of the class runs once.
 */
public class FoundVersionsTwoTurnTests {
    private static final SwccgCardBlueprintLibrary LIBRARY = new SwccgCardBlueprintLibrary();

    private static void playTwoTurns(String id) {
        play(id, true);
        play(id, false);
    }

    private static void play(String id, boolean lightInitiates) {
        SwccgCardBlueprint blueprint = LIBRARY.getSwccgoCardBlueprint(id);
        assertNotNull(id, blueprint);
        boolean light = blueprint.getSide() == Side.LIGHT;
        CardCategory category = blueprint.getCardCategory();
        Map<String, String> ls = new HashMap<>(Map.of("luke", blueprint.hasPersona(Persona.LUKE) ? "1_17" : "1_19", "talz", "1_31", "xwing", "1_146"));
        Map<String, String> ds = new HashMap<>(Map.of("vader", "1_168", "trooper", "1_194", "tie", "1_304", "coruscant", "12_165"));
        (light ? ls : ds).put("card", id);
        var scn = scenario(ls, ds);
        PhysicalCardImpl card = light ? scn.GetLSCard("card") : scn.GetDSCard("card");
        PhysicalCardImpl friend = light ? scn.GetLSCard("luke") : scn.GetDSCard("vader");
        PhysicalCardImpl system = scn.GetDSCard("coruscant");
        PhysicalCardImpl site = scn.GetLSStartingLocation();
        scn.StartGame();
        if (site.getZone() != com.gempukku.swccgo.common.Zone.LOCATIONS)
            site = scn.GetDSStartingLocation();
        scn.MoveLocationToTable(system);
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetDSCard("vader"), scn.GetLSCard("talz"), scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(system, scn.GetLSCard("xwing"), scn.GetDSCard("tie"));
        PhysicalCardImpl battleAt = site;
        switch (category) {
            case CHARACTER, VEHICLE, CREATURE -> scn.MoveCardsToLocation(site, card);
            case STARSHIP -> {
                scn.MoveCardsToLocation(system, card);
                battleAt = system;
            }
            case LOCATION -> scn.MoveLocationToTable(card);
            case WEAPON, DEVICE -> scn.AttachCardsTo(friend, card);
            case INTERRUPT -> {
                if (light) scn.MoveCardsToLSHand(card); else scn.MoveCardsToDSHand(card);
            }
            default -> {
                boolean onSystem = blueprint.hasKeyword(Keyword.DEPLOYS_ON_LOCATION) && !blueprint.hasKeyword(Keyword.DEPLOYS_ON_SITE);
                if (onSystem || blueprint.hasKeyword(Keyword.DEPLOYS_ON_SITE))
                    scn.AttachCardsTo(onSystem ? system : site, card);
                else if (blueprint.hasKeyword(Keyword.DEPLOYS_ON_CHARACTERS))
                    scn.AttachCardsTo(friend, card);
                else
                if (light) scn.MoveCardsToLSSideOfTable(card); else scn.MoveCardsToDSSideOfTable(card);
            }
        }
        if (lightInitiates) {
            scn.SkipToDSTurn(Phase.DRAW);
            scn.LSActivateForceCheat(3);
            scn.SkipToLSTurn(Phase.BATTLE);
            if (scn.LSCanInitiateBattle(battleAt)) scn.LSInitiateBattle(battleAt);
        }
        else {
            scn.SkipToLSTurn(Phase.DRAW);
            scn.DSActivateForceCheat(3);
            scn.SkipToDSTurn(Phase.BATTLE);
            if (scn.DSCanInitiateBattle(battleAt)) scn.DSInitiateBattle(battleAt);
        }
        if (scn.gameState().isDuringBattle())
            scn.PassAllResponsesUntil("weapons segment");
    }

    @Test
    public void EveryFoundVersionPlaysThroughATurnAndABattleOfEachPlayer() {
        List<String> failures = new ArrayList<>();
        int played = 0;
        for (String[][] part : FoundVersionsTable.all()) {
            for (String[] row : part) {
                if (LIBRARY.getSwccgoCardBlueprint(row[0]).getCardCategory() == CardCategory.OBJECTIVE)
                    continue; // started from the deck in the other tests
                ++played;
                try {
                    playTwoTurns(row[0]);
                } catch (Throwable problem) {
                    // the bare card in the same place tells a fault of the rig from one of the version
                    String bare = "";
                    if (!row[1].isEmpty()) {
                        try {
                            playTwoTurns(TextState.currentIdOf(row[0]));
                        } catch (Throwable same) {
                            bare = " (bare card too: " + same + ")";
                        }
                    }
                    if (bare.isEmpty())
                        failures.add(row[0] + ": " + problem + " at " + (problem.getStackTrace().length > 0 ? problem.getStackTrace()[0] : ""));
                    else
                        System.out.println("RIG " + row[0] + ": " + problem + bare);
                }
            }
        }
        assertEquals(played + " played", "", String.join("\n", failures));
    }
}
