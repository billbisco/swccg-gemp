package com.gempukku.swccgo.cards.set213.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** ID9 Probe Droid */
public class Card_213_008_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("card", "213_8"); // ID9 Probe Droid
                    put("sister", "213_12"); // Seventh Sister
                    put("brother", "213_5"); // Eighth Brother
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ID9ProbeDroidStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("ID9 Probe Droid", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(1, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DROID);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DROID);
            add(Icon.VIRTUAL_SET_13);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
        add(ModelType.PROBE);
        }});
    }

    @Test
    public void ID9ProbeDroidRelocatesInquisitorToSameSiteForTwoForceAndIsPlacedInUsedPile() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("brother"), scn.GetDSCard("trooper"));
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("card"), "Relocate Inquisitor");
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
        scn.DSChooseCard(scn.GetDSCard("brother"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), scn.GetDSCard("brother"));
        assertInZone(Zone.USED_PILE, scn.GetDSCard("card"));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    /** Luke fires a blaster in a battle against Seventh Sister. */
    private VirtualTableScenario GetToTarget(boolean droidPresent, boolean droidHit) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("sister"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(droidPresent ? site : scn.GetLSStartingLocation(), scn.GetDSCard("card"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("trooper"));
        scn.GetDSCard("card").setHit(droidHit);
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.EnsureLSForcePile(4);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        scn.LSUseCardAction(scn.GetLSCard("blaster"), "Fire");
        return scn;
    }

    @Test
    public void ID9ProbeDroidKeepsOpponentFromTargetingSeventhSisterWithWeaponsWhilePresent() {
        //test1: droid present; test2: droid elsewhere; test3: droid 'hit'
        var scn = GetToTarget(true, false);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("trooper")));
        assertFalse(scn.LSHasCardChoiceAvailable(scn.GetDSCard("sister"))); //test1
        scn = GetToTarget(false, false);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("sister"))); //test2
        scn = GetToTarget(true, true);
        assertTrue(scn.LSHasCardChoiceAvailable(scn.GetDSCard("sister"))); //test3
    }
}
