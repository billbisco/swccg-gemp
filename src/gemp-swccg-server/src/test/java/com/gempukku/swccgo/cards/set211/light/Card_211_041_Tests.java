package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/** Kamino: Clone Training Center */
public class Card_211_041_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "211_41"); // Kamino: Clone Training Center
                    put("clone", "210_9"); // Clone Trooper
                    put("rebel", "1_28"); // Rebel Trooper
                }},
                new HashMap<>() {{
                    put("jango", "201_25"); // Jango Fett
                    put("dengar", "4_100"); // Dengar
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void KaminoCloneTrainingCenterStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Kamino: Clone Training Center", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_11);
            add(Icon.DARK_FORCE);
            add(Icon.INTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.SCOMP_LINK);
            add(Icon.LIGHT_FORCE);
            add(Icon.EPISODE_I);
        }});
        assertEquals(1, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void KaminoCloneTrainingCenterRaisesPowerAndForfeitOfNonUniqueCloneTroopersWhileControlled() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var clone = scn.GetLSCard("clone");
        var rebel = scn.GetLSCard("rebel");
        var trooper = scn.GetDSCard("trooper");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(lsSite, clone);
        int power = scn.GetPower(clone);
        int forfeit = scn.GetForfeit(clone);
        scn.MoveCardsToLocation(card, rebel);
        assertEquals(power + 1, scn.GetPower(clone));
        assertEquals(forfeit + 1, scn.GetForfeit(clone));
        assertEquals(1, scn.GetPower(rebel));
        scn.MoveCardsToLocation(card, trooper);
        assertEquals(power, scn.GetPower(clone));
        assertEquals(forfeit, scn.GetForfeit(clone));
    }

    @Test
    public void KaminoCloneTrainingCenterFettsDeployForOneLessHere() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var jango = scn.GetDSCard("jango");
        var dengar = scn.GetDSCard("dengar");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(card);
        assertEquals(4 - 1, Cost(scn, jango, card), scn.epsilon);
        assertEquals(4, Cost(scn, jango, lsSite), scn.epsilon);
        assertEquals(4, Cost(scn, dengar, card), scn.epsilon);
        scn.MoveCardsToDSHand(jango);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(jango);
        scn.DSChooseCard(card);
        scn.PassAllResponses();
        assertEquals(force - (4 - 1), scn.GetDSForcePileCount());
    }

    private float Cost(VirtualTableScenario scn, PhysicalCardImpl character, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), character, character, site, false, null, false, 0, null, false);
    }
}
