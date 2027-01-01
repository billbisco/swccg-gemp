package com.gempukku.swccgo.cards.set204.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;

public class Card_204_038_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("phasma", "204_38");
                    put("stormtrooper", "1_194");
                    put("lost", "1_194");
                    put("imperial", "1_179");
                    put("mosEisley", "1_295");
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
    public void CaptainPhasmaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("phasma").getBlueprint();

        assertEquals("Captain Phasma", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_4, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.FIRST_ORDER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_4);
            add(Icon.FIRST_ORDER);
            add(Icon.WARRIOR);
            add(Icon.EPISODE_VII);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
            add(Keyword.LEADER);
            add(Keyword.STORMTROOPER);
            add(Keyword.CAPTAIN);
        }});
    }

    @Test
    public void CaptainPhasmaAddsOneBattleDestinyWithAStormtrooperAndMayRetrieveATrooperAfterWinning() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var phasma = scn.GetDSCard("phasma");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var lost = scn.GetDSCard("lost");
        var imperial = scn.GetDSCard("imperial");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, phasma, stormtrooper, rebel);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(1, scn.GetDSBattleDestinyCount());
        scn.MoveCardsToTopOfDSLostPile(lost, imperial);
        scn.SkipToPowerSegment();
        scn.DSChooseNo();
        for (int i = 0; i < 20 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(phasma)); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSUseCardAction(phasma, "Retrieve a trooper");
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(lost);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, imperial);
    }

    @Test
    public void CaptainPhasmaAddsNoBattleDestinyWithoutAnotherStormtrooper() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var phasma = scn.GetDSCard("phasma");
        var imperial = scn.GetDSCard("imperial");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, phasma, imperial, rebel);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        assertEquals(1, scn.GetDSBattleDestinyCount());
    }
}
