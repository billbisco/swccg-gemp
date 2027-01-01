package com.gempukku.swccgo.cards.set221.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_221_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "13_29");
                    put("speak", "6_55");
                    put("chamber", "6_81");
                    put("camp", "1_131");
                }},
                new HashMap<>() {{
                    put("influence", "221_21");
                    put("watto", "11_65");
                    put("rodian", "2_104");
                    put("dungeon", "6_164");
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
    public void HuttInfluenceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("influence").getBlueprint();

        assertEquals("Hutt Influence", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_21, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_21);
            add(Icon.EFFECT);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void HuttInfluenceIMustBeAllowedToSpeakMayOnlyTargetOpponentsLocations() {
        var scn = GetScenario();
        var influence = scn.GetDSCard("influence");
        var dungeon = scn.GetDSCard("dungeon");
        var speak = scn.GetLSCard("speak");
        var chamber = scn.GetLSCard("chamber");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(influence);
        scn.MoveLocationToTable(dungeon);
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLSHand(speak);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(speak);
        assertTrue(scn.LSHasCardChoiceAvailable(chamber));
        assertTrue(scn.LSHasCardChoiceNotAvailable(dungeon));
    }

    /** Whether Leia at a related site may cancel the Force drain of the given characters at Marketplace. */
    private boolean LeiaMayCancelDrain(boolean influenceOnTable, String...characters) {
        var scn = GetScenario();
        var influence = scn.GetDSCard("influence");
        var leia = scn.GetLSCard("leia");
        var camp = scn.GetLSCard("camp");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        if (influenceOnTable) scn.MoveCardsToDSSideOfTable(influence);
        scn.MoveLocationToTable(camp);
        scn.MoveCardsToLocation(camp, leia);
        for (var name : characters) scn.MoveCardsToLocation(site, scn.GetDSCard(name));
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(1));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        return scn.LSAnyDecisionsAvailable() && scn.LSCardActionAvailable(leia);
    }

    @Test
    public void HuttInfluenceProtectsForceDrainsWithAlienAndGamblerFromCancellation() {
        assertTrue(LeiaMayCancelDrain(false, "watto", "rodian"));
        assertFalse(LeiaMayCancelDrain(true, "watto", "rodian"));
        assertTrue(LeiaMayCancelDrain(true, "watto"));
        assertTrue(LeiaMayCancelDrain(true, "rodian"));
    }
}
